package com.freshmart.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * A registered FreshMart customer. The NIC is the natural key: it is unique to
 * a person, so it cannot be changed after registration, while every other
 * detail can be maintained from the "My account" screen.
 */
public class K2703093_Customer extends K2703093_Person {

    private final String nic;
    private String deliveryAddress;
    private String passwordHash;
    private final LocalDate registeredOn;

    public K2703093_Customer(String nic, String fullName, String contactNumber, String deliveryAddress,
                            String emailAddress, String passwordHash, LocalDate registeredOn) {
        super(fullName, contactNumber, emailAddress);
        this.nic = nic;
        this.deliveryAddress = deliveryAddress;
        this.passwordHash = passwordHash;
        this.registeredOn = registeredOn;
    }

    @Override
    public String getRole() {
        return "Customer";
    }

    public String getNic() {
        return nic;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public LocalDate getRegisteredOn() {
        return registeredOn;
    }

    /** Two customer objects are the same customer if they have the same NIC. */
    @Override
    public boolean equals(Object other) {
        return other instanceof K2703093_Customer customer && nic.equals(customer.nic);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nic);
    }
}
