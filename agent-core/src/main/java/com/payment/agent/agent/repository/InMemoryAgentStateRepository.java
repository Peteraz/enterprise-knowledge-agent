package com.payment.agent.agent.repository;

import com.payment.agent.agent.domain.model.AgentRunState;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import org.springframework.stereotype.Repository;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description In-memory Agent state storage for single-node development.
 */
@Repository
public class InMemoryAgentStateRepository implements AgentStateRepository {

    private final ConcurrentMap<String, AgentRunState> states = new ConcurrentHashMap<>();

    @Override
    public void save(AgentRunState state) {
        states.put(state.getRunId(), state);
    }

    @Override
    public Optional<AgentRunState> findByRunId(String runId) {
        return Optional.ofNullable(states.get(runId));
    }
}
