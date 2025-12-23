package com.log4rich.test;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.ThreadContext;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Spring Boot Test Harness for log4Rich via log4j2-log4Rich bridge.
 *
 * This application exercises:
 * - SLF4J -> log4j2 API -> log4Rich logging chain
 * - Direct log4j2 API usage -> log4Rich
 * - Spring Boot auto-configuration logging
 * - Hibernate/JPA logging
 * - Security logging
 * - Actuator logging
 * - Scheduled task logging
 * - Async task logging
 * - Cache operations logging
 * - AOP/Aspect logging
 */
@SpringBootApplication
@EnableCaching
@EnableScheduling
@EnableAsync
public class Log4RichTestApplication {

    // Direct log4j2 API logger (uses our bridge)
    private static final Logger log4j2Logger = LogManager.getLogger(Log4RichTestApplication.class);

    // SLF4J logger (routes through log4j-slf4j2-impl to our bridge)
    private static final org.slf4j.Logger slf4jLogger = LoggerFactory.getLogger(Log4RichTestApplication.class);

    public static void main(String[] args) {
        // Test log4j2 ThreadContext (MDC equivalent)
        ThreadContext.put("application", "log4rich-test");
        ThreadContext.put("startTime", String.valueOf(System.currentTimeMillis()));

        log4j2Logger.info("========================================");
        log4j2Logger.info("Starting log4Rich Spring Boot Test Harness");
        log4j2Logger.info("========================================");

        // Test different log levels with log4j2 API
        log4j2Logger.trace("TRACE: Finest granularity logging");
        log4j2Logger.debug("DEBUG: Debugging information");
        log4j2Logger.info("INFO: Informational messages");
        log4j2Logger.warn("WARN: Warning conditions");
        log4j2Logger.error("ERROR: Error conditions");
        log4j2Logger.fatal("FATAL: Critical failures");

        // Test parameterized logging (log4j2 style)
        log4j2Logger.info("Testing parameterized logging: name={}, value={}", "testParam", 42);
        log4j2Logger.info("Multiple params: a={}, b={}, c={}, d={}", 1, 2, 3, 4);

        // Test SLF4J logging
        slf4jLogger.info("========================================");
        slf4jLogger.info("Testing SLF4J API through the bridge chain");
        slf4jLogger.info("========================================");

        // SLF4J MDC (should work through the bridge)
        MDC.put("slf4j-context", "active");
        slf4jLogger.info("SLF4J message with MDC context");
        slf4jLogger.debug("SLF4J debug with params: user={}, session={}", "testUser", "sess-123");
        MDC.remove("slf4j-context");

        try {
            SpringApplication.run(Log4RichTestApplication.class, args);
        } catch (Exception e) {
            log4j2Logger.error("Failed to start application", e);
            throw e;
        }
    }

    @Bean
    CommandLineRunner startupRunner() {
        return args -> {
            log4j2Logger.info("========================================");
            log4j2Logger.info("Application started successfully!");
            log4j2Logger.info("========================================");

            // Exercise exception logging
            try {
                throw new RuntimeException("Test exception for logging");
            } catch (Exception e) {
                log4j2Logger.error("Caught test exception", e);
            }

            // Log system information
            log4j2Logger.info("Java Version: {}", System.getProperty("java.version"));
            log4j2Logger.info("Working Directory: {}", System.getProperty("user.dir"));
            log4j2Logger.info("Available Processors: {}", Runtime.getRuntime().availableProcessors());
            log4j2Logger.info("Max Memory: {} MB", Runtime.getRuntime().maxMemory() / (1024 * 1024));

            // Test ThreadContext stack (NDC equivalent)
            ThreadContext.push("startup");
            ThreadContext.push("initialization");
            log4j2Logger.info("Message with NDC stack context");
            ThreadContext.pop();
            ThreadContext.pop();

            log4j2Logger.info("========================================");
            log4j2Logger.info("Access the test endpoints:");
            log4j2Logger.info("  http://localhost:8080/api/log/test");
            log4j2Logger.info("  http://localhost:8080/api/log/levels");
            log4j2Logger.info("  http://localhost:8080/api/log/performance");
            log4j2Logger.info("  http://localhost:8080/api/log/exception");
            log4j2Logger.info("  http://localhost:8080/api/log/mdc");
            log4j2Logger.info("  http://localhost:8080/api/data/users");
            log4j2Logger.info("  http://localhost:8080/actuator/health");
            log4j2Logger.info("========================================");
        };
    }
}
