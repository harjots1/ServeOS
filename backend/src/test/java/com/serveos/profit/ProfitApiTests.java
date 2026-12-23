package com.serveos.profit;

import static com.serveos.expense.ExpenseCategory.FOOD;
import static com.serveos.expense.ExpenseCategory.RENT;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.serveos.TestDatabase;
import com.serveos.expense.Expense;
import com.serveos.expense.ExpenseRepository;
import com.serveos.restaurant.Restaurant;
import com.serveos.restaurant.RestaurantRepository;
import com.serveos.sales.DailySales;
import com.serveos.sales.DailySalesRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestDatabase.class)
@Transactional
class ProfitApiTests {

	@Autowired
	MockMvc mvc;

	@Autowired
	RestaurantRepository restaurants;

	@Autowired
	DailySalesRepository dailySales;

	@Autowired
	ExpenseRepository expenses;

	private Restaurant restaurant;

	// Rent $3,100 on Dec 1 is exactly $100 a day. December 21, 2026 is a Monday.
	@BeforeEach
	void addSampleData() {
		restaurant = restaurants.save(new Restaurant("Test Restaurant"));
		addSales(restaurant, 1, "500.00");
		addSales(restaurant, 21, "800.00");
		addSales(restaurant, 22, "1000.00");
		addSales(restaurant, 23, "9999.00");
		expenses.save(new Expense(restaurant, december(1), new BigDecimal("3100.00"), RENT, null, null, true));
		expenses.save(new Expense(restaurant, december(21), new BigDecimal("50.00"), FOOD, null, null, false));
		expenses.save(new Expense(restaurant, december(22), new BigDecimal("200.00"), FOOD, null, null, false));
	}

	@Test
	void calculatesOneDay() throws Exception {
		expectProfit("DAY", "2026-12-22", 1000.00, 300.00, 700.00);
	}

	@Test
	void calculatesTheWeekSoFarFromMonday() throws Exception {
		expectProfit("WEEK", "2026-12-21", 1800.00, 450.00, 1350.00);
	}

	@Test
	void calculatesTheMonthSoFar() throws Exception {
		expectProfit("MONTH", "2026-12-01", 2300.00, 2450.00, -150.00);
	}

	@Test
	void listsWhatMakesUpTheExpenses() throws Exception {
		profit(restaurant.getId(), "DAY").andExpect(jsonPath("$.expenseLines.length()").value(2))
			.andExpect(jsonPath("$.expenseLines[0].category").value("FOOD"))
			.andExpect(jsonPath("$.expenseLines[0].countedAmount").value(200.00))
			.andExpect(jsonPath("$.expenseLines[1].category").value("RENT"))
			.andExpect(jsonPath("$.expenseLines[1].amount").value(3100.00))
			.andExpect(jsonPath("$.expenseLines[1].countedAmount").value(100.00));
	}

	@Test
	void addsUpEachCategoryBiggestFirst() throws Exception {
		// Rent: 22 days of $100. Groceries: $50 + $200.
		profit(restaurant.getId(), "MONTH").andExpect(jsonPath("$.categoryTotals.length()").value(2))
			.andExpect(jsonPath("$.categoryTotals[0].category").value("RENT"))
			.andExpect(jsonPath("$.categoryTotals[0].total").value(2200.00))
			.andExpect(jsonPath("$.categoryTotals[0].percent").value(90))
			.andExpect(jsonPath("$.categoryTotals[1].category").value("FOOD"))
			.andExpect(jsonPath("$.categoryTotals[1].total").value(250.00))
			.andExpect(jsonPath("$.categoryTotals[1].percent").value(10));
	}

	@Test
	void countsDaysWithoutSales() throws Exception {
		profit(restaurant.getId(), "DAY").andExpect(jsonPath("$.daysWithoutSales").value(0));
		// Sales exist for December 1, 21 and 22, so 19 of the first 22 days are missing.
		profit(restaurant.getId(), "MONTH").andExpect(jsonPath("$.daysWithoutSales").value(19));
	}

	@Test
	void calculatesTheYearSoFar() throws Exception {
		expenses.save(new Expense(restaurant, LocalDate.of(2026, 1, 31), new BigDecimal("40.00"), FOOD, null, null, false));
		expenses.save(new Expense(restaurant, LocalDate.of(2025, 12, 31), new BigDecimal("70.00"), FOOD, null, null, false));

		expectProfit("YEAR", "2026-01-01", 2300.00, 2490.00, -190.00);
	}

	@Test
	void calculatesEveryMonthOfTheYearSoFar() throws Exception {
		dailySales.save(new DailySales(restaurant, LocalDate.of(2026, 1, 15), new BigDecimal("600.00"),
				BigDecimal.ZERO, BigDecimal.ZERO));

		mvc.perform(get("/api/restaurants/{id}/profit/months", restaurant.getId()).param("date", "2026-12-22"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.length()").value(12))
			.andExpect(jsonPath("$[0].month").value(1))
			.andExpect(jsonPath("$[0].profit").value(600.00))
			.andExpect(jsonPath("$[1].sales").value(0))
			.andExpect(jsonPath("$[11].sales").value(2300.00))
			.andExpect(jsonPath("$[11].expenses").value(2450.00))
			.andExpect(jsonPath("$[11].profit").value(-150.00));
	}

	@Test
	void listsTheSalesNewestFirst() throws Exception {
		profit(restaurant.getId(), "MONTH").andExpect(jsonPath("$.salesLines.length()").value(3))
			.andExpect(jsonPath("$.salesLines[0].date").value("2026-12-22"))
			.andExpect(jsonPath("$.salesLines[0].total").value(1000.00));
	}

	@Test
	void ignoresOtherRestaurants() throws Exception {
		Restaurant other = restaurants.save(new Restaurant("Other"));

		profit(other.getId(), "MONTH").andExpect(status().isOk())
			.andExpect(jsonPath("$.sales").value(0))
			.andExpect(jsonPath("$.expenses").value(0));
	}

	@Test
	void rejectsUnknownRestaurantsAndPeriods() throws Exception {
		profit(999_999L, "DAY").andExpect(status().isNotFound());
		profit(restaurant.getId(), "DECADE").andExpect(status().isBadRequest());
	}

	private void expectProfit(String period, String from, double sales, double expenses, double profit)
			throws Exception {
		profit(restaurant.getId(), period).andExpect(status().isOk())
			.andExpect(jsonPath("$.from").value(from))
			.andExpect(jsonPath("$.to").value("2026-12-22"))
			.andExpect(jsonPath("$.sales").value(sales))
			.andExpect(jsonPath("$.expenses").value(expenses))
			.andExpect(jsonPath("$.profit").value(profit));
	}

	private ResultActions profit(Long restaurantId, String period) throws Exception {
		return mvc.perform(get("/api/restaurants/{id}/profit", restaurantId).param("period", period)
			.param("date", "2026-12-22"));
	}

	private void addSales(Restaurant owner, int day, String card) {
		dailySales.save(new DailySales(owner, december(day), BigDecimal.ZERO, new BigDecimal(card), BigDecimal.ZERO));
	}

	private static LocalDate december(int day) {
		return LocalDate.of(2026, 12, day);
	}

}
