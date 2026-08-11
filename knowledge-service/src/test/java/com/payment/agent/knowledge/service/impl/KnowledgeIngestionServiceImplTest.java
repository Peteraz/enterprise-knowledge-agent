package com.payment.agent.knowledge.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.payment.agent.common.exception.BusinessException;
import com.payment.agent.common.exception.ErrorCode;
import com.payment.agent.knowledge.domain.entity.KbDocument;
import com.payment.agent.knowledge.domain.entity.KbDocumentChunk;
import com.payment.agent.knowledge.domain.entity.KbSpace;
import com.payment.agent.knowledge.domain.enums.DocumentStatus;
import com.payment.agent.knowledge.domain.model.TextChunk;
import com.payment.agent.knowledge.domain.model.UploadFileMetadata;
import com.payment.agent.knowledge.mapper.KbSpaceMapper;
import com.payment.agent.knowledge.service.DocumentParser;
import com.payment.agent.knowledge.service.TextChunker;
import com.payment.agent.knowledge.service.TextCleaner;
import com.payment.agent.rag.service.EmbeddingService;
import com.payment.agent.rag.service.RagIndexService;
import java.io.ByteArrayInputStream;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;

/**
 * 知识文档入库服务实现单元测试。
 */
@ExtendWith(MockitoExtension.class)
class KnowledgeIngestionServiceImplTest {

    @Mock private KbSpaceMapper kbSpaceMapper;
    @Mock private KnowledgeUploadValidator uploadValidator;
    @Mock private DocumentParser documentParser;
    @Mock private TextCleaner textCleaner;
    @Mock private TextChunker textChunker;
    @Mock private EmbeddingService embeddingService;
    @Mock private RagIndexService ragIndexService;
    @Mock private KnowledgeDocumentPersistenceService documentPersistenceService;
    @Mock private MultipartFile file;

    @Test
    @SuppressWarnings("unchecked")
    void uploadShouldPersistBeforeExternalIndexingAndMarkIndexed() throws Exception {
        KnowledgeIngestionServiceImpl service = createService();
        prepareValidUpload();
        when(embeddingService.embedBatch(List.of("payment refund procedure"))).thenReturn(List.of(new float[]{0.1F}));

        var response = service.upload(1001L, file, "refund, payment");

        InOrder order = inOrder(documentPersistenceService, embeddingService, ragIndexService);
        order.verify(documentPersistenceService).persistProcessingDocument(any(KbDocument.class), any());
        order.verify(embeddingService).embedBatch(List.of("payment refund procedure"));
        order.verify(ragIndexService).indexChunks(any());
        order.verify(documentPersistenceService).markIndexed(response.getDocumentId());
        assertEquals(DocumentStatus.INDEXED.getCode(), response.getStatus());

        ArgumentCaptor<List<KbDocumentChunk>> chunksCaptor = ArgumentCaptor.forClass(List.class);
        verify(documentPersistenceService).persistProcessingDocument(any(KbDocument.class), chunksCaptor.capture());
        assertEquals(DocumentStatus.PROCESSING.getCode(), chunksCaptor.getValue().get(0).getStatus());
    }

    @Test
    void uploadShouldRejectBeforeParsingWhenUploadValidationFails() {
        KnowledgeIngestionServiceImpl service = createService();
        KbSpace space = activeSpace();
        when(kbSpaceMapper.selectById(1001L)).thenReturn(space);
        when(uploadValidator.validate(file)).thenThrow(new BusinessException(ErrorCode.BAD_REQUEST, "File exceeds the upload size limit"));

        assertThrows(BusinessException.class, () -> service.upload(1001L, file, null));

        verify(documentParser, never()).parse(file);
        verify(documentPersistenceService, never()).persistProcessingDocument(any(), any());
    }

    @Test
    void uploadShouldRecordFailedStatusWhenEmbeddingFails() throws Exception {
        KnowledgeIngestionServiceImpl service = createService();
        prepareValidUpload();
        when(embeddingService.embedBatch(List.of("payment refund procedure")))
                .thenThrow(new BusinessException(ErrorCode.INTERNAL_ERROR, "embedding unavailable"));

        assertThrows(BusinessException.class, () -> service.upload(1001L, file, null));

        verify(documentPersistenceService).persistProcessingDocument(any(KbDocument.class), any());
        verify(documentPersistenceService).markFailed(any(), org.mockito.ArgumentMatchers.eq("Embedding or Elasticsearch indexing failed"));
        verify(ragIndexService, never()).indexChunks(any());
        verify(documentPersistenceService, never()).markIndexed(any());
    }

    @Test
    void uploadShouldCompensateVectorsWhenElasticsearchIndexingFails() throws Exception {
        KnowledgeIngestionServiceImpl service = createService();
        prepareValidUpload();
        when(embeddingService.embedBatch(List.of("payment refund procedure"))).thenReturn(List.of(new float[]{0.1F}));
        org.mockito.Mockito.doThrow(new BusinessException(ErrorCode.INTERNAL_ERROR, "elasticsearch unavailable"))
                .when(ragIndexService).indexChunks(any());

        assertThrows(BusinessException.class, () -> service.upload(1001L, file, null));

        verify(ragIndexService).deleteDocumentVectors(org.mockito.ArgumentMatchers.anyLong());
        verify(documentPersistenceService).markFailed(any(), org.mockito.ArgumentMatchers.eq("Embedding or Elasticsearch indexing failed"));
        verify(documentPersistenceService, never()).markIndexed(any());
    }

    private KnowledgeIngestionServiceImpl createService() {
        return new KnowledgeIngestionServiceImpl(kbSpaceMapper, uploadValidator, documentParser, textCleaner,
                textChunker, embeddingService, ragIndexService, documentPersistenceService);
    }

    private void prepareValidUpload() throws Exception {
        when(kbSpaceMapper.selectById(1001L)).thenReturn(activeSpace());
        when(file.getSize()).thenReturn(42L);
        when(file.getInputStream()).thenAnswer(invocation -> new ByteArrayInputStream("content".getBytes()));
        when(uploadValidator.validate(file)).thenReturn(new UploadFileMetadata("refund.md", "md"));
        when(uploadValidator.splitAndValidateTags(any())).thenReturn(List.of());
        when(documentParser.parse(file)).thenReturn("raw content");
        when(textCleaner.clean("raw content")).thenReturn("payment refund procedure");
        when(textChunker.split("payment refund procedure"))
                .thenReturn(List.of(new TextChunk(0, "payment refund procedure", 3)));
    }

    private KbSpace activeSpace() {
        KbSpace space = new KbSpace();
        space.setId(1001L);
        space.setStatus(1);
        return space;
    }
}
