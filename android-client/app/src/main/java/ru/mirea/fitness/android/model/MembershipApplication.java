package ru.mirea.fitness.android.model;

public class MembershipApplication {

    private Long id;
    private Long clientId;
    private String clientFullName;
    private String membershipType;
    private String membershipTypeName;
    private String membershipTypeDescription;
    private Integer durationMonths;
    private Boolean membershipTypeActive;
    private String status;
    private String price;
    private String startDate;
    private String createdAt;
    private String comment;

    public Long getId() {
        return id;
    }

    public Long getClientId() {
        return clientId;
    }

    public String getClientFullName() {
        return clientFullName;
    }

    public String getMembershipType() {
        return membershipType;
    }

    public String getMembershipTypeName() {
        return membershipTypeName;
    }

    public Integer getDurationMonths() {
        return durationMonths;
    }

    public String getStatus() {
        return status;
    }

    public String getPrice() {
        return price;
    }

    public String getStartDate() {
        return startDate;
    }

    public String getComment() {
        return comment;
    }
}
