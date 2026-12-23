package com.serveos.profit;

import java.math.BigDecimal;

import com.serveos.expense.ExpenseCategory;

// How much went to one category, and its share of all expenses as a whole percent.
public record CategoryTotal(ExpenseCategory category, BigDecimal total, int percent) {
}
