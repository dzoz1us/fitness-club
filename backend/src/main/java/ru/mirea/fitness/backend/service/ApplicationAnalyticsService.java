package ru.mirea.fitness.backend.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ru.mirea.fitness.backend.dto.ApplicationAnalyticsResponse;
import ru.mirea.fitness.backend.entity.MembershipApplication;
import ru.mirea.fitness.backend.repository.MembershipApplicationRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
@Transactional(readOnly = true)
public class ApplicationAnalyticsService {

    private final MembershipApplicationRepository applicationRepository;

    public ApplicationAnalyticsService(
            MembershipApplicationRepository applicationRepository
    ) {
        this.applicationRepository = applicationRepository;
    }

    public ApplicationAnalyticsResponse getApplicationAnalytics() {
        List<MembershipApplication> activeApplications =
                applicationRepository.findByArchivedFalse();

        List<MembershipApplication> archivedApplications =
                applicationRepository.findByArchivedTrue();

        Map<String, Long> applicationsByStatus = new TreeMap<>();
        Map<String, Long> applicationsByMembershipType = new TreeMap<>();

        BigDecimal totalRequestedAmount = BigDecimal.ZERO;

        for (MembershipApplication application : activeApplications) {
            String status = normalize(application.getStatus());
            String membershipType = normalize(application.getMembershipType());

            applicationsByStatus.merge(status, 1L, Long::sum);

            applicationsByMembershipType.merge(
                    membershipType,
                    1L,
                    Long::sum
            );

            if (application.getPrice() != null) {
                totalRequestedAmount =
                        totalRequestedAmount.add(application.getPrice());
            }
        }

        return new ApplicationAnalyticsResponse(
                activeApplications.size(),
                archivedApplications.size(),
                applicationsByStatus,
                applicationsByMembershipType,
                totalRequestedAmount
        );
    }

    private String normalize(String value) {
        if (value == null || value.isBlank()) {
            return "UNKNOWN";
        }

        return value.trim().toUpperCase();
    }
}