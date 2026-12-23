package com.serveos;

import java.math.BigDecimal;

// The data we send back. Spring turns this into JSON for the browser.
// Money uses BigDecimal because double can make tiny rounding mistakes.
public record ProfitSummary(BigDecimal sales, BigDecimal expenses, BigDecimal profit) {

	public static ProfitSummary from(BigDecimal sales, BigDecimal expenses) {
		return new ProfitSummary(sales, expenses, sales.subtract(expenses));
	}

}
