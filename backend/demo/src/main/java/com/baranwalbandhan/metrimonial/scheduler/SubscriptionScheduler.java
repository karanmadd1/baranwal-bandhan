package com.baranwalbandhan.metrimonial.scheduler;

import com.baranwalbandhan.metrimonial.entity.Subscription;
import com.baranwalbandhan.metrimonial.entity.User;
import com.baranwalbandhan.metrimonial.repository.SubscriptionRepository;
import com.baranwalbandhan.metrimonial.repository.UserRepository;
import com.baranwalbandhan.metrimonial.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class SubscriptionScheduler {

    @Autowired
    private SubscriptionRepository subscriptionRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private NotificationService notificationService;

    // 🔥 Runs every day at midnight
    @Scheduled(cron = "0 0 0 * * ?")
    public void expireSubscriptions() {

        List<Subscription> expiredSubs =
                subscriptionRepository.findByActiveTrueAndEndDateBefore(LocalDateTime.now());

        for (Subscription sub : expiredSubs) {

            // 🔥 EXTRA SAFETY (optional but good)
            if (!sub.isActive()) continue;

            sub.setActive(false);
            subscriptionRepository.save(sub);

            User user = userRepository.findByEmail(sub.getEmail())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            user.setPremium(false);
            userRepository.save(user);

            notificationService.createNotification(
                    user.getEmail(),
                    "Your subscription has expired."
            );

            notificationService.createNotification(
                    "admin@gmail.com",
                    "Subscription expired for user: " + user.getEmail()
            );
        }
    }

    @Scheduled(cron = "0 0 9 * * ?") // daily at 9 AM
    public void notifyBeforeExpiry() {

        List<Subscription> subs = subscriptionRepository.findByActiveTrue();

        for (Subscription sub : subs) {

            // 🔥 Check if expiring tomorrow
            if (sub.getEndDate().minusDays(1).isBefore(LocalDateTime.now())
                    && sub.getEndDate().isAfter(LocalDateTime.now())) {

                notificationService.createNotification(
                        sub.getEmail(),
                        "Your subscription will expire tomorrow. Please renew.",
                        "SUBSCRIPTION_REMINDER"
                );
            }
        }
    }

}