package com.serveos.profit;

import java.math.BigDecimal;

// One row of the year view. January is month 1.
public record MonthProfit(int month, BigDecimal sales, BigDecimal expenses, BigDecimal profit) {
}
