package io.github.paulzzrx.petshop.dto;

import java.math.BigDecimal;
import java.time.YearMonth;

/**
 * One row of the revenue report: a month, how many DONE appointments and how much money.
 */
public record MonthlyRevenue(YearMonth month, long appointments, BigDecimal total) {
}
