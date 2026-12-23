package com.serveos;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class ProfitSummaryTests {

	@Test
	void profitIsSalesMinusExpenses() {
		ProfitSummary summary = ProfitSummary.from(new BigDecimal("100.10"), new BigDecimal("40.05"));

		assertThat(summary.profit()).isEqualByComparingTo("60.05");
	}

	@Test
	void profitIsNegativeWhenExpensesAreHigher() {
		ProfitSummary summary = ProfitSummary.from(new BigDecimal("50.00"), new BigDecimal("80.00"));

		assertThat(summary.profit()).isEqualByComparingTo("-30.00");
	}

}
