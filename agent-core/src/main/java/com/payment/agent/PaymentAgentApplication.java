package com.payment.agent;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.mybatis.spring.annotation.MapperScan;

/**
 * @author Payment Agent Team
 * @since 0.0.1
 * @description AI Enterprise Knowledge Hub application bootstrap.
 */
@SpringBootApplication(scanBasePackages = "com.payment.agent")
@MapperScan("com.payment.agent.**.mapper")
public class PaymentAgentApplication {

    public static void main(String[] args) {
        SpringApplication.run(PaymentAgentApplication.class, args);
    }
}
