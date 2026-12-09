package com.lcs.account.shared.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** The daily jobs; each one's cron is configuration, and {@code -} turns it off. */
@Configuration
@EnableScheduling
public class SchedulingConfig {}
