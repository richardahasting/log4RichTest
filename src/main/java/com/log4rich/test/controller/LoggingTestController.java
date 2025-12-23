package com.log4rich.test.controller;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.ThreadContext;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;
import org.apache.logging.log4j.message.SimpleMessage;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Supplier;

/**
 * Comprehensive logging test controller that exercises all aspects of
 * the log4j2-log4Rich bridge through both direct log4j2 API and SLF4J.
 */
@RestController
@RequestMapping("/api/log")
public class LoggingTestController {

    // Direct log4j2 API
    private static final Logger log4j2 = LogManager.getLogger(LoggingTestController.class);

    // SLF4J API (routes through bridge)
    private static final org.slf4j.Logger slf4j = LoggerFactory.getLogger(LoggingTestController.class);

    // Markers for testing
    private static final Marker SQL_MARKER = MarkerManager.getMarker("SQL");
    private static final Marker AUDIT_MARKER = MarkerManager.getMarker("AUDIT");
    private static final Marker PERFORMANCE_MARKER = MarkerManager.getMarker("PERFORMANCE");

    private final AtomicLong requestCounter = new AtomicLong(0);

    /**
     * Basic logging test - exercises all log levels and parameterized logging.
     */
    @GetMapping("/test")
    public ResponseEntity<Map<String, Object>> testBasicLogging() {
        long requestId = requestCounter.incrementAndGet();
        String reqId = "req-" + requestId;

        // Set up context
        ThreadContext.put("requestId", reqId);
        ThreadContext.put("endpoint", "/api/log/test");
        ThreadContext.put("timestamp", String.valueOf(System.currentTimeMillis()));

        try {
            log4j2.info("========== Starting basic logging test (request: {}) ==========", requestId);

            // Test all log levels
            log4j2.trace("TRACE message for request {}", requestId);
            log4j2.debug("DEBUG message for request {}", requestId);
            log4j2.info("INFO message for request {}", requestId);
            log4j2.warn("WARN message for request {}", requestId);
            log4j2.error("ERROR message for request {}", requestId);

            // Test parameterized logging with different param counts
            log4j2.info("No params");
            log4j2.info("One param: {}", "value1");
            log4j2.info("Two params: {} and {}", "value1", "value2");
            log4j2.info("Three params: {}, {}, {}", "a", "b", "c");
            log4j2.info("Four params: {}, {}, {}, {}", 1, 2, 3, 4);
            log4j2.info("Five params: {}, {}, {}, {}, {}", 1, 2, 3, 4, 5);

            // Test with complex objects
            Map<String, Object> complexObject = new HashMap<>();
            complexObject.put("id", requestId);
            complexObject.put("type", "test");
            complexObject.put("data", Arrays.asList(1, 2, 3));
            log4j2.info("Complex object logging: {}", complexObject);

            // Test array logging
            String[] stringArray = {"one", "two", "three"};
            int[] intArray = {1, 2, 3, 4, 5};
            log4j2.info("String array: {}", (Object) stringArray);
            log4j2.info("Int array: {}", intArray);

            // SLF4J logging for comparison
            slf4j.info("SLF4J: Basic logging test for request {}", requestId);
            slf4j.debug("SLF4J: Debug message with params: a={}, b={}", "alpha", "beta");

            log4j2.info("========== Basic logging test completed ==========");

            Map<String, Object> result = new HashMap<>();
            result.put("status", "success");
            result.put("requestId", reqId);
            result.put("message", "Basic logging test completed");
            result.put("testsRun", 15);

            return ResponseEntity.ok(result);

        } finally {
            ThreadContext.clearAll();
        }
    }

