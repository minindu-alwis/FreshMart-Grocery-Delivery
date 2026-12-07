package com.freshmart.model;

import java.time.LocalDateTime;

/**
 * An e-mail produced by the e-mail notification observer. Real sending needs a
 * mail server, which is outside the scope of the coursework, so messages are
 * kept in an outbox the administrator can read (assumption A9).
 */
public record K2703093_EmailMessage(String recipient, String subject, String body, LocalDateTime sentAt) {
}
