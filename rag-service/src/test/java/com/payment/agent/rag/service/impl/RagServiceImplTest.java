package com.payment.agent.rag.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.when;

import com.payment.agent.common.ai.AiChatService;
import com.payment.agent.rag.api.request.ChatRequest;
import com.payment.agent.rag.api.request.KnowledgeSearchRequest;
import com.payment.agent.rag.config.RagProperties;
import com.payment.agent.rag.domain.model.RagSearchResult;
import com.payment.agent.rag.service.VectorStoreService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Unit tests for RAG answer generation.
 */
@ExtendWith(MockitoExtension.class)
class RagServiceImplTest {

    @Mock
    private VectorStoreService vectorStoreService;

    @Mock
    private AiChatService aiChatService;

    @Test
    void answerShouldReturnModelAnswerWithReferences() {
        RagProperties properties = new RagProperties();
        properties.setTopK(3);
        RagServiceImpl ragService = new RagServiceImpl(vectorStoreService, aiChatService, properties);

        when(vectorStoreService.search("order 10086 refund failed", 1L, 9))
                .thenReturn(List.of(new RagSearchResult(
                        11L,
                        22L,
                        1L,
                        "Refund failure SOP",
                        "Error code BALANCE_NOT_ENOUGH means merchant balance is insufficient.",
                        "md",
                        1.87
                )));
        when(aiChatService.call(contains("BALANCE_NOT_ENOUGH"))).thenReturn("Recharge channel balance and retry refund.");

        var response = ragService.answer(new ChatRequest("order 10086 refund failed", 1L, null));

        assertEquals("Recharge channel balance and retry refund.", response.answer());
        assertEquals(1, response.references().size());
        assertTrue(response.references().get(0).content().contains("BALANCE_NOT_ENOUGH"));
    }

    @Test
    void searchShouldFilterLowScoreUnrelatedChunks() {
        RagProperties properties = new RagProperties();
        properties.setTopK(5);
        RagServiceImpl ragService = new RagServiceImpl(vectorStoreService, aiChatService, properties);

        when(vectorStoreService.search("order 10086 refund failed BALANCE_NOT_ENOUGH", 1L, 15))
                .thenReturn(List.of(
                        new RagSearchResult(
                                11L,
                                22L,
                                1L,
                                "Refund failure SOP",
                                "When refund fails with BALANCE_NOT_ENOUGH, recharge the payment channel and retry.",
                                "md",
                                1.78
                        ),
                        new RagSearchResult(
                                33L,
                                44L,
                                1L,
                                "Tencent investment report",
                                "Revenue, market capitalization and game business analysis.",
                                "md",
                                1.34
                        )
                ));

        var response = ragService.search(new KnowledgeSearchRequest(
                "order 10086 refund failed BALANCE_NOT_ENOUGH",
                1L,
                null
        ));

        assertEquals(1, response.hits().size());
        assertEquals("Refund failure SOP", response.hits().get(0).title());
    }
}