    /**
     * Test all log levels explicitly.
     */
    @GetMapping("/levels")
    public ResponseEntity<Map<String, Object>> testLogLevels() {
        ThreadContext.put("test", "levels");

        try {
            log4j2.info("Testing all log levels...");

            // Test isEnabled methods
            Map<String, Boolean> enabledLevels = new LinkedHashMap<>();
            enabledLevels.put("trace", log4j2.isTraceEnabled());
            enabledLevels.put("debug", log4j2.isDebugEnabled());
            enabledLevels.put("info", log4j2.isInfoEnabled());
            enabledLevels.put("warn", log4j2.isWarnEnabled());
            enabledLevels.put("error", log4j2.isErrorEnabled());
            enabledLevels.put("fatal", log4j2.isFatalEnabled());

            log4j2.info("Level enabled status: {}", enabledLevels);

            // Log at each level
            log4j2.trace("This is a TRACE message - finest granularity");
            log4j2.debug("This is a DEBUG message - debugging details");
            log4j2.info("This is an INFO message - normal operations");
            log4j2.warn("This is a WARN message - potential issues");
            log4j2.error("This is an ERROR message - error occurred");
            log4j2.fatal("This is a FATAL message - critical failure");

            Map<String, Object> result = new HashMap<>();
            result.put("status", "success");
            result.put("enabledLevels", enabledLevels);

            return ResponseEntity.ok(result);

        } finally {
            ThreadContext.clearAll();
        }
    }

    /**
     * Test exception logging with stack traces.
     */
    @GetMapping("/exception")
    public ResponseEntity<Map<String, Object>> testExceptionLogging() {
        ThreadContext.put("test", "exception");

        try {
            log4j2.info("Testing exception logging...");

            // Test simple exception
            try {
                throw new IllegalArgumentException("Test illegal argument");
            } catch (Exception e) {
                log4j2.error("Caught IllegalArgumentException", e);
            }

            // Test exception with message formatting
            try {
                throw new RuntimeException("Simulated runtime error");
            } catch (Exception e) {
                log4j2.error("Error processing request for user {}", "testUser", e);
            }

            // Test nested exceptions
            try {
                try {
                    throw new IllegalStateException("Root cause");
                } catch (Exception inner) {
                    throw new RuntimeException("Wrapper exception", inner);
                }
            } catch (Exception e) {
                log4j2.error("Caught nested exception chain", e);
            }

            // Test SLF4J exception logging
            try {
                throw new NullPointerException("Test NPE");
            } catch (Exception e) {
                slf4j.error("SLF4J exception logging test", e);
            }

            Map<String, Object> result = new HashMap<>();
            result.put("status", "success");
            result.put("message", "Exception logging test completed");
            result.put("exceptionsLogged", 4);

            return ResponseEntity.ok(result);

        } finally {
            ThreadContext.clearAll();
        }
    }

    /**
     * Test MDC/ThreadContext functionality.
     */
    @GetMapping("/mdc")
    public ResponseEntity<Map<String, Object>> testMdcLogging() {
        log4j2.info("Testing MDC/ThreadContext functionality...");

        // Test log4j2 ThreadContext (MDC)
        ThreadContext.put("userId", "user-12345");
        ThreadContext.put("sessionId", "sess-abc-def");
        ThreadContext.put("requestId", UUID.randomUUID().toString());
        ThreadContext.put("remoteIp", "192.168.1.100");

        log4j2.info("Message with ThreadContext MDC - should include userId, sessionId, etc.");

        // Test NDC (stack)
        ThreadContext.push("outer-context");
        log4j2.info("After pushing outer-context to NDC");

        ThreadContext.push("inner-context");
        log4j2.info("After pushing inner-context to NDC");

        ThreadContext.pop();
        log4j2.info("After popping inner-context from NDC");

        ThreadContext.pop();
        log4j2.info("After popping outer-context from NDC");

        // Test SLF4J MDC
        MDC.put("slf4j-key1", "value1");
        MDC.put("slf4j-key2", "value2");
        slf4j.info("SLF4J message with MDC context");
        MDC.remove("slf4j-key1");
        MDC.remove("slf4j-key2");

        // Get current context for response
        Map<String, String> contextCopy = ThreadContext.getContext();

        ThreadContext.clearAll();

        Map<String, Object> result = new HashMap<>();
        result.put("status", "success");
        result.put("capturedContext", contextCopy);
        result.put("message", "MDC/ThreadContext test completed");

        return ResponseEntity.ok(result);
    }

