package com.freshmart.model;

/** A FreshMart staff member who manages products, stock and orders. */
public class E314115_Administrator extends E314115_Person {

    private final String username;
    private final String passwordHash;

    public E314115_Administrator(String username, String passwordHash, String fullName,
                                 String contactNumber, String emailAddress) {
        super(fullName, contactNumber, emailAddress);
        this.username = username;
        this.passwordHash = passwordHash;
    }

    @Override
    public String getRole() {
        return "Administrator";
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }
}
