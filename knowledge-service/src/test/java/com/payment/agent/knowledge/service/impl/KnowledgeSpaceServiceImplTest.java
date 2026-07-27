package com.payment.agent.knowledge.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.payment.agent.knowledge.domain.entity.KbSpace;
import com.payment.agent.knowledge.domain.entity.KbSpaceMember;
import com.payment.agent.knowledge.mapper.KbSpaceMemberMapper;
import com.payment.agent.knowledge.mapper.KbSpaceMapper;
import com.payment.agent.knowledge.service.KnowledgeSpaceService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * 默认知识空间初始化逻辑测试。
 */
@ExtendWith(MockitoExtension.class)
class KnowledgeSpaceServiceImplTest {

    @Mock
    private KbSpaceMapper kbSpaceMapper;

    @Mock
    private KbSpaceMemberMapper kbSpaceMemberMapper;

    @Test
    void ensureDefaultSpaceShouldInsertWhenMissing() {
        KnowledgeSpaceServiceImpl service = new KnowledgeSpaceServiceImpl(kbSpaceMapper, kbSpaceMemberMapper);
        when(kbSpaceMapper.selectById(KnowledgeSpaceService.DEFAULT_SPACE_ID)).thenReturn(null);

        service.ensureDefaultSpace();

        ArgumentCaptor<KbSpace> captor = ArgumentCaptor.forClass(KbSpace.class);
        verify(kbSpaceMapper).insert(captor.capture());
        KbSpace inserted = captor.getValue();
        assertEquals(KnowledgeSpaceService.DEFAULT_SPACE_ID, inserted.getId());
        assertEquals(KnowledgeSpaceService.DEFAULT_SPACE_NAME, inserted.getSpaceName());
        assertEquals(1, inserted.getStatus());
    }

    @Test
    void ensureDefaultSpaceShouldKeepActiveExistingSpace() {
        KnowledgeSpaceServiceImpl service = new KnowledgeSpaceServiceImpl(kbSpaceMapper, kbSpaceMemberMapper);
        KbSpace existingSpace = new KbSpace();
        existingSpace.setId(KnowledgeSpaceService.DEFAULT_SPACE_ID);
        existingSpace.setSpaceName(KnowledgeSpaceService.DEFAULT_SPACE_NAME);
        existingSpace.setDescription(KnowledgeSpaceService.DEFAULT_SPACE_DESCRIPTION);
        existingSpace.setStatus(1);
        when(kbSpaceMapper.selectById(KnowledgeSpaceService.DEFAULT_SPACE_ID)).thenReturn(existingSpace);

        service.ensureDefaultSpace();

        verify(kbSpaceMapper, never()).insert(existingSpace);
        verify(kbSpaceMapper, never()).updateById(existingSpace);
    }

    @Test
    void ensureDefaultSpaceShouldNormalizeLegacySpace() {
        KnowledgeSpaceServiceImpl service = new KnowledgeSpaceServiceImpl(kbSpaceMapper, kbSpaceMemberMapper);
        KbSpace existingSpace = new KbSpace();
        existingSpace.setId(KnowledgeSpaceService.DEFAULT_SPACE_ID);
        existingSpace.setSpaceName("支付客服SOP");
        existingSpace.setDescription("旧默认知识空间");
        existingSpace.setStatus(0);
        when(kbSpaceMapper.selectById(KnowledgeSpaceService.DEFAULT_SPACE_ID)).thenReturn(existingSpace);

        service.ensureDefaultSpace();

        verify(kbSpaceMapper).updateById(existingSpace);
        assertEquals(KnowledgeSpaceService.DEFAULT_SPACE_NAME, existingSpace.getSpaceName());
        assertEquals(KnowledgeSpaceService.DEFAULT_SPACE_DESCRIPTION, existingSpace.getDescription());
        assertEquals(1, existingSpace.getStatus());
    }

    @Test
    void listActiveSpacesShouldEnsureDefaultSpaceBeforeQuery() {
        KnowledgeSpaceServiceImpl service = new KnowledgeSpaceServiceImpl(kbSpaceMapper, kbSpaceMemberMapper);
        KbSpace defaultSpace = new KbSpace();
        defaultSpace.setId(KnowledgeSpaceService.DEFAULT_SPACE_ID);
        defaultSpace.setSpaceName(KnowledgeSpaceService.DEFAULT_SPACE_NAME);
        defaultSpace.setDescription(KnowledgeSpaceService.DEFAULT_SPACE_DESCRIPTION);
        defaultSpace.setStatus(1);
        when(kbSpaceMapper.selectById(KnowledgeSpaceService.DEFAULT_SPACE_ID)).thenReturn(defaultSpace);
        when(kbSpaceMemberMapper.selectList(any())).thenReturn(java.util.List.of());
        when(kbSpaceMapper.selectList(any())).thenReturn(java.util.List.of(defaultSpace));

        var spaces = service.listAccessibleSpaces(1001L);

        assertEquals(1, spaces.size());
        assertEquals(KnowledgeSpaceService.DEFAULT_SPACE_ID, spaces.get(0).getId());
        verify(kbSpaceMapper).selectList(any());
    }

    @Test
    void validateWritableShouldRejectViewerMember() {
        KnowledgeSpaceServiceImpl service = new KnowledgeSpaceServiceImpl(kbSpaceMapper, kbSpaceMemberMapper);
        KbSpace teamSpace = new KbSpace();
        teamSpace.setId(2001L);
        teamSpace.setStatus(1);
        KbSpaceMember viewer = new KbSpaceMember();
        viewer.setRole("VIEWER");
        viewer.setStatus(1);
        when(kbSpaceMapper.selectById(2001L)).thenReturn(teamSpace);
        when(kbSpaceMemberMapper.selectOne(any())).thenReturn(viewer);

        org.junit.jupiter.api.Assertions.assertThrows(
                com.payment.agent.common.exception.BusinessException.class,
                () -> service.validateWritable(1001L, 2001L)
        );
    }
}
