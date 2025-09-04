package com.example.carins.scheduling;

import com.example.carins.model.InsurancePolicy;
import com.example.carins.repo.InsurancePolicyRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Duration;
import java.util.HashSet;
import java.util.Set;

@Component
public class PolicyExpirationLogger {

    private final Logger logger = LoggerFactory.getLogger(PolicyExpirationLogger.class);
    private final InsurancePolicyRepository policyRepo;


    private final Set<Long> loggedPolicies = new HashSet<>();

    public PolicyExpirationLogger(InsurancePolicyRepository policyRepo) {
        this.policyRepo = policyRepo;
    }


    @Scheduled(fixedRate = 10 * 60 * 1000)
    public void logExpiredPolicies() {
        LocalDateTime now = LocalDateTime.now();

        for (InsurancePolicy policy : policyRepo.findAll()) {
            LocalDate endDate = policy.getEndDate();
            if (endDate == null || loggedPolicies.contains(policy.getId())) continue;


            LocalDateTime expirationTime = endDate.atStartOfDay();

            Duration duration = Duration.between(expirationTime, now);
            if (!duration.isNegative() && duration.toHours() < 1) {
                logger.info("Policy {} for car {} expired on {}", policy.getId(), policy.getCar().getId(), endDate);
                loggedPolicies.add(policy.getId());
            }
        }
    }
}
