package com.payment.agent.mcp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description Standalone MCP server bootstrap for enterprise knowledge tools.
 */
@SpringBootApplication(scanBasePackages = {
        "com.payment.agent.mcp",
        "com.payment.agent.tool.service",
        "com.payment.agent.rag.config",
        "com.payment.agent.rag.service",
        "com.payment.agent.common"
})
public class PaymentMcpServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(PaymentMcpServerApplication.class, args);
    }
}
