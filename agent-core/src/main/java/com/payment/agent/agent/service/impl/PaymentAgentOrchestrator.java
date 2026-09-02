package com.payment.agent.agent.service.impl;

import com.payment.agent.agent.api.request.AgentChatRequest;
import com.payment.agent.agent.api.response.AgentChatResponse;
import com.payment.agent.agent.config.AgentIntentRoutingProperties;
import com.payment.agent.agent.domain.enums.AgentRunStatus;
import com.payment.agent.agent.domain.enums.AgentStepType;
import com.payment.agent.agent.domain.model.AgentContext;
import com.payment.agent.agent.domain.model.AgentRunState;
import com.payment.agent.agent.repository.AgentStateRepository;
import com.payment.agent.agent.service.AgentOrchestrator;
import com.payment.agent.common.ai.AiChatService;
import com.payment.agent.memory.dto.MemoryMessageDto;
import com.payment.agent.memory.service.LongTermMemoryService;
import com.payment.agent.memory.service.MemoryService;
import com.payment.agent.tool.domain.model.ErrorCodeToolResult;
import com.payment.agent.tool.domain.model.KnowledgeToolResult;
import com.payment.agent.tool.domain.model.OrderToolResult;
import com.payment.agent.tool.service.KnowledgeToolService;
import com.payment.agent.tool.service.PaymentToolService;
import com.payment.agent.user.domain.model.AuthenticatedUser;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 作者：支付智能体团队
 * 版本：0.0.1
 * 说明：基于 ReAct 思路的企业助手编排器，负责意图识别、工具调用、知识检索和最终回答生成。
 */
@Service
public class PaymentAgentOrchestrator implements AgentOrchestrator {

    private static final Pattern ORDER_NO_PATTERN = Pattern.compile("(?:order|订单)[^0-9]*([0-9]{4,32})", Pattern.CASE_INSENSITIVE);
    private static final Logger log = LoggerFactory.getLogger(PaymentAgentOrchestrator.class);
    private static final Set<String> SUPPORTED_INTENTS = Set.of(
            "REFUND_FAILED", "PAYMENT_QUERY", "KNOWLEDGE_QA", "UNKNOWN"
    );

    private final AiChatService aiChatService;
    private final PaymentToolService paymentToolService;
    private final KnowledgeToolService knowledgeToolService;
    private final AgentStateRepository agentStateRepository;
    private final MemoryService memoryService;
    private final LongTermMemoryService longTermMemoryService;
    private final AgentIntentRoutingProperties intentRoutingProperties;

    public PaymentAgentOrchestrator(
            AiChatService aiChatService,
            PaymentToolService paymentToolService,
            KnowledgeToolService knowledgeToolService,
            AgentStateRepository agentStateRepository,
            MemoryService memoryService,
            LongTermMemoryService longTermMemoryService,
            AgentIntentRoutingProperties intentRoutingProperties
    ) {
        this.aiChatService = aiChatService;
        this.paymentToolService = paymentToolService;
        this.knowledgeToolService = knowledgeToolService;
        this.agentStateRepository = agentStateRepository;
        this.memoryService = memoryService;
        this.longTermMemoryService = longTermMemoryService;
        this.intentRoutingProperties = intentRoutingProperties;
    }

    @Override
    public AgentChatResponse run(AgentChatRequest request) {
        return execute(request, null);
    }

    @Override
    public AgentChatResponse stream(AgentChatRequest request, Consumer<String> onDelta) {
        return execute(request, onDelta);
    }

