package com.serveos.expense;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

	// Spring reads this method name and writes the SQL: one restaurant's expenses, newest first.
	List<Expense> findByRestaurantIdOrderByExpenseDateDescIdDesc(Long restaurantId);

}
