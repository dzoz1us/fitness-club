package ru.mirea.fitness.android.model;

public class MembershipApplicationRequest {

    private Long clientId;
    private String membershipType;
    private String status;
    private String price;
    private String startDate;
    private String comment;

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