    private AgentChatResponse execute(AgentChatRequest request, Consumer<String> onDelta) {
        // 每次请求都生成一份运行状态，前端可以据此展示智能体的思考、行动和观察过程。
        AgentRunState state = new AgentRunState(request.getMessage(), request.getSpaceId());
        agentStateRepository.save(state);
        state.addStep(AgentStepType.THOUGHT, "START", "Create an Agent run and start intent recognition.");
        Optional<Long> currentUserId = currentUserId();
        List<MemoryMessageDto> recentContext = loadRecentContext(request, currentUserId);
        persistUserMessage(request, currentUserId);

        String intent = resolveIntent(request.getMessage());
        state.setIntent(intent);
        state.setStatus(AgentRunStatus.INTENT_RECOGNIZED);
        state.addStep(AgentStepType.THOUGHT, "IntentRecognition", "Recognized intent: " + intent);

        boolean needTools = needTools(request.getMessage(), intent);
        state.addStep(
                AgentStepType.THOUGHT,
                "ToolDecision",
                needTools ? "The question needs payment domain tools." : "The question can be answered by knowledge search."
        );

        String orderNo = extractOrderNo(request.getMessage());
        OrderToolResult order = null;
        ErrorCodeToolResult errorCode = null;
        if (needTools) {
            // 只有明确需要业务工具时才调用订单和错误码工具，普通知识问答会直接走 RAG 检索。
            state.setStatus(AgentRunStatus.TOOL_REQUIRED);
            state.addStep(AgentStepType.ACTION, "queryOrder", "Call queryOrder(orderNo=" + orderNo + ")");
            order = paymentToolService.queryOrder(orderNo);
            state.addStep(AgentStepType.OBSERVATION, "OrderObservation", order.toString());

            state.addStep(AgentStepType.ACTION, "queryErrorCode", "Call queryErrorCode(code=" + order.errorCode() + ")");
            errorCode = paymentToolService.queryErrorCode(order.errorCode());
            state.addStep(AgentStepType.OBSERVATION, "ErrorCodeObservation", errorCode.toString());
            state.setStatus(AgentRunStatus.TOOL_EXECUTED);
        }

        // 将工具观察结果拼回检索关键词，帮助 RAG 从 SOP 中召回更贴近当前问题的处理规则。
        String keyword = buildKnowledgeKeyword(request.getMessage(), order, errorCode);
        state.addStep(AgentStepType.ACTION, "searchKnowledge", "Call searchKnowledge(keyword=" + keyword + ")");
        KnowledgeToolResult knowledge = knowledgeToolService.searchKnowledge(keyword, request.getSpaceId());
        state.addStep(AgentStepType.OBSERVATION, "KnowledgeObservation", summarizeHits(knowledge.hits()));
        state.setStatus(AgentRunStatus.RAG_RETRIEVED);

        AgentContext context = new AgentContext(orderNo, order, errorCode, knowledge.hits());
        state.addStep(AgentStepType.THOUGHT, "FinalReasoning", "Synthesize tool observations and SOP evidence.");
        // 最终回答只基于工具观察和知识库证据生成，避免模型脱离企业数据自由发挥。
        String answer = summarize(request.getMessage(), intent, context, recentContext, onDelta);
        state.setAnswer(answer);
        state.setStatus(AgentRunStatus.COMPLETED);
        state.addStep(AgentStepType.OBSERVATION, "FinalAnswer", answer);
        agentStateRepository.save(state);
        persistAssistantMessage(request, currentUserId, answer);

        return new AgentChatResponse(
                state.getRunId(),
                state.getStatus().name(),
                state.getIntent(),
                state.getAnswer(),
                state.getSteps()
        );
    }

    private String resolveIntent(String message) {
        // 高置信规则优先，命中时跳过一次分类模型调用，降低成本、延迟和额外故障点。
        Optional<String> ruleIntent = intentRoutingProperties.isRuleFirstEnabled()
                ? resolveRuleIntent(message)
                : Optional.empty();
        if (ruleIntent.isPresent()) {
            String intent = ruleIntent.get();
            shadowClassify(message, intent);
            log.debug("agent_intent_routed route=rule intent={}", intent);
            return intent;
        }
        if (!intentRoutingProperties.isClassifierFallbackEnabled()) {
            // 关闭模型兜底时，模糊问题按知识问答处理，保证接口仍可提供基础服务。
            log.debug("agent_intent_routed route=default intent=KNOWLEDGE_QA");
            return "KNOWLEDGE_QA";
        }
        String intent = classifyIntent(message);
        log.debug("agent_intent_routed route=model intent={}", intent);
        return intent;
    }

