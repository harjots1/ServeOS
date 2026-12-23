package com.serveos.expense;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// What someone sends us when adding an expense, with the rules it must follow.
public record ExpenseRequest(
		@NotNull LocalDate date,
		@NotNull @DecimalMin("0.01") @Digits(integer = 10, fraction = 2) BigDecimal amount,
		@NotNull ExpenseCategory category,
		@Size(max = 60) String item,
		@Size(max = 255) String note,
		Boolean spreadOverMonth) {

	// If nobody chose, spread monthly bills and count everything else on its own day.
	boolean shouldSpread() {
		if (spreadOverMonth != null) {
			return spreadOverMonth;
		}
		return category == ExpenseCategory.RENT || category == ExpenseCategory.UTILITIES;
	}

	// Treat an empty box the same as no name at all.
	String cleanItem() {
		return item == null || item.isBlank() ? null : item.strip();
	}

}
