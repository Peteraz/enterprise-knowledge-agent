package com.payment.agent.knowledge.service;

import com.payment.agent.knowledge.domain.entity.KbSpace;
import java.util.List;

/**
 * 知识空间服务，负责维护知识库空间的基础数据。
 */
public interface KnowledgeSpaceService {

    Long DEFAULT_SPACE_ID = 1L;
    String DEFAULT_SPACE_NAME = "默认知识库";
    String DEFAULT_SPACE_DESCRIPTION = "系统默认知识空间，用于未选择部门或团队空间时的文档上传与检索。";

    /**
     * 确保系统默认知识空间存在，重复执行不会创建多条数据。
     */
    KbSpace ensureDefaultSpace();

    /**
     * 查询当前用户可访问的知识空间。
     */
    List<KbSpace> listAccessibleSpaces(Long userId);

    /**
     * 校验当前用户是否可以读取指定知识空间。
     */
    void validateReadable(Long userId, Long spaceId);

    /**
     * 校验当前用户是否可以向指定知识空间写入文档。
     */
    void validateWritable(Long userId, Long spaceId);
}
