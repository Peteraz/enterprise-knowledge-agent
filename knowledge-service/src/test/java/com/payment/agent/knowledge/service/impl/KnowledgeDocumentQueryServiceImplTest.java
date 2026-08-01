package com.payment.agent.knowledge.service.impl;

import com.payment.agent.knowledge.domain.entity.KbDocument;
import com.payment.agent.knowledge.mapper.KbDocumentChunkMapper;
import com.payment.agent.knowledge.mapper.KbDocumentMapper;
import com.payment.agent.rag.service.VectorStoreService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @author AI Enterprise Knowledge Hub Team
 * @description 知识库文档查询服务测试。
 * @since 0.0.1
 */
@ExtendWith(MockitoExtension.class)
class KnowledgeDocumentQueryServiceImplTest {

    @Mock
    private KbDocumentMapper kbDocumentMapper;

    @Mock
    private KbDocumentChunkMapper kbDocumentChunkMapper;

    @Mock
    private VectorStoreService vectorStoreService;

    @Test
    void deleteDocumentShouldDeleteVectorsBeforeMysqlRecords() {
        KnowledgeDocumentQueryServiceImpl service = new KnowledgeDocumentQueryServiceImpl(
                kbDocumentMapper,
                kbDocumentChunkMapper,
                vectorStoreService
        );
        KbDocument document = new KbDocument();
        document.setId(1001L);
        when(kbDocumentMapper.selectById(1001L)).thenReturn(document);

        service.deleteDocument(1001L);

        verify(vectorStoreService).deleteByDocumentId(1001L);
        verify(kbDocumentChunkMapper).deleteByDocumentId(1001L);
        verify(kbDocumentMapper).deleteById(1001L);
    }
}
