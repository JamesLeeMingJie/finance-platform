package com.financeplatform.ingestionservice.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Turns on @Scheduled methods (used by the outbox relay). */
@Configuration
@EnableScheduling
public class SchedulingConfig {
}
