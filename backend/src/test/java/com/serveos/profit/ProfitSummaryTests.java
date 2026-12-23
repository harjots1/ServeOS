package com.serveos.profit;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

class ProfitSummaryTests {

	private static final LocalDate DAY = LocalDate.of(2026, 12, 22);

	@Test
	void profitIsSalesMinusExpenses() {
		ProfitSummary summary = ProfitSummary.of(DAY, DAY, new BigDecimal("100.10"), new BigDecimal("40.05"), 0, List.of(), List.of(), List.of());

		assertThat(summary.profit()).isEqualByComparingTo("60.05");
	}

	@Test
	void profitIsNegativeWhenExpensesAreHigher() {
		ProfitSummary summary = ProfitSummary.of(DAY, DAY, new BigDecimal("50.00"), new BigDecimal("80.00"), 0, List.of(), List.of(), List.of());

		assertThat(summary.profit()).isEqualByComparingTo("-30.00");
	}

}
