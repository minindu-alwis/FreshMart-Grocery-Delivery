package com.freshmart.model;

/**
 * Common details of everybody who uses FreshMart (customers and administrators).
 * It is abstract because nobody is "just a person" in the system: every user is
 * either a customer or a member of staff.
 */
public abstract class K2703093_Person {

    private String fullName;
    private String contactNumber;
    private String emailAddress;

    protected K2703093_Person(String fullName, String contactNumber, String emailAddress) {
        this.fullName = fullName;
        this.contactNumber = contactNumber;
        this.emailAddress = emailAddress;
    }

    /** Role name shown in the header of the signed-in screens. */
    public abstract String getRole();

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    public String getEmailAddress() {
        return emailAddress;
    }

    public void setEmailAddress(String emailAddress) {
        this.emailAddress = emailAddress;
    }

    @Override
    public String toString() {
        return fullName + " (" + getRole() + ")";
    }
}
