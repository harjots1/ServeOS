package com.serveos.expense;

import java.math.BigDecimal;
import java.time.LocalDate;

// What we send back. We choose these fields, so private data can't leak by accident.
public record ExpenseResponse(Long id, LocalDate date, BigDecimal amount, ExpenseCategory category, String item,
		String note, boolean spreadOverMonth) {

	static ExpenseResponse from(Expense expense) {
		return new ExpenseResponse(expense.getId(), expense.getExpenseDate(), expense.getAmount(),
				expense.getCategory(), expense.getItem(), expense.getNote(), expense.isSpreadOverMonth());
	}

}