    private Optional<String> resolveRuleIntent(String message) {
        // 规则按业务明确程度排序；未命中才交给模型分类，避免规则过宽造成误路由。
        String normalizedMessage = message.toLowerCase(Locale.ROOT);
        if (containsAny(normalizedMessage, "退款", "refund") && containsAny(normalizedMessage, "失败", "failed")) {
            return Optional.of("REFUND_FAILED");
        }
        if (containsAny(normalizedMessage, "订单", "order")) {
            return Optional.of("PAYMENT_QUERY");
        }
        if (containsAny(normalizedMessage, "sop", "流程", "规则", "规范", "说明", "如何", "怎么", "怎么办", "how", "what", "why")
                && !containsAny(normalizedMessage, "退款", "refund", "订单", "order", "支付", "payment", "失败", "failed")) {
            return Optional.of("KNOWLEDGE_QA");
        }
        return Optional.empty();
    }

    private boolean containsAny(String message, String... keywords) {
        for (String keyword : keywords) {
            if (message.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    private void shadowClassify(String message, String ruleIntent) {
        // 灰度模式只记录规则与模型的差异，不让影子调用失败影响当前请求。
        if (!intentRoutingProperties.isShadowClassificationEnabled()) {
            return;
        }
        try {
            String modelIntent = classifyIntent(message);
            if (!ruleIntent.equals(modelIntent)) {
                log.warn("agent_intent_shadow_mismatch ruleIntent={} modelIntent={}", ruleIntent, modelIntent);
            }
        } catch (Exception exception) {
            log.warn("agent_intent_shadow_classification_failed", exception);
        }
    }

    private String classifyIntent(String message) {
        // 只有规则无法确定时才调用分类模型；模型结果随后会经过固定标签白名单校验。
        String prompt = """
                You are an intent classifier for a payment support Agent.
                Return only one label:
                - REFUND_FAILED
                - PAYMENT_QUERY
                - KNOWLEDGE_QA
                - UNKNOWN

                User message:
                %s
                """.formatted(message);
        String intent = aiChatService.call(prompt);
        if (!StringUtils.hasText(intent)) {
            return fallbackIntent(message);
        }
        String normalized = intent.trim().replaceAll("[^A-Z_]", "");
        return SUPPORTED_INTENTS.contains(normalized) ? normalized : fallbackIntent(message);
    }

    private String fallbackIntent(String message) {
        if ((message.contains("refund") || message.contains("退款")) && (message.contains("failed") || message.contains("失败"))) {
            return "REFUND_FAILED";
        }
        if (message.contains("order") || message.contains("订单")) {
            return "PAYMENT_QUERY";
        }
        return "KNOWLEDGE_QA";
    }

    private boolean needTools(String message, String intent) {
        return "REFUND_FAILED".equals(intent)
                || "PAYMENT_QUERY".equals(intent)
                || message.contains("order")
                || message.contains("订单");
    }

    private String extractOrderNo(String message) {
        Matcher matcher = ORDER_NO_PATTERN.matcher(message);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return "10086";
    }

    private String buildKnowledgeKeyword(String message, OrderToolResult order, ErrorCodeToolResult errorCode) {
        StringBuilder keyword = new StringBuilder(message);
        if (order != null) {
            keyword.append(" refundStatus=").append(order.refundStatus())
                    .append(" errorCode=").append(order.errorCode())
                    .append(" channel=").append(order.paymentChannel());
        }
        if (errorCode != null) {
            keyword.append(" suggestion=").append(errorCode.suggestion());
        }
        return keyword.toString();
    }

    private String summarize(
            String message,
            String intent,
            AgentContext context,
            List<MemoryMessageDto> recentContext,
            Consumer<String> onDelta
    ) {
        String prompt = """
                You are AI Enterprise Knowledge Hub Assistant for internal customer support, operations,
                product, technical support and developer teams.
                Generate the final answer based only on the ReAct observations below.

                Recent conversation context:
                %s

                User message:
                %s

                Intent:
                %s

                Order tool observation:
                %s

                Error code tool observation:
                %s

                Knowledge tool observation:
                %s

                Format:
                1. Conclusion
                2. Root cause
                3. Handling steps
                4. Escalation rule
                5. Referenced chunk_id
                """.formatted(
                formatRecentContext(recentContext),
                message,
                intent,
                context.order(),
                context.errorCode(),
                summarizeHits(context.sopReferences())
        );
        if (onDelta == null) {
            return aiChatService.call(prompt);
        }
        return aiChatService.stream(prompt, onDelta);
    }

    private List<MemoryMessageDto> loadRecentContext(AgentChatRequest request, Optional<Long> currentUserId) {
        if (currentUserId.isEmpty() || request.getConversationId() == null) {
            return List.of();
        }
        longTermMemoryService.getConversation(currentUserId.get(), request.getConversationId());
        return memoryService.getRecentContext(String.valueOf(request.getConversationId()), 5);
    }

    private void persistUserMessage(AgentChatRequest request, Optional<Long> currentUserId) {
        if (currentUserId.isEmpty() || request.getConversationId() == null) {
            return;
        }
        Long userId = currentUserId.get();
        Long spaceId = normalizeSpaceId(request.getSpaceId());
        String conversationId = String.valueOf(request.getConversationId());
        longTermMemoryService.saveUserMessage(request.getConversationId(), request.getMessage(), estimateTokenCount(request.getMessage()));
        memoryService.saveUserMessage(userId, spaceId, conversationId, request.getMessage());
    }

    private void persistAssistantMessage(AgentChatRequest request, Optional<Long> currentUserId, String answer) {
        if (currentUserId.isEmpty() || request.getConversationId() == null || !StringUtils.hasText(answer)) {
            return;
        }
        Long userId = currentUserId.get();
        Long spaceId = normalizeSpaceId(request.getSpaceId());
        String conversationId = String.valueOf(request.getConversationId());
        longTermMemoryService.saveAssistantMessage(request.getConversationId(), answer, estimateTokenCount(answer));
        memoryService.saveAssistantMessage(userId, spaceId, conversationId, answer);
    }

    private Optional<Long> currentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof AuthenticatedUser user)) {
            return Optional.empty();
        }
        return Optional.of(user.getUserId());
    }

    private Long normalizeSpaceId(Long spaceId) {
        return spaceId == null ? 1L : spaceId;
    }

    private int estimateTokenCount(String content) {
        return StringUtils.hasText(content) ? Math.max(1, content.length() / 2) : 0;
    }

    private String formatRecentContext(List<MemoryMessageDto> recentContext) {
        if (recentContext == null || recentContext.isEmpty()) {
            return "No previous messages.";
        }
        StringBuilder builder = new StringBuilder();
        for (MemoryMessageDto message : recentContext) {
            builder.append(message.role())
                    .append(": ")
                    .append(message.content())
                    .append('\n');
        }
        return builder.toString();
    }

    private String summarizeHits(List<KnowledgeToolResult.KnowledgeHit> hits) {
        if (hits == null || hits.isEmpty()) {
            return "No related SOP chunks found.";
        }
        StringBuilder builder = new StringBuilder();
        for (KnowledgeToolResult.KnowledgeHit hit : hits) {
            builder.append("[chunk_id=")
                    .append(hit.chunkId())
                    .append(", title=")
                    .append(hit.title())
                    .append(", score=")
                    .append(hit.score())
                    .append("] ")
                    .append(hit.content())
                    .append('\n');
        }
        return builder.toString();
    }
}
