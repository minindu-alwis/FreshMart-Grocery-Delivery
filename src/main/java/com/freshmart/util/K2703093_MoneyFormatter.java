package com.freshmart.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Money helpers. All amounts are BigDecimal (never double) so that values such
 * as 5% of LKR 2,450.50 are exact, and they are rounded to cents in one place.
 */
public final class K2703093_MoneyFormatter {

    private K2703093_MoneyFormatter() {
    }

    /** Rounds to 2 decimal places using the normal "half up" rule. */
    public static BigDecimal round(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP);
    }

    /** Formats as "LKR 12,345.00". A new DecimalFormat is made each time because the class is not thread safe. */
    public static String format(BigDecimal amount) {
        DecimalFormat format = new DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(Locale.US));
        return "LKR " + format.format(round(amount));
    }

    /** Formats a rate such as 0.08 as "8%". */
    public static String percent(BigDecimal rate) {
        return rate.multiply(BigDecimal.valueOf(100)).stripTrailingZeros().toPlainString() + "%";
    }
}
