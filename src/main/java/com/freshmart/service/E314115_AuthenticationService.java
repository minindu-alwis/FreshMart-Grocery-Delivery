package com.freshmart.service;

import com.freshmart.exception.E314115_ValidationException;
import com.freshmart.model.E314115_Administrator;
import com.freshmart.repository.E314115_AdministratorRepository;
import com.freshmart.util.E314115_InputValidator;
import com.freshmart.util.E314115_PasswordHasher;

/** Signs FreshMart staff in. Customer sign-in is handled by the customer service. */
public class E314115_AuthenticationService {

    public static final String DEFAULT_ADMIN_USERNAME = "admin";
    public static final String DEFAULT_ADMIN_PASSWORD = "admin123";

    private final E314115_AdministratorRepository administratorRepository;

    public E314115_AuthenticationService(E314115_AdministratorRepository administratorRepository) {
        this.administratorRepository = administratorRepository;
    }

    /** Creates the demonstration administrator the first time the program runs (assumption A10). */
    public void createDefaultAdministratorIfMissing() {
        if (administratorRepository.findById(DEFAULT_ADMIN_USERNAME).isEmpty()) {
            administratorRepository.save(new E314115_Administrator(DEFAULT_ADMIN_USERNAME,
                    E314115_PasswordHasher.hash(DEFAULT_ADMIN_USERNAME, DEFAULT_ADMIN_PASSWORD),
                    "FreshMart Store Manager", "0112345678", "manager@freshmart.lk"));
        }
    }

    /**
     * Checks the username and password. The same message is used for an unknown
     * user and a wrong password so the screen does not reveal which usernames exist.
     */
    public E314115_Administrator login(String username, String password) {
        E314115_InputValidator.require(!E314115_InputValidator.isBlank(username), "Please enter your username.");
        E314115_InputValidator.require(password != null && !password.isEmpty(), "Please enter your password.");
        String key = username.trim().toLowerCase();
        return administratorRepository.findById(key)
                .filter(admin -> E314115_PasswordHasher.matches(key, password, admin.getPasswordHash()))
                .orElseThrow(() -> new E314115_ValidationException("Incorrect username or password."));
    }
}
