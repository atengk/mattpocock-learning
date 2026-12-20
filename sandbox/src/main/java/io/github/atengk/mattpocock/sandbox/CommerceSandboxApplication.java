package io.github.atengk.mattpocock.sandbox;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.time.Clock;

/**
 * 电商订单履约与优惠券核销演练靶场 Spring Boot 启动入口
 *
 * @author Ateng
 * @since 2026-12-20
 */
@SpringBootApplication
public class CommerceSandboxApplication {

    public static void main(String[] args) {
        SpringApplication.run(CommerceSandboxApplication.class, args);
    }

    /**
     * 注入统一系统时钟接缝，便于领域模块与测试替换确定性时间
     *
     * @return 默认 UTC 时钟实例
     */
    @Bean
    public Clock systemClock() {
        return Clock.systemUTC();
    }
}
