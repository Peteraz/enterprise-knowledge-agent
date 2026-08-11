package com.payment.agent.knowledge.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.payment.agent.common.exception.BusinessException;
import com.payment.agent.knowledge.domain.entity.KbSpace;
import com.payment.agent.knowledge.domain.entity.KbSpaceMember;
import com.payment.agent.knowledge.mapper.KbSpaceMemberMapper;
import com.payment.agent.knowledge.mapper.KbSpaceMapper;
import com.payment.agent.knowledge.service.KnowledgeSpaceService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * 知识空间服务实现单元测试。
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
        assertEquals(KnowledgeSpaceService.DEFAULT_SPACE_ID, captor.getValue().getId());
        assertEquals(1, captor.getValue().getStatus());
    }

    @Test
    void ensureDefaultSpaceShouldPreserveDisabledExistingSpace() {
        KnowledgeSpaceServiceImpl service = new KnowledgeSpaceServiceImpl(kbSpaceMapper, kbSpaceMemberMapper);
        KbSpace existingSpace = new KbSpace();
        existingSpace.setId(KnowledgeSpaceService.DEFAULT_SPACE_ID);
        existingSpace.setSpaceName("Retired default space");
        existingSpace.setDescription("Disabled by an administrator");
        existingSpace.setStatus(0);
        when(kbSpaceMapper.selectById(KnowledgeSpaceService.DEFAULT_SPACE_ID)).thenReturn(existingSpace);

        service.ensureDefaultSpace();

        // 启动过程不得将被禁用的默认空间悄然改为启用状态。
        verify(kbSpaceMapper, never()).insert(existingSpace);
        verify(kbSpaceMapper, never()).update(existingSpace);
        assertEquals(0, existingSpace.getStatus());
        assertEquals("Retired default space", existingSpace.getSpaceName());
    }

    @Test
    void listAccessibleSpacesShouldNotInitializeDefaultSpace() {
        KnowledgeSpaceServiceImpl service = new KnowledgeSpaceServiceImpl(kbSpaceMapper, kbSpaceMemberMapper);
        KbSpace memberSpace = new KbSpace();
        memberSpace.setId(2001L);
        memberSpace.setStatus(1);
        when(kbSpaceMapper.selectAccessibleByUserId(1001L)).thenReturn(List.of(memberSpace));

        List<KbSpace> spaces = service.listAccessibleSpaces(1001L);

        assertEquals(1, spaces.size());
        verify(kbSpaceMapper).selectAccessibleByUserId(1001L);
        verify(kbSpaceMapper, never()).selectById(KnowledgeSpaceService.DEFAULT_SPACE_ID);
    }

    @Test
    void validateWritableShouldRejectViewerMember() {
        KnowledgeSpaceServiceImpl service = new KnowledgeSpaceServiceImpl(kbSpaceMapper, kbSpaceMemberMapper);
        KbSpace teamSpace = activeSpace(2001L);
        KbSpaceMember viewer = new KbSpaceMember();
        viewer.setRole("VIEWER");
        viewer.setStatus(1);
        when(kbSpaceMapper.selectById(2001L)).thenReturn(teamSpace);
        when(kbSpaceMemberMapper.selectActiveByUserIdAndSpaceId(1001L, 2001L)).thenReturn(viewer);

        assertThrows(BusinessException.class, () -> service.validateWritable(1001L, 2001L));
    }

    @Test
    void validateReadableShouldRejectDefaultSpaceWithoutActiveMembership() {
        KnowledgeSpaceServiceImpl service = new KnowledgeSpaceServiceImpl(kbSpaceMapper, kbSpaceMemberMapper);
        KbSpace defaultSpace = activeSpace(KnowledgeSpaceService.DEFAULT_SPACE_ID);
        when(kbSpaceMapper.selectById(KnowledgeSpaceService.DEFAULT_SPACE_ID)).thenReturn(defaultSpace);
        when(kbSpaceMemberMapper.selectActiveByUserIdAndSpaceId(1001L, KnowledgeSpaceService.DEFAULT_SPACE_ID))
                .thenReturn(null);

        assertThrows(BusinessException.class,
                () -> service.validateReadable(1001L, KnowledgeSpaceService.DEFAULT_SPACE_ID));
    }

    private KbSpace activeSpace(Long spaceId) {
        KbSpace space = new KbSpace();
        space.setId(spaceId);
        space.setStatus(1);
        return space;
    }
}
