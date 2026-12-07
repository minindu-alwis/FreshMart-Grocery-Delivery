package com.freshmart.service;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * A clock the tests can set, so the date rules (no same-day delivery, at most
 * 14 days ahead) can be tested at exact boundary dates.
 */
public class K2703093_TestClock extends Clock {

    public static final ZoneId COLOMBO = ZoneId.of("Asia/Colombo");

    private Instant instant;

    public K2703093_TestClock(LocalDateTime start) {
        this.instant = start.atZone(COLOMBO).toInstant();
    }

    public void setTo(LocalDateTime dateTime) {
        this.instant = dateTime.atZone(COLOMBO).toInstant();
    }

    @Override
    public ZoneId getZone() {
        return COLOMBO;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return this;
    }

    @Override
    public Instant instant() {
        return instant;
    }
}
