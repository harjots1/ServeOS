package com.serveos.expense;

import java.util.List;

import com.serveos.restaurant.Restaurant;
import com.serveos.restaurant.RestaurantRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

// The rules for working with expenses live here.
@Service
public class ExpenseService {

	private final ExpenseRepository expenses;

	private final RestaurantRepository restaurants;

	// Spring creates both repositories and passes them in (dependency injection).
	public ExpenseService(ExpenseRepository expenses, RestaurantRepository restaurants) {
		this.expenses = expenses;
		this.restaurants = restaurants;
	}

	@Transactional
	public ExpenseResponse add(Long restaurantId, ExpenseRequest request) {
		Restaurant restaurant = findRestaurant(restaurantId);
		Expense expense = new Expense(restaurant, request.date(), request.amount(), request.category(),
				request.cleanItem(), request.note(), request.shouldSpread());

		return ExpenseResponse.from(expenses.save(expense));
	}

	@Transactional(readOnly = true)
	public List<ExpenseResponse> list(Long restaurantId) {
		findRestaurant(restaurantId);

		return expenses.findByRestaurantIdOrderByExpenseDateDescIdDesc(restaurantId)
			.stream()
			.map(ExpenseResponse::from)
			.toList();
	}

	@Transactional
	public void delete(Long restaurantId, Long expenseId) {
		// Look for both IDs, so one restaurant can't delete another's expense by guessing its number.
		Expense expense = expenses.findByIdAndRestaurantId(expenseId, restaurantId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Expense not found"));

		expenses.delete(expense);
	}

	private Restaurant findRestaurant(Long restaurantId) {
		return restaurants.findById(restaurantId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Restaurant not found"));
	}

}
