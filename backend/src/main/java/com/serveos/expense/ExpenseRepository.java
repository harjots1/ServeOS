package com.serveos.expense;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

	// Spring reads this method name and writes the SQL: one restaurant's expenses, newest first.
	List<Expense> findByRestaurantIdOrderByExpenseDateDescIdDesc(Long restaurantId);

	List<Expense> findByRestaurantIdAndExpenseDateBetween(Long restaurantId, LocalDate from, LocalDate to);

	Optional<Expense> findByIdAndRestaurantId(Long id, Long restaurantId);

}