    /**
     * Test marker-based logging.
     */
    @GetMapping("/markers")
    public ResponseEntity<Map<String, Object>> testMarkerLogging() {
        ThreadContext.put("test", "markers");

        try {
            log4j2.info("Testing marker-based logging...");

            // SQL marker
            log4j2.debug(SQL_MARKER, "SELECT * FROM users WHERE id = ?");
            log4j2.debug(SQL_MARKER, "INSERT INTO audit_log VALUES (?, ?, ?)");

            // Audit marker
            log4j2.info(AUDIT_MARKER, "User 'admin' logged in successfully");
            log4j2.warn(AUDIT_MARKER, "Failed login attempt for user 'hacker'");

            // Performance marker
            log4j2.info(PERFORMANCE_MARKER, "Request processed in {} ms", 42);
            log4j2.warn(PERFORMANCE_MARKER, "Slow query detected: {} ms", 5000);

            // Nested markers
            Marker childMarker = MarkerManager.getMarker("DB_QUERY").setParents(SQL_MARKER);
            log4j2.debug(childMarker, "Executing database query with parent marker");

            Map<String, Object> result = new HashMap<>();
            result.put("status", "success");
            result.put("markersUsed", Arrays.asList("SQL", "AUDIT", "PERFORMANCE", "DB_QUERY"));

            return ResponseEntity.ok(result);

        } finally {
            ThreadContext.clearAll();
        }
    }

