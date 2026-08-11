package com.payment.agent.agent.repository;

import com.payment.agent.agent.domain.model.AgentRunState;
import java.util.Optional;

/**
 * 智能体状态仓储接口。
 */
public interface AgentStateRepository {

    void save(AgentRunState state);

    Optional<AgentRunState> findByRunId(String runId);
}
