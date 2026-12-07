package com.freshmart.service;

import com.freshmart.exception.K2703093_ValidationException;
import com.freshmart.model.K2703093_Customer;
import com.freshmart.repository.K2703093_CustomerRepository;
import com.freshmart.util.K2703093_InputValidator;
import com.freshmart.util.K2703093_PasswordHasher;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Customer registration, sign-in and account maintenance.
 * Customers are cached in a HashMap keyed by NIC for constant-time look-up.
 */
public class K2703093_CustomerService {

    public static final String DEMO_NIC = "200012345678";
    public static final String DEMO_PASSWORD = "customer123";

    private final K2703093_CustomerRepository customerRepository;
    private final Clock clock;
    private final Map<String, K2703093_Customer> customersByNic = new HashMap<>();

    public K2703093_CustomerService(K2703093_CustomerRepository customerRepository, Clock clock) {
        this.customerRepository = customerRepository;
        this.clock = clock;
        for (K2703093_Customer customer : customerRepository.findAll()) {
            customersByNic.put(customer.getNic(), customer);
        }
    }

    /** Registers a new customer with the five details the case study requires, plus a password. */
    public K2703093_Customer register(String nic, String fullName, String contactNumber, String deliveryAddress,
                                     String email, String password, String confirmPassword) {
        String key = K2703093_InputValidator.normaliseNic(nic);
        K2703093_InputValidator.require(K2703093_InputValidator.isValidNic(key),
                "NIC must be 9 digits followed by V or X (e.g. 991234567V) or 12 digits (e.g. 199912345678).");
        K2703093_InputValidator.require(!customersByNic.containsKey(key),
                "A customer with this NIC is already registered. Please sign in instead.");
        validateDetails(fullName, contactNumber, deliveryAddress, email, null);
        validateNewPassword(password, confirmPassword);

        K2703093_Customer customer = new K2703093_Customer(key, fullName.trim(),
                K2703093_InputValidator.normalisePhone(contactNumber), deliveryAddress.trim(),
                email.trim().toLowerCase(), K2703093_PasswordHasher.hash(key, password), LocalDate.now(clock));
        customerRepository.save(customer);
        customersByNic.put(key, customer);
        return customer;
    }

    /** Signs a customer in with NIC and password. */
    public K2703093_Customer login(String nic, String password) {
        K2703093_InputValidator.require(!K2703093_InputValidator.isBlank(nic), "Please enter your NIC.");
        K2703093_InputValidator.require(password != null && !password.isEmpty(), "Please enter your password.");
        String key = K2703093_InputValidator.normaliseNic(nic);
        K2703093_Customer customer = customersByNic.get(key);
        if (customer == null || !K2703093_PasswordHasher.matches(key, password, customer.getPasswordHash())) {
            throw new K2703093_ValidationException("Incorrect NIC or password. New customers can register below.");
        }
        return customer;
    }

    /** Maintains the account: everything except the NIC can be changed. */
    public void updateDetails(K2703093_Customer customer, String fullName, String contactNumber,
                              String deliveryAddress, String email) {
        validateDetails(fullName, contactNumber, deliveryAddress, email, customer);
        customer.setFullName(fullName.trim());
        customer.setContactNumber(K2703093_InputValidator.normalisePhone(contactNumber));
        customer.setDeliveryAddress(deliveryAddress.trim());
        customer.setEmailAddress(email.trim().toLowerCase());
        customerRepository.save(customer);
    }

    public void changePassword(K2703093_Customer customer, String currentPassword,
                               String newPassword, String confirmPassword) {
        K2703093_InputValidator.require(K2703093_PasswordHasher.matches(customer.getNic(), currentPassword,
                customer.getPasswordHash()), "Your current password is not correct.");
        validateNewPassword(newPassword, confirmPassword);
        customer.setPasswordHash(K2703093_PasswordHasher.hash(customer.getNic(), newPassword));
        customerRepository.save(customer);
    }

    public Optional<K2703093_Customer> findCustomer(String nic) {
        return Optional.ofNullable(customersByNic.get(K2703093_InputValidator.normaliseNic(nic)));
    }

    public List<K2703093_Customer> getAllCustomers() {
        List<K2703093_Customer> customers = new ArrayList<>(customersByNic.values());
        customers.sort((a, b) -> a.getFullName().compareToIgnoreCase(b.getFullName()));
        return customers;
    }

    /** A ready-made account so the customer side can be tried at once (assumption A10). */
    public void seedDemoCustomerIfEmpty() {
        if (customersByNic.isEmpty()) {
            register(DEMO_NIC, "Nimal Perera", "0771234567", "No. 25, Flower Road, Colombo 07",
                    "nimal.perera@gmail.com", DEMO_PASSWORD, DEMO_PASSWORD);
        }
    }

    private void validateDetails(String fullName, String contactNumber, String deliveryAddress, String email,
                                 K2703093_Customer current) {
        K2703093_InputValidator.require(K2703093_InputValidator.isValidName(fullName),
                "Full name must contain letters only (spaces, dots and hyphens are allowed).");
        K2703093_InputValidator.require(K2703093_InputValidator.isValidPhone(contactNumber),
                "Contact number must be 10 digits starting with 0 (e.g. 0771234567) or +94 followed by 9 digits.");
        K2703093_InputValidator.require(K2703093_InputValidator.isValidAddress(deliveryAddress),
                "Delivery address must be " + K2703093_InputValidator.MIN_ADDRESS_LENGTH + " to "
                        + K2703093_InputValidator.MAX_ADDRESS_LENGTH + " characters so the rider can find you.");
        K2703093_InputValidator.require(K2703093_InputValidator.isValidEmail(email),
                "Please enter a valid email address, e.g. name@example.com.");
        String normalisedEmail = email.trim().toLowerCase();
        for (K2703093_Customer other : customersByNic.values()) {
            if (other != current && other.getEmailAddress().equalsIgnoreCase(normalisedEmail)) {
                throw new K2703093_ValidationException("This email address is already used by another account.");
            }
        }
    }

    private static void validateNewPassword(String password, String confirmPassword) {
        K2703093_InputValidator.require(K2703093_InputValidator.isValidPassword(password),
                "Password must be at least " + K2703093_InputValidator.MIN_PASSWORD_LENGTH + " characters.");
        K2703093_InputValidator.require(password.equals(confirmPassword), "The two passwords do not match.");
    }
}
