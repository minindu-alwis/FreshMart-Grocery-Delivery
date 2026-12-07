package com.freshmart.service;

import com.freshmart.model.K2703093_EmailMessage;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Simulated mail server (assumption A9). It keeps every e-mail the e-mail
 * observer "sends" so the administrator can see them, and prints a short line
 * to the console as a log. An ArrayDeque is used so the newest message can be
 * put at the front in constant time.
 */
public class K2703093_EmailOutbox {

    private final Deque<K2703093_EmailMessage> messages = new ArrayDeque<>();

    public void send(K2703093_EmailMessage message) {
        messages.addFirst(message);
        System.out.println("[E-MAIL] to " + message.recipient() + " | " + message.subject());
    }

    /** All e-mails, newest first. */
    public List<K2703093_EmailMessage> getMessages() {
        return new ArrayList<>(messages);
    }

    public List<K2703093_EmailMessage> getMessagesFor(String recipient) {
        List<K2703093_EmailMessage> result = new ArrayList<>();
        for (K2703093_EmailMessage message : messages) {
            if (message.recipient().equalsIgnoreCase(recipient)) {
                result.add(message);
            }
        }
        return result;
    }

    public int size() {
        return messages.size();
    }
}
