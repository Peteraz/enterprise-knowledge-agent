package com.payment.agent.rag.service.impl;

import com.payment.agent.common.ai.AiChatService;
import com.payment.agent.rag.api.request.ChatRequest;
import com.payment.agent.rag.api.request.KnowledgeSearchRequest;
import com.payment.agent.rag.api.response.ChatResponse;
import com.payment.agent.rag.api.response.KnowledgeSearchResponse;
import com.payment.agent.rag.config.RagProperties;
import com.payment.agent.rag.domain.model.RagSearchResult;
import com.payment.agent.rag.service.RagService;
import com.payment.agent.rag.service.VectorStoreService;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

/**
 * @author AI Enterprise Knowledge Hub 团队
 * @since 0.0.1
 * @description RAG 检索增强生成服务，负责知识召回、相关性过滤和答案生成。
 */
@Service
public class RagServiceImpl implements RagService {

    private final VectorStoreService vectorStoreService;
    private final AiChatService aiChatService;
    private final RagProperties ragProperties;

    public RagServiceImpl(VectorStoreService vectorStoreService, AiChatService aiChatService, RagProperties ragProperties) {
        this.vectorStoreService = vectorStoreService;
        this.aiChatService = aiChatService;
        this.ragProperties = ragProperties;
    }

    @Override
    public KnowledgeSearchResponse search(KnowledgeSearchRequest request) {
        int topK = request.topK() == null ? ragProperties.getTopK() : request.topK();
        List<RagSearchResult> results = searchRelevant(request.query(), request.spaceId(), topK);
        return new KnowledgeSearchResponse(toHits(results));
    }

    @Override
    public ChatResponse answer(ChatRequest request) {
        int topK = request.topK() == null ? ragProperties.getTopK() : request.topK();
        List<RagSearchResult> results = searchRelevant(request.question(), request.spaceId(), topK);
        String prompt = buildPrompt(request.question(), results);
        String answer = aiChatService.call(prompt);
        return new ChatResponse(answer, toHits(results));
    }

    private List<RagSearchResult> searchRelevant(String query, Long spaceId, int topK) {
        // 先扩大候选集，再做业务相关性过滤，避免弱相关 chunk 直接进入最终上下文。
        int candidateSize = Math.max(topK, topK * Math.max(1, ragProperties.getCandidateMultiplier()));
        Set<String> queryTerms = extractTerms(query);
        return vectorStoreService.search(query, spaceId, candidateSize).stream()
                .filter(result -> isRelevant(result, queryTerms))
                .limit(topK)
                .toList();
    }

    private boolean isRelevant(RagSearchResult result, Set<String> queryTerms) {
        if (result.score() < ragProperties.getMinScore()) {
            return false;
        }
        // 高置信向量结果直接通过；边界分数结果必须再命中关键词，降低无关文档混入概率。
        if (result.score() >= ragProperties.getHighConfidenceScore() || queryTerms.isEmpty()) {
            return true;
        }
        return countKeywordMatches(result, queryTerms) >= ragProperties.getMinKeywordMatches();
    }

    private int countKeywordMatches(RagSearchResult result, Set<String> queryTerms) {
        String haystack = normalizeText(result.title() + " " + result.content());
        int matches = 0;
        for (String term : queryTerms) {
            if (haystack.contains(term)) {
                matches++;
            }
        }
        return matches;
    }

    private Set<String> extractTerms(String query) {
        String normalized = normalizeText(query);
        Set<String> terms = new LinkedHashSet<>();
        for (String token : normalized.split("[^\\p{IsHan}a-z0-9_]+")) {
            if (token.length() >= 2 && !isStopWord(token)) {
                terms.add(token);
                if (containsCjk(token)) {
                    addCjkBigrams(token, terms);
                }
            }
        }
        return terms;
    }

    private void addCjkBigrams(String token, Set<String> terms) {
        // 中文没有天然空格分词，补充二元词可提升短问题和长段落之间的匹配稳定性。
        for (int index = 0; index + 2 <= token.length(); index++) {
            terms.add(token.substring(index, index + 2));
        }
    }

    private boolean containsCjk(String value) {
        return value.codePoints().anyMatch(codePoint -> Character.UnicodeScript.of(codePoint) == Character.UnicodeScript.HAN);
    }

    private boolean isStopWord(String token) {
        return Set.of("the", "and", "for", "with", "怎么办", "怎么处理", "如何处理").contains(token);
    }

    private String normalizeText(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT);
    }

    private String buildPrompt(String question, List<RagSearchResult> results) {
        String context = results.stream()
                .map(result -> """
                        [chunk_id=%s, document_id=%s, title=%s, score=%.4f]
                        %s
                        """.formatted(
                        result.chunkId(),
                        result.documentId(),
                        result.title(),
                        result.score(),
                        result.content()
                ))
                .collect(Collectors.joining("\n---\n"));

        return """
                你是企业内部支付知识库 AI 助手。请只基于给定知识库上下文回答问题。
                如果上下文不足，请明确说明需要补充哪些信息，不要编造。
                回答要求：
                1. 先给结论。
                2. 再给排查步骤。
                3. 最后列出引用的 chunk_id。

                问题：
                %s

                知识库上下文：
                %s
                """.formatted(question, context);
    }

    private List<KnowledgeSearchResponse.SearchHit> toHits(List<RagSearchResult> results) {
        return results.stream()
                .map(result -> new KnowledgeSearchResponse.SearchHit(
                        result.chunkId(),
                        result.documentId(),
                        result.spaceId(),
                        result.title(),
                        result.content(),
                        result.docType(),
                        result.score()
                ))
                .toList();
    }
}
