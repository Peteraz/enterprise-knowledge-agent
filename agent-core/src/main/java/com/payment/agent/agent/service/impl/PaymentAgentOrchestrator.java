package com.payment.agent.agent.service.impl;

import com.payment.agent.agent.api.request.AgentChatRequest;
import com.payment.agent.agent.api.response.AgentChatResponse;
import com.payment.agent.agent.domain.enums.AgentRunStatus;
import com.payment.agent.agent.domain.enums.AgentStepType;
import com.payment.agent.agent.domain.model.AgentContext;
import com.payment.agent.agent.domain.model.AgentRunState;
import com.payment.agent.agent.repository.AgentStateRepository;
import com.payment.agent.agent.service.AgentOrchestrator;
import com.payment.agent.tool.domain.model.ErrorCodeToolResult;
import com.payment.agent.tool.domain.model.KnowledgeToolResult;
import com.payment.agent.tool.domain.model.OrderToolResult;
import com.payment.agent.tool.service.KnowledgeToolService;
import com.payment.agent.tool.service.PaymentToolService;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description ReAct-style enterprise assistant orchestrator.
 */
@Service
public class PaymentAgentOrchestrator implements AgentOrchestrator {

    private static final Pattern ORDER_NO_PATTERN = Pattern.compile("(?:order|订单)[^0-9]*([0-9]{4,32})", Pattern.CASE_INSENSITIVE);

    private final ChatModel chatModel;
    private final PaymentToolService paymentToolService;
    private final KnowledgeToolService knowledgeToolService;
    private final AgentStateRepository agentStateRepository;

    public PaymentAgentOrchestrator(
            ChatModel chatModel,
            PaymentToolService paymentToolService,
            KnowledgeToolService knowledgeToolService,
            AgentStateRepository agentStateRepository
    ) {
        this.chatModel = chatModel;
        this.paymentToolService = paymentToolService;
        this.knowledgeToolService = knowledgeToolService;
        this.agentStateRepository = agentStateRepository;
    }

    @Override
    public AgentChatResponse run(AgentChatRequest request) {
        AgentRunState state = new AgentRunState(request.message(), request.spaceId());
        agentStateRepository.save(state);
        state.addStep(AgentStepType.THOUGHT, "START", "Create an Agent run and start intent recognition.");

        String intent = recognizeIntent(request.message());
        state.setIntent(intent);
        state.setStatus(AgentRunStatus.INTENT_RECOGNIZED);
        state.addStep(AgentStepType.THOUGHT, "IntentRecognition", "Recognized intent: " + intent);

        boolean needTools = needTools(request.message(), intent);
        state.addStep(
                AgentStepType.THOUGHT,
                "ToolDecision",
                needTools ? "The question needs payment domain tools." : "The question can be answered by knowledge search."
        );

        String orderNo = extractOrderNo(request.message());
        OrderToolResult order = null;
        ErrorCodeToolResult errorCode = null;
        if (needTools) {
            state.setStatus(AgentRunStatus.TOOL_REQUIRED);
            state.addStep(AgentStepType.ACTION, "queryOrder", "Call queryOrder(orderNo=" + orderNo + ")");
            order = paymentToolService.queryOrder(orderNo);
            state.addStep(AgentStepType.OBSERVATION, "OrderObservation", order.toString());

            state.addStep(AgentStepType.ACTION, "queryErrorCode", "Call queryErrorCode(code=" + order.errorCode() + ")");
            errorCode = paymentToolService.queryErrorCode(order.errorCode());
            state.addStep(AgentStepType.OBSERVATION, "ErrorCodeObservation", errorCode.toString());
            state.setStatus(AgentRunStatus.TOOL_EXECUTED);
        }

        String keyword = buildKnowledgeKeyword(request.message(), order, errorCode);
        state.addStep(AgentStepType.ACTION, "searchKnowledge", "Call searchKnowledge(keyword=" + keyword + ")");
        KnowledgeToolResult knowledge = knowledgeToolService.searchKnowledge(keyword);
        state.addStep(AgentStepType.OBSERVATION, "KnowledgeObservation", summarizeHits(knowledge.hits()));
        state.setStatus(AgentRunStatus.RAG_RETRIEVED);

        AgentContext context = new AgentContext(orderNo, order, errorCode, knowledge.hits());
        state.addStep(AgentStepType.THOUGHT, "FinalReasoning", "Synthesize tool observations and SOP evidence.");
        String answer = summarize(request.message(), intent, context);
        state.setAnswer(answer);
        state.setStatus(AgentRunStatus.COMPLETED);
        state.addStep(AgentStepType.OBSERVATION, "FinalAnswer", answer);
        agentStateRepository.save(state);

        return new AgentChatResponse(
                state.getRunId(),
                state.getStatus().name(),
                state.getIntent(),
                state.getAnswer(),
                state.getSteps()
        );
    }

    private String recognizeIntent(String message) {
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
        String intent = chatModel.call(prompt);
        if (!StringUtils.hasText(intent)) {
            return fallbackIntent(message);
        }
        String normalized = intent.trim().replaceAll("[^A-Z_]", "");
        return StringUtils.hasText(normalized) ? normalized : fallbackIntent(message);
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

    private String summarize(String message, String intent, AgentContext context) {
        String prompt = """
                You are AI Enterprise Knowledge Hub Assistant for internal customer support, operations,
                product, technical support and developer teams.
                Generate the final answer based only on the ReAct observations below.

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
                message,
                intent,
                context.order(),
                context.errorCode(),
                summarizeHits(context.sopReferences())
        );
        return chatModel.call(prompt);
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
