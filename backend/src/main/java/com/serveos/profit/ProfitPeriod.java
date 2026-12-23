package com.serveos.profit;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

// Each period ends on the chosen date, so "this month" means "this month so far".
// Counting future days would add their rent before they had any sales.
public enum ProfitPeriod {

	DAY, WEEK, MONTH, YEAR;

	LocalDate startFor(LocalDate date) {
		return switch (this) {
			case DAY -> date;
			case WEEK -> date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
			case MONTH -> date.withDayOfMonth(1);
			case YEAR -> date.withDayOfYear(1);
		};
	}

}
