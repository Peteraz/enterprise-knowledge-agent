package com.payment.agent;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.mybatis.spring.annotation.MapperScan;

/**
 * 支付智能体应用启动类。
 */
@SpringBootApplication(scanBasePackages = "com.payment.agent")
@MapperScan("com.payment.agent.**.mapper")
public class PaymentAgentApplication {

    public static void main(String[] args) {
        SpringApplication.run(PaymentAgentApplication.class, args);
    }
}