    /**
     * Test Supplier-based lazy logging (log4j2 feature).
     */
    @GetMapping("/lazy")
    public ResponseEntity<Map<String, Object>> testLazyLogging() {
        ThreadContext.put("test", "lazy");
        AtomicLong expensiveCallCount = new AtomicLong(0);

        try {
            log4j2.info("Testing lazy/Supplier-based logging...");

            // Supplier for expensive computation
            Supplier<String> expensiveSupplier = () -> {
                expensiveCallCount.incrementAndGet();
                // Simulate expensive computation
                try {
                    Thread.sleep(10);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                return "Expensive result computed at " + System.currentTimeMillis();
            };

            // This should only evaluate if TRACE is enabled
            log4j2.trace("Trace with supplier: {}", expensiveSupplier);

            // This should only evaluate if DEBUG is enabled
            log4j2.debug("Debug with supplier: {}", expensiveSupplier);

            // This should always evaluate (INFO is typically enabled)
            log4j2.info("Info with supplier: {}", expensiveSupplier);

            Map<String, Object> result = new HashMap<>();
            result.put("status", "success");
            result.put("expensiveCallCount", expensiveCallCount.get());
            result.put("message", "Lazy logging demonstrates that expensive operations " +
                    "are only computed when the log level is enabled");

            return ResponseEntity.ok(result);

        } finally {
            ThreadContext.clearAll();
        }
    }

    /**
     * Test Message object logging.
     */
    @GetMapping("/messages")
    public ResponseEntity<Map<String, Object>> testMessageLogging() {
        ThreadContext.put("test", "messages");

        try {
            log4j2.info("Testing Message object logging...");

            // SimpleMessage
            log4j2.info(new SimpleMessage("This is a SimpleMessage object"));

            // Formatted message equivalent
            log4j2.info("Standard formatted message with {} and {}", "param1", "param2");

            Map<String, Object> result = new HashMap<>();
            result.put("status", "success");
            result.put("message", "Message object logging test completed");

            return ResponseEntity.ok(result);

        } finally {
            ThreadContext.clearAll();
        }
    }

    /**
     * Performance test - log many messages rapidly.
     */
    @GetMapping("/performance")
    public ResponseEntity<Map<String, Object>> testPerformance(
            @RequestParam(defaultValue = "10000") int count,
            @RequestParam(defaultValue = "false") boolean withMdc) {

        ThreadContext.put("test", "performance");

        if (withMdc) {
            ThreadContext.put("perfTest", "true");
            ThreadContext.put("messageCount", String.valueOf(count));
        }

        try {
            log4j2.info("Starting performance test: {} messages, MDC={}", count, withMdc);

            long startTime = System.nanoTime();

            for (int i = 0; i < count; i++) {
                log4j2.debug("Performance test message {} of {} at timestamp {}",
                        i, count, System.nanoTime());
            }

            long endTime = System.nanoTime();
            double durationMs = (endTime - startTime) / 1_000_000.0;
            double messagesPerSecond = count / (durationMs / 1000.0);

            log4j2.info("Performance test completed: {} messages in {:.2f} ms ({:.0f} msg/sec)",
                    count, durationMs, messagesPerSecond);

            Map<String, Object> result = new HashMap<>();
            result.put("status", "success");
            result.put("messageCount", count);
            result.put("durationMs", durationMs);
            result.put("messagesPerSecond", messagesPerSecond);
            result.put("withMdc", withMdc);

            return ResponseEntity.ok(result);

        } finally {
            ThreadContext.clearAll();
        }
    }

    /**
     * Comprehensive test - runs all logging scenarios.
     */
    @GetMapping("/comprehensive")
    public ResponseEntity<Map<String, Object>> runComprehensiveTest() {
        ThreadContext.put("test", "comprehensive");
        List<String> testsRun = new ArrayList<>();

        try {
            log4j2.info("========================================");
            log4j2.info("Starting Comprehensive Logging Test Suite");
            log4j2.info("========================================");

            // 1. Basic levels
            log4j2.trace("Test 1: TRACE level");
            log4j2.debug("Test 1: DEBUG level");
            log4j2.info("Test 1: INFO level");
            log4j2.warn("Test 1: WARN level");
            log4j2.error("Test 1: ERROR level");
            log4j2.fatal("Test 1: FATAL level");
            testsRun.add("log-levels");

            // 2. Parameterized logging
            log4j2.info("Test 2: param={}", "value");
            log4j2.info("Test 2: p1={}, p2={}, p3={}", 1, 2, 3);
            testsRun.add("parameterized-logging");

            // 3. Exception logging
            try {
                throw new RuntimeException("Comprehensive test exception");
            } catch (Exception e) {
                log4j2.error("Test 3: Exception with stack trace", e);
            }
            testsRun.add("exception-logging");

            // 4. MDC/ThreadContext
            ThreadContext.put("testKey", "testValue");
            log4j2.info("Test 4: Message with MDC context");
            ThreadContext.remove("testKey");
            testsRun.add("mdc-context");

            // 5. NDC stack
            ThreadContext.push("level1");
            ThreadContext.push("level2");
            log4j2.info("Test 5: Message with NDC stack");
            ThreadContext.pop();
            ThreadContext.pop();
            testsRun.add("ndc-stack");

            // 6. Markers
            log4j2.info(SQL_MARKER, "Test 6: SQL marker message");
            log4j2.info(AUDIT_MARKER, "Test 6: AUDIT marker message");
            testsRun.add("markers");

            // 7. Supplier logging
            log4j2.info("Test 7: Supplier result: {}", (Supplier<String>) () -> "computed-value");
            testsRun.add("supplier-logging");

            // 8. SLF4J API
            slf4j.info("Test 8: SLF4J logging through bridge");
            slf4j.debug("Test 8: SLF4J with params: {}, {}", "a", "b");
            testsRun.add("slf4j-api");

            // 9. Complex objects
            Map<String, Object> obj = new HashMap<>();
            obj.put("nested", Map.of("key", "value"));
            obj.put("list", Arrays.asList(1, 2, 3));
            log4j2.info("Test 9: Complex object: {}", obj);
            testsRun.add("complex-objects");

            // 10. Null handling
            log4j2.info("Test 10: Null value: {}", (Object) null);
            log4j2.info("Test 10: Mixed nulls: {}, {}, {}", "valid", null, "also-valid");
            testsRun.add("null-handling");

            log4j2.info("========================================");
            log4j2.info("Comprehensive Test Suite Completed");
            log4j2.info("Tests run: {}", testsRun.size());
            log4j2.info("========================================");

            Map<String, Object> result = new HashMap<>();
            result.put("status", "success");
            result.put("testsRun", testsRun);
            result.put("testCount", testsRun.size());

            return ResponseEntity.ok(result);

        } finally {
            ThreadContext.clearAll();
        }
    }
}
