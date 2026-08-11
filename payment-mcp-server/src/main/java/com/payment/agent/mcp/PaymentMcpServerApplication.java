package com.payment.agent.mcp;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

/**
 * 支付 MCP 服务启动类。
 */
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class, scanBasePackages = {
        "com.payment.agent.mcp",
        "com.payment.agent.tool.service",
        "com.payment.agent.rag.config",
        "com.payment.agent.rag.service",
        "com.payment.agent.common"
})
// MCP 服务独立部署时需要扫描支付工具的数据访问接口。
@MapperScan("com.payment.agent.tool.mapper")
public class PaymentMcpServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(PaymentMcpServerApplication.class, args);
    }
}
