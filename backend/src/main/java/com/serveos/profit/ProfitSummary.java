package com.serveos.profit;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

// Money uses BigDecimal because double can make tiny rounding mistakes.
public record ProfitSummary(LocalDate from, LocalDate to, BigDecimal sales, BigDecimal expenses, BigDecimal profit,
		long daysWithoutSales, List<SalesLine> salesLines, List<ExpenseLine> expenseLines,
			List<CategoryTotal> categoryTotals) {

	static ProfitSummary of(LocalDate from, LocalDate to, BigDecimal sales, BigDecimal expenses,
			long daysWithoutSales, List<SalesLine> salesLines, List<ExpenseLine> expenseLines,
			List<CategoryTotal> categoryTotals) {
		return new ProfitSummary(from, to, sales, expenses, sales.subtract(expenses), daysWithoutSales, salesLines,
				expenseLines, categoryTotals);
	}

}
