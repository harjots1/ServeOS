package com.serveos.expense;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;

import com.serveos.restaurant.Restaurant;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "expenses")
public class Expense {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// Many expenses belong to one restaurant.
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "restaurant_id")
	private Restaurant restaurant;

	private LocalDate expenseDate;

	private BigDecimal amount;

	// Save the word FOOD, not its position in the list.
	@Enumerated(EnumType.STRING)
	private ExpenseCategory category;

	// A name inside the category, such as "Electricity". Can be empty.
	private String item;

	private String note;

	private boolean spreadOverMonth;

	protected Expense() {
	}

	public Expense(Restaurant restaurant, LocalDate expenseDate, BigDecimal amount, ExpenseCategory category,
			String item, String note, boolean spreadOverMonth) {
		this.restaurant = restaurant;
		this.expenseDate = expenseDate;
		this.amount = amount;
		this.category = category;
		this.item = item;
		this.note = note;
		this.spreadOverMonth = spreadOverMonth;
	}

	public Long getId() {
		return id;
	}

	public LocalDate getExpenseDate() {
		return expenseDate;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public ExpenseCategory getCategory() {
		return category;
	}

	public String getItem() {
		return item;
	}

	public String getNote() {
		return note;
	}

	public boolean isSpreadOverMonth() {
		return spreadOverMonth;
	}

	// How much of this expense belongs to the days between from and to (both included).
	public BigDecimal amountFor(LocalDate from, LocalDate to) {
		if (!spreadOverMonth) {
			boolean outside = expenseDate.isBefore(from) || expenseDate.isAfter(to);
			return outside ? BigDecimal.ZERO : amount;
		}

		// Keep only the days that fall inside this expense's month.
		YearMonth month = YearMonth.from(expenseDate);
		LocalDate first = from.isAfter(month.atDay(1)) ? from : month.atDay(1);
		LocalDate last = to.isBefore(month.atEndOfMonth()) ? to : month.atEndOfMonth();
		if (first.isAfter(last)) {
			return BigDecimal.ZERO;
		}

		return shareUpToDay(last.getDayOfMonth()).subtract(shareUpToDay(first.getDayOfMonth() - 1));
	}

	// Rounding the running total, not each day, means a full month adds up to the exact amount.
	private BigDecimal shareUpToDay(int day) {
		int daysInMonth = expenseDate.lengthOfMonth();
		return amount.multiply(BigDecimal.valueOf(day))
			.divide(BigDecimal.valueOf(daysInMonth), 2, RoundingMode.HALF_UP);
	}

}
