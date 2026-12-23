package com.serveos.expense;

import java.math.BigDecimal;
import java.time.LocalDate;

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

	private String note;

	protected Expense() {
	}

	public Expense(Restaurant restaurant, LocalDate expenseDate, BigDecimal amount, ExpenseCategory category,
			String note) {
		this.restaurant = restaurant;
		this.expenseDate = expenseDate;
		this.amount = amount;
		this.category = category;
		this.note = note;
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

	public String getNote() {
		return note;
	}

}
