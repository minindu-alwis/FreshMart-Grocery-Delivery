package com.freshmart.service;

import com.freshmart.exception.K2703093_ValidationException;
import com.freshmart.model.K2703093_Administrator;
import com.freshmart.repository.K2703093_AdministratorRepository;
import com.freshmart.util.K2703093_InputValidator;
import com.freshmart.util.K2703093_PasswordHasher;

/** Signs FreshMart staff in. Customer sign-in is handled by the customer service. */
public class K2703093_AuthenticationService {

    public static final String DEFAULT_ADMIN_USERNAME = "admin";
    public static final String DEFAULT_ADMIN_PASSWORD = "admin123";

    private final K2703093_AdministratorRepository administratorRepository;

    public K2703093_AuthenticationService(K2703093_AdministratorRepository administratorRepository) {
        this.administratorRepository = administratorRepository;
    }

    /** Creates the demonstration administrator the first time the program runs (assumption A10). */
    public void createDefaultAdministratorIfMissing() {
        if (administratorRepository.findById(DEFAULT_ADMIN_USERNAME).isEmpty()) {
            administratorRepository.save(new K2703093_Administrator(DEFAULT_ADMIN_USERNAME,
                    K2703093_PasswordHasher.hash(DEFAULT_ADMIN_USERNAME, DEFAULT_ADMIN_PASSWORD),
                    "FreshMart Store Manager", "0112345678", "manager@freshmart.lk"));
        }
    }

    /**
     * Checks the username and password. The same message is used for an unknown
     * user and a wrong password so the screen does not reveal which usernames exist.
     */
    public K2703093_Administrator login(String username, String password) {
        K2703093_InputValidator.require(!K2703093_InputValidator.isBlank(username), "Please enter your username.");
        K2703093_InputValidator.require(password != null && !password.isEmpty(), "Please enter your password.");
        String key = username.trim().toLowerCase();
        return administratorRepository.findById(key)
                .filter(admin -> K2703093_PasswordHasher.matches(key, password, admin.getPasswordHash()))
                .orElseThrow(() -> new K2703093_ValidationException("Incorrect username or password."));
    }
}
