package com.serveos.profit;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import com.serveos.expense.Expense;
import com.serveos.expense.ExpenseRepository;
import com.serveos.restaurant.RestaurantRepository;
import com.serveos.sales.DailySales;
import com.serveos.sales.DailySalesRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProfitService {

	private final RestaurantRepository restaurants;

	private final DailySalesRepository dailySales;

	private final ExpenseRepository expenses;

	public ProfitService(RestaurantRepository restaurants, DailySalesRepository dailySales,
			ExpenseRepository expenses) {
		this.restaurants = restaurants;
		this.dailySales = dailySales;
		this.expenses = expenses;
	}

	@Transactional(readOnly = true)
	public ProfitSummary calculate(Long restaurantId, ProfitPeriod period, LocalDate to) {
		if (!restaurants.existsById(restaurantId)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Restaurant not found");
		}
		LocalDate from = period.startFor(to);

		List<DailySales> salesInPeriod = dailySales.findByRestaurantIdAndSaleDateBetween(restaurantId, from, to);

		// Load whole months, because rent paid on the 1st also counts on the 22nd.
		List<Expense> possibleExpenses = expenses.findByRestaurantIdAndExpenseDateBetween(restaurantId,
				YearMonth.from(from).atDay(1), YearMonth.from(to).atEndOfMonth());

		return ProfitSummary.of(from, to, addSales(salesInPeriod), addExpenses(possibleExpenses, from, to));
	}

	static BigDecimal addSales(List<DailySales> salesList) {
		BigDecimal total = BigDecimal.ZERO;
		for (DailySales day : salesList) {
			total = total.add(day.getTotal());
		}
		return total;
	}

	static BigDecimal addExpenses(List<Expense> expenseList, LocalDate from, LocalDate to) {
		BigDecimal total = BigDecimal.ZERO;
		for (Expense expense : expenseList) {
			total = total.add(expense.amountFor(from, to));
		}
		return total;
	}

}
