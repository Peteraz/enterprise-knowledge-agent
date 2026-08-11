package com.payment.agent.common.security;

/**
 * 知识空间访问权限校验器。
 */
public interface SpaceAccessValidator {

    void validateReadable(Long userId, Long spaceId);
}
