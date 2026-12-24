package com.baranwalbandhan.metrimonial.scheduler;

import com.baranwalbandhan.metrimonial.service.SubscriptionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class SubscriptionScheduler {

    private static final Logger log = LoggerFactory.getLogger(SubscriptionScheduler.class);

    private final SubscriptionService subscriptionService;

    public SubscriptionScheduler(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    // Runs daily at 00:00 IST: marks overdue subscriptions inactive, sets user.isPremium=false, notifies user & admin
    @Scheduled(
            cron = "${app.scheduler.expire-cron:0 0 0 * * *}",
            zone = "${app.scheduler.zone:Asia/Kolkata}"
    )
    public void expireSubscriptions() {
        log.info("Starting scheduled subscription expiry job");
        try {
            subscriptionService.expireOverdueSubscriptions();
            log.info("Completed scheduled subscription expiry job");
        } catch (Exception ex) {
            log.error("Subscription expiry job failed", ex);
        }
    }

    // Runs daily at 09:00 IST: sends renewal reminders for subscriptions expiring within 24 hours
    @Scheduled(
            cron = "${app.scheduler.reminder-cron:0 0 9 * * *}",
            zone = "${app.scheduler.zone:Asia/Kolkata}"
    )
    public void notifyBeforeExpiry() {
        log.info("Starting scheduled subscription renewal reminder job");
        try {
            subscriptionService.sendExpiryReminders();
            log.info("Completed scheduled subscription renewal reminder job");
        } catch (Exception ex) {
            log.error("Subscription renewal reminder job failed", ex);
        }
    }
}
