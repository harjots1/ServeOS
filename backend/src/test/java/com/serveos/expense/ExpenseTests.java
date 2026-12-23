package com.serveos.expense;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.serveos.restaurant.Restaurant;

import org.junit.jupiter.api.Test;

class ExpenseTests {

	private static final LocalDate DEC_1 = LocalDate.of(2026, 12, 1);

	private static final LocalDate DEC_22 = LocalDate.of(2026, 12, 22);

	private static final LocalDate DEC_31 = LocalDate.of(2026, 12, 31);

	private final Expense rent = expense(true);

	private final Expense oneDay = expense(false);

	@Test
	void spreadExpenseCountsOneShareForOneDay() {
		assertThat(rent.amountFor(DEC_22, DEC_22)).isEqualByComparingTo("96.77");
	}

	@Test
	void everyDayOfTheMonthAddsUpToTheExactAmount() {
		BigDecimal total = BigDecimal.ZERO;
		for (int day = 1; day <= 31; day++) {
			LocalDate date = LocalDate.of(2026, 12, day);
			total = total.add(rent.amountFor(date, date));
		}

		assertThat(total).isEqualByComparingTo("3000.00");
		assertThat(rent.amountFor(DEC_1, DEC_31)).isEqualByComparingTo("3000.00");
	}

	@Test
	void spreadExpenseIgnoresDaysOutsideItsMonth() {
		assertThat(rent.amountFor(LocalDate.of(2026, 11, 30), DEC_1)).isEqualByComparingTo("96.77");
		assertThat(rent.amountFor(LocalDate.of(2027, 1, 1), LocalDate.of(2027, 1, 31))).isEqualByComparingTo("0");
	}

	@Test
	void ordinaryExpenseCountsOnlyOnItsOwnDay() {
		assertThat(oneDay.amountFor(DEC_1, DEC_1)).isEqualByComparingTo("3000.00");
		assertThat(oneDay.amountFor(DEC_22, DEC_22)).isEqualByComparingTo("0");
	}

	private static Expense expense(boolean spread) {
		return new Expense(new Restaurant("Test"), DEC_1, new BigDecimal("3000.00"), ExpenseCategory.RENT, null, null,
				spread);
	}

}
