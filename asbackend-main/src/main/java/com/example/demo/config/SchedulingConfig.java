package com.example.demo.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 🕐 SCHEDULING CONFIGURATION
 * 
 * Enables scheduled tasks for automatic order cancellation
 */
@Configuration
@EnableScheduling
public class SchedulingConfig {
    // This configuration enables @Scheduled annotations
    // The AutoCancellationService will run scheduled jobs to check for expired/failed orders
}
