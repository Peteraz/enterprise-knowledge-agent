package com.payment.agent.mcp;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.payment.agent.common.ai.AiChatService;
import com.payment.agent.rag.service.EmbeddingService;
import com.payment.agent.rag.service.VectorStoreService;
import com.payment.agent.tool.mapper.ToolErrorCodeMapper;
import com.payment.agent.tool.mapper.ToolOrderMapper;
import com.payment.agent.tool.service.KnowledgeToolService;
import com.payment.agent.tool.service.PaymentToolService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.ApplicationContext;

/**
 * 支付 MCP 服务启动类单元测试。
 */
@SpringBootTest(
        classes = PaymentMcpServerApplication.class,
        properties = {
                "payment-agent.mcp.security.api-key=test-mcp-api-key",
                "spring.datasource.url=jdbc:h2:mem:mcp;MODE=MySQL;DB_CLOSE_DELAY=-1",
                "spring.datasource.driver-class-name=org.h2.Driver",
                "spring.datasource.username=sa",
                "spring.datasource.password=",
                "spring.ai.openai.api-key=test-key"
        }
)
class PaymentMcpServerApplicationTest {

    @Autowired
    private ApplicationContext applicationContext;

    @MockBean
    private PaymentToolService paymentToolService;

    @MockBean
    private KnowledgeToolService knowledgeToolService;

    @MockBean
    private VectorStoreService vectorStoreService;

    @MockBean
    private EmbeddingService embeddingService;

    @MockBean
    private AiChatService aiChatService;

    @Test
    void standaloneMcpApplicationShouldStartWithItsOwnConfiguration() {
        assertNotNull(applicationContext.getBean(PaymentMcpServerApplication.class));
        assertNotNull(applicationContext.getBean(PaymentToolService.class));
        assertNotNull(applicationContext.getBean(KnowledgeToolService.class));
        assertNotNull(applicationContext.getBean(ToolOrderMapper.class));
        assertNotNull(applicationContext.getBean(ToolErrorCodeMapper.class));
    }
}
