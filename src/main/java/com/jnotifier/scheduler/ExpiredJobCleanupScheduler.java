package com.jnotifier.scheduler;

import com.jnotifier.services.ApplicationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class ExpiredJobCleanupScheduler {

    private static final Logger logger = LoggerFactory.getLogger(ExpiredJobCleanupScheduler.class);

    @Autowired
    private ApplicationService applicationService;

    @Value("${jnotifier.app.expired-job-soft-delete-days:7}")
    private int graceDays = 7;

    @Scheduled(cron = "${jnotifier.cron.expired-jobs:0 0 0 * * *}")
    public void softDeleteExpiredActiveJobs() {
        LocalDate today = LocalDate.now();
        logger.info("Starting daily expired job soft-delete cron for {} (graceDays={})", today, graceDays);
        int softDeletedCount = applicationService.softDeleteExpiredActiveJobs(today, graceDays);
        logger.info("Completed daily expired job soft-delete cron. Soft-deleted {} active expired job(s).", softDeletedCount);
    }
}
