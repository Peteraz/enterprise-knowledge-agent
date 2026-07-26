package com.payment.agent.agent.repository;

import com.payment.agent.agent.domain.model.AgentRunState;
import java.util.Optional;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Agent state repository.
 */
public interface AgentStateRepository {

    void save(AgentRunState state);

    Optional<AgentRunState> findByRunId(String runId);
}
