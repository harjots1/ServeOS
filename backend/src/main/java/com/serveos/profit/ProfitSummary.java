package com.serveos.profit;

import java.math.BigDecimal;
import java.time.LocalDate;

// Money uses BigDecimal because double can make tiny rounding mistakes.
public record ProfitSummary(LocalDate from, LocalDate to, BigDecimal sales, BigDecimal expenses, BigDecimal profit) {

	static ProfitSummary of(LocalDate from, LocalDate to, BigDecimal sales, BigDecimal expenses) {
		return new ProfitSummary(from, to, sales, expenses, sales.subtract(expenses));
	}

}
