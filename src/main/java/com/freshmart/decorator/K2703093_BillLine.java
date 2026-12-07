package com.freshmart.decorator;

import java.math.BigDecimal;
import java.util.List;

/**
 * One step of the bill as it appears on the invoice.
 *
 * @param step         which calculation step this is
 * @param description  short label, e.g. "Discount (order value above LKR 10,000)"
 * @param amount       what this step adds (a discount is negative)
 * @param runningTotal the bill total after this step
 * @param details      per-category workings, e.g. "Dairy: 8% of LKR 5,000.00 = LKR 400.00"
 */
public record K2703093_BillLine(K2703093_BillStep step, String description, BigDecimal amount,
                               BigDecimal runningTotal, List<String> details) {

    public K2703093_BillLine {
        details = List.copyOf(details);
    }
}
