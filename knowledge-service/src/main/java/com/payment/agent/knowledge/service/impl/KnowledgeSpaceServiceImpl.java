package com.payment.agent.knowledge.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.payment.agent.common.exception.BusinessException;
import com.payment.agent.common.exception.ErrorCode;
import com.payment.agent.knowledge.domain.entity.KbSpace;
import com.payment.agent.knowledge.domain.entity.KbSpaceMember;
import com.payment.agent.knowledge.mapper.KbSpaceMemberMapper;
import com.payment.agent.knowledge.mapper.KbSpaceMapper;
import com.payment.agent.knowledge.service.KnowledgeSpaceService;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 知识空间服务实现。
 */
@Service
public class KnowledgeSpaceServiceImpl implements KnowledgeSpaceService {

    private static final int ACTIVE_STATUS = 1;
    private static final String ROLE_VIEWER = "VIEWER";

    private final KbSpaceMapper kbSpaceMapper;
    private final KbSpaceMemberMapper kbSpaceMemberMapper;

    public KnowledgeSpaceServiceImpl(KbSpaceMapper kbSpaceMapper, KbSpaceMemberMapper kbSpaceMemberMapper) {
        this.kbSpaceMapper = kbSpaceMapper;
        this.kbSpaceMemberMapper = kbSpaceMemberMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public KbSpace ensureDefaultSpace() {
        KbSpace existingSpace = kbSpaceMapper.selectById(DEFAULT_SPACE_ID);
        if (existingSpace != null) {
            return activateDefaultSpace(existingSpace);
        }

        KbSpace defaultSpace = new KbSpace();
        defaultSpace.setId(DEFAULT_SPACE_ID);
        defaultSpace.setSpaceName(DEFAULT_SPACE_NAME);
        defaultSpace.setDescription(DEFAULT_SPACE_DESCRIPTION);
        defaultSpace.setStatus(ACTIVE_STATUS);
        kbSpaceMapper.insert(defaultSpace);
        return defaultSpace;
    }

    @Override
    public List<KbSpace> listAccessibleSpaces(Long userId) {
        validateUser(userId);
        ensureDefaultSpace();
        List<Long> memberSpaceIds = kbSpaceMemberMapper.selectList(new LambdaQueryWrapper<KbSpaceMember>()
                        .eq(KbSpaceMember::getUserId, userId)
                        .eq(KbSpaceMember::getStatus, ACTIVE_STATUS))
                .stream()
                .map(KbSpaceMember::getSpaceId)
                .filter(Objects::nonNull)
                .toList();

        return kbSpaceMapper.selectList(new LambdaQueryWrapper<KbSpace>()
                .eq(KbSpace::getStatus, ACTIVE_STATUS)
                .and(wrapper -> wrapper
                        .eq(KbSpace::getId, DEFAULT_SPACE_ID)
                        .or(!memberSpaceIds.isEmpty(), item -> item.in(KbSpace::getId, memberSpaceIds)))
                .orderByAsc(KbSpace::getId));
    }

    @Override
    public void validateReadable(Long userId, Long spaceId) {
        validateUser(userId);
        KbSpace space = activeSpace(spaceId);
        if (DEFAULT_SPACE_ID.equals(space.getId())) {
            return;
        }
        if (activeMember(userId, space.getId()) == null) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "No permission to access knowledge space: " + spaceId);
        }
    }

    @Override
    public void validateWritable(Long userId, Long spaceId) {
        validateUser(userId);
        KbSpace space = activeSpace(spaceId);
        if (DEFAULT_SPACE_ID.equals(space.getId())) {
            return;
        }
        KbSpaceMember member = activeMember(userId, space.getId());
        if (member == null || ROLE_VIEWER.equalsIgnoreCase(member.getRole())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "No permission to write knowledge space: " + spaceId);
        }
    }

    private KbSpace activeSpace(Long spaceId) {
        if (spaceId == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "spaceId is required");
        }
        KbSpace space = kbSpaceMapper.selectById(spaceId);
        if (space == null || !Integer.valueOf(ACTIVE_STATUS).equals(space.getStatus())) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "Knowledge space not found: " + spaceId);
        }
        return space;
    }

    private KbSpaceMember activeMember(Long userId, Long spaceId) {
        return kbSpaceMemberMapper.selectOne(new LambdaQueryWrapper<KbSpaceMember>()
                .eq(KbSpaceMember::getUserId, userId)
                .eq(KbSpaceMember::getSpaceId, spaceId)
                .eq(KbSpaceMember::getStatus, ACTIVE_STATUS)
                .last("limit 1"));
    }

    private void validateUser(Long userId) {
        if (userId == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "Unauthorized");
        }
    }

    private KbSpace activateDefaultSpace(KbSpace existingSpace) {
        boolean changed = false;
        if (!DEFAULT_SPACE_NAME.equals(existingSpace.getSpaceName())) {
            existingSpace.setSpaceName(DEFAULT_SPACE_NAME);
            changed = true;
        }
        if (!DEFAULT_SPACE_DESCRIPTION.equals(existingSpace.getDescription())) {
            existingSpace.setDescription(DEFAULT_SPACE_DESCRIPTION);
            changed = true;
        }
        if (!Integer.valueOf(ACTIVE_STATUS).equals(existingSpace.getStatus())) {
            existingSpace.setStatus(ACTIVE_STATUS);
            changed = true;
        }
        if (changed) {
            kbSpaceMapper.updateById(existingSpace);
        }
        return existingSpace;
    }
}
