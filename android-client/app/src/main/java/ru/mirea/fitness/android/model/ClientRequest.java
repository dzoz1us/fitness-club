package ru.mirea.fitness.android.model;

public class ClientRequest {

    private String fullName;
    private String email;
    private String phone;
    private String birthDate;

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

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getBirthDate() {
        return birthDate;
    }
}
