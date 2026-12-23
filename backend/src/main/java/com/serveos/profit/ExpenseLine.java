package com.serveos.profit;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.serveos.expense.Expense;
import com.serveos.expense.ExpenseCategory;

// One expense behind the total. countedAmount is the part that belongs to the chosen period.
public record ExpenseLine(Long id, LocalDate date, ExpenseCategory category, String item, String note,
		BigDecimal amount, boolean spreadOverMonth, BigDecimal countedAmount) {

	static ExpenseLine from(Expense expense, BigDecimal countedAmount) {
		return new ExpenseLine(expense.getId(), expense.getExpenseDate(), expense.getCategory(), expense.getItem(),
				expense.getNote(), expense.getAmount(), expense.isSpreadOverMonth(), countedAmount);
	}

}
