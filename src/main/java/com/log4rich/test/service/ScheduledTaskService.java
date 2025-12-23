package com.log4rich.test.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.ThreadContext;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Scheduled task service to test logging from Spring's scheduling infrastructure.
 */
@Service
public class ScheduledTaskService {

    private static final Logger logger = LogManager.getLogger(ScheduledTaskService.class);
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    private final AtomicLong heartbeatCounter = new AtomicLong(0);
    private final AtomicLong statsCounter = new AtomicLong(0);

    /**
     * Heartbeat task - runs every 30 seconds.
     */
    @Scheduled(fixedRate = 30000)
    public void heartbeat() {
        long count = heartbeatCounter.incrementAndGet();
        String threadName = Thread.currentThread().getName();

        ThreadContext.put("scheduledTask", "heartbeat");
        ThreadContext.put("executionCount", String.valueOf(count));

        try {
            logger.debug("Heartbeat #{} at {} on thread {}",
                    count,
                    LocalDateTime.now().format(TIME_FORMAT),
                    threadName);
        } finally {
            ThreadContext.clearAll();
        }
    }

    /**
     * Stats task - runs every minute.
     */
    @Scheduled(fixedRate = 60000, initialDelay = 10000)
    public void collectStats() {
        long count = statsCounter.incrementAndGet();
        String threadName = Thread.currentThread().getName();

        ThreadContext.put("scheduledTask", "collectStats");
        ThreadContext.put("executionCount", String.valueOf(count));

        try {
            Runtime runtime = Runtime.getRuntime();
            long usedMemory = (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024);
            long maxMemory = runtime.maxMemory() / (1024 * 1024);
            int availableProcessors = runtime.availableProcessors();
            int activeThreads = Thread.activeCount();

            logger.info("System stats collection #{}: memory={}/{}MB, processors={}, threads={}",
                    count, usedMemory, maxMemory, availableProcessors, activeThreads);
        } finally {
            ThreadContext.clearAll();
        }
    }

    /**
     * Cron-based task - runs every 5 minutes.
     */
    @Scheduled(cron = "0 */5 * * * *")
    public void cronTask() {
        String threadName = Thread.currentThread().getName();

        ThreadContext.put("scheduledTask", "cronTask");
        ThreadContext.put("cronExpression", "0 */5 * * * *");

        try {
            logger.info("Cron task executed at {} on thread {}",
                    LocalDateTime.now().format(TIME_FORMAT),
                    threadName);
        } finally {
            ThreadContext.clearAll();
        }
    }
}
