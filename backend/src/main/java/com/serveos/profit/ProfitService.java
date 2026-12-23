package com.serveos.profit;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.serveos.expense.Expense;
import com.serveos.expense.ExpenseCategory;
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
		requireRestaurant(restaurantId);
		LocalDate from = period.startFor(to);

		List<DailySales> salesInPeriod = dailySales.findByRestaurantIdAndSaleDateBetween(restaurantId, from, to);

		// Load whole months, because rent paid on the 1st also counts on the 22nd.
		List<Expense> possibleExpenses = expenses.findByRestaurantIdAndExpenseDateBetween(restaurantId,
				YearMonth.from(from).atDay(1), YearMonth.from(to).atEndOfMonth());

		// Each day can only have one sales entry, so the missing days are simply days minus entries.
		long daysWithoutSales = ChronoUnit.DAYS.between(from, to) + 1 - salesInPeriod.size();

		BigDecimal expenseTotal = addExpenses(possibleExpenses, from, to);
		List<ExpenseLine> expenseLines = listExpenses(possibleExpenses, from, to);

		return ProfitSummary.of(from, to, addSales(salesInPeriod), expenseTotal, daysWithoutSales,
				listSales(salesInPeriod), expenseLines, rankCategories(addByCategory(expenseLines), expenseTotal));
	}

	// One total for each month of the year, from January up to the given date.
	@Transactional(readOnly = true)
	public List<MonthProfit> calculateMonths(Long restaurantId, LocalDate to) {
		requireRestaurant(restaurantId);
		LocalDate yearStart = ProfitPeriod.YEAR.startFor(to);
		List<DailySales> yearSales = dailySales.findByRestaurantIdAndSaleDateBetween(restaurantId, yearStart, to);
		List<Expense> yearExpenses = expenses.findByRestaurantIdAndExpenseDateBetween(restaurantId, yearStart,
				YearMonth.from(to).atEndOfMonth());

		List<MonthProfit> months = new ArrayList<>();
		for (int number = 1; number <= to.getMonthValue(); number++) {
			YearMonth month = YearMonth.of(to.getYear(), number);
			LocalDate first = month.atDay(1);
			LocalDate last = month.equals(YearMonth.from(to)) ? to : month.atEndOfMonth();

			BigDecimal sales = addSales(
					yearSales.stream().filter((day) -> YearMonth.from(day.getSaleDate()).equals(month)).toList());
			BigDecimal costs = addExpenses(yearExpenses, first, last);
			months.add(new MonthProfit(number, sales, costs, sales.subtract(costs)));
		}
		return months;
	}

	private void requireRestaurant(Long restaurantId) {
		if (!restaurants.existsById(restaurantId)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Restaurant not found");
		}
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

	static List<SalesLine> listSales(List<DailySales> salesList) {
		return salesList.stream()
			.map(SalesLine::from)
			.sorted(Comparator.comparing(SalesLine::date).reversed())
			.toList();
	}

	// Only the expenses that count in this period, newest first.
	static List<ExpenseLine> listExpenses(List<Expense> expenseList, LocalDate from, LocalDate to) {
		List<ExpenseLine> lines = new ArrayList<>();
		for (Expense expense : expenseList) {
			BigDecimal counted = expense.amountFor(from, to);
			if (counted.signum() > 0) {
				lines.add(ExpenseLine.from(expense, counted));
			}
		}
		lines.sort(Comparator.comparing(ExpenseLine::date).thenComparing(ExpenseLine::id).reversed());
		return lines;
	}

	// A Map stores pairs. Here each category is paired with its running total.
	static Map<ExpenseCategory, BigDecimal> addByCategory(List<ExpenseLine> lines) {
		Map<ExpenseCategory, BigDecimal> totals = new EnumMap<>(ExpenseCategory.class);
		for (ExpenseLine line : lines) {
			BigDecimal soFar = totals.getOrDefault(line.category(), BigDecimal.ZERO);
			totals.put(line.category(), soFar.add(line.countedAmount()));
		}
		return totals;
	}

	// Biggest category first, with its share of all expenses.
	static List<CategoryTotal> rankCategories(Map<ExpenseCategory, BigDecimal> totals, BigDecimal expenseTotal) {
		List<CategoryTotal> ranked = new ArrayList<>();
		totals.forEach((category, total) -> {
			int percent = total.multiply(BigDecimal.valueOf(100))
				.divide(expenseTotal, 0, RoundingMode.HALF_UP)
				.intValueExact();
			ranked.add(new CategoryTotal(category, total, percent));
		});
		ranked.sort(Comparator.comparing(CategoryTotal::total).reversed());
		return ranked;
	}

}
