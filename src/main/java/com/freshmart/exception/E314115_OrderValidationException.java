package com.freshmart.exception;

import java.util.List;

/**
 * Thrown by the order builder when one or more order rules are broken.
 * It keeps every broken rule, not only the first one, so the customer can
 * fix all of them in one go instead of trying again and again.
 */
public class E314115_OrderValidationException extends E314115_FreshMartException {

    private final List<String> problems;

    public E314115_OrderValidationException(List<String> problems) {
        super("The order cannot be placed:\n- " + String.join("\n- ", problems));
        this.problems = List.copyOf(problems);
    }

    public List<String> getProblems() {
        return problems;
    }
}
