package ru.mirea.fitness.android.model;

import java.util.List;
import java.util.Map;

public final class ApiModels {

    private ApiModels() {}

    public static class LoginRequest {
        public String username;
        public String password;

        public LoginRequest(String username, String password) {
            this.username = username;
            this.password = password;
        }
    }

    public static class RefreshRequest {
        public String refreshToken;

        public RefreshRequest(String refreshToken) {
            this.refreshToken = refreshToken;
        }
    }

    public static class LogoutRequest {
        public String refreshToken;

        public LogoutRequest(String refreshToken) {
            this.refreshToken = refreshToken;
        }
    }

    public static class AuthResponse {
        public String accessToken;
        public String refreshToken;
        public String tokenType;
        public long accessTokenExpiresIn;
    }

    public static class Page<T> {
        public List<T> content;
        public int totalPages;
        public long totalElements;
        public int number;
        public int size;
        public boolean first;
        public boolean last;
    }

    public static class Client {

        public Long id;
        public String clientUuid;
        public String clientCode;

        public String fullName;
        public String email;
        public String phone;
        public String birthDate;

        public String clientStatus;

        public Integer totalVisits;
        public Boolean marketingConsent;

        public String engagementLevel;

        public String createdAt;
        public String updatedAt;

        public Long version;
        public Boolean archived;
    }

    public static class ClientRequest {

        public String fullName;
        public String email;
        public String phone;
        public String birthDate;

        public ClientRequest(
                String fullName,
                String email,
                String phone,
                String birthDate
        ) {
            this.fullName = fullName;
            this.email = email;
            this.phone = phone;
            this.birthDate = birthDate;
        }
    }

    public static class MembershipApplication {

        public Long id;
        public Long clientId;

        public String clientFullName;

        public String membershipType;
        public String membershipTypeName;
        public String membershipTypeDescription;

        public Integer durationMonths;
        public Boolean membershipTypeActive;

        public String status;
        public String price;
        public String startDate;
        public String createdAt;
        public String comment;
    }

    public static class MembershipApplicationRequest {

        public Long clientId;
        public String membershipType;
        public String status;
        public String price;
        public String startDate;
        public String comment;

        public MembershipApplicationRequest(
                Long clientId,
                String membershipType,
                String status,
                String price,
                String startDate,
                String comment
        ) {
            this.clientId = clientId;
            this.membershipType = membershipType;
            this.status = status;
            this.price = price;
            this.startDate = startDate;
            this.comment = comment;
        }
    }

    public static class MembershipType {

        public String code;
        public String name;
        public String description;
        public Integer durationMonths;
        public Boolean active;
    }

    public static class ClientNote {

        public Long id;
        public Long clientId;
        public String content;
        public String createdAt;
        public String updatedAt;
    }

    public static class ClientNoteRequest {

        public String content;

        public ClientNoteRequest(String content) {
            this.content = content;
        }
    }

    public static class ClientTag {

        public Long id;
        public Long clientId;
        public String name;
        public String createdAt;
    }

    public static class ClientTagRequest {

        public String name;

        public ClientTagRequest(String name) {
            this.name = name;
        }
    }

    public static class BulkClientRequest {

        public List<Long> clientIds;

        public BulkClientRequest(List<Long> clientIds) {
            this.clientIds = clientIds;
        }
    }

    public static class BulkClientResponse {

        public int requested;
        public int processed;
        public String message;
    }

    public static class CsvImportResponse {

        public int totalRows;
        public int importedRows;
        public int skippedRows;
        public List<String> errors;
    }

    public static class ClientAnalytics {

        public long activeClients;
        public long archivedClients;
        public Map<String, Long> activeClientsByStatus;
        public long totalVisits;
        public double averageVisitsPerActiveClient;
    }

    public static class ApplicationAnalytics {

        public long activeApplications;
        public long archivedApplications;
        public Map<String, Long> applicationsByStatus;
        public Map<String, Long> applicationsByMembershipType;
        public String totalRequestedAmount;
    }

    public static class User {

        public Long id;
        public String username;
        public String email;
        public String role;
        public boolean enabled;
        public String createdAt;
        public String updatedAt;
    }

    public static class UserCreateRequest {

        public String username;
        public String email;
        public String password;
        public String role;

        public UserCreateRequest(
                String username,
                String email,
                String password,
                String role
        ) {
            this.username = username;
            this.email = email;
            this.password = password;
            this.role = role;
        }
    }

    public static class UserUpdateRequest {

        public String username;
        public String email;
        public String role;

        public UserUpdateRequest(
                String username,
                String email,
                String role
        ) {
            this.username = username;
            this.email = email;
            this.role = role;
        }
    }

    public static class UserEnabledRequest {

        public Boolean enabled;

        public UserEnabledRequest(Boolean enabled) {
            this.enabled = enabled;
        }
    }

    public static class AuditLog {

        public Long id;
        public String username;
        public String action;
        public String entityType;
        public Long entityId;
        public String requestMethod;
        public String requestPath;
        public boolean success;
        public String correlationId;
        public String createdAt;
    }
}
