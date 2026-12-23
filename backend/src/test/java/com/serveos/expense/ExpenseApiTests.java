package com.serveos.expense;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.serveos.TestDatabase;
import com.serveos.restaurant.Restaurant;
import com.serveos.restaurant.RestaurantRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestDatabase.class)
@Transactional // Undo each test's changes afterwards
class ExpenseApiTests {

	@Autowired
	MockMvc mvc;

	@Autowired
	RestaurantRepository restaurants;

	@Autowired
	ExpenseRepository expenses;

	@Test
	void savesAndListsAnExpense() throws Exception {
		Long id = newRestaurant("Test Restaurant");

		addExpense(id, "180.55", "FOOD").andExpect(status().isCreated());

		mvc.perform(get("/api/restaurants/{id}/expenses", id))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$", hasSize(1)))
			.andExpect(jsonPath("$[0].amount").value(180.55))
			.andExpect(jsonPath("$[0].category").value("FOOD"))
			.andExpect(jsonPath("$[0].date").value("2026-12-22"));
	}

	@Test
	void listsOnlyTheRequestedRestaurantsExpenses() throws Exception {
		Long first = newRestaurant("First");
		Long second = newRestaurant("Second");
		addExpense(first, "50.00", "FOOD").andExpect(status().isCreated());

		mvc.perform(get("/api/restaurants/{id}/expenses", second))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$", hasSize(0)));
	}

	@Test
	void rejectsBadAmounts() throws Exception {
		Long id = newRestaurant("Test Restaurant");

		addExpense(id, "-5.00", "FOOD").andExpect(status().isBadRequest());
		addExpense(id, "0", "FOOD").andExpect(status().isBadRequest());
		addExpense(id, "1.999", "FOOD").andExpect(status().isBadRequest());
	}

	@Test
	void rejectsAnUnknownCategory() throws Exception {
		addExpense(newRestaurant("Test Restaurant"), "5.00", "PIZZA").andExpect(status().isBadRequest());
	}

	@Test
	void returnsNotFoundForAnUnknownRestaurant() throws Exception {
		addExpense(999_999L, "5.00", "FOOD").andExpect(status().isNotFound());
	}

	@Test
	void spreadsOnlyMonthlyBillsUnlessTold() throws Exception {
		Long id = newRestaurant("Test Restaurant");

		addExpense(id, "3000.00", "RENT").andExpect(jsonPath("$.spreadOverMonth").value(true));
		addExpense(id, "95.50", "UTILITIES").andExpect(jsonPath("$.spreadOverMonth").value(true));
		addExpense(id, "20.00", "FOOD").andExpect(jsonPath("$.spreadOverMonth").value(false));
	}

	@Test
	void deletesAnExpenseOnlyForItsOwnRestaurant() throws Exception {
		Long owner = newRestaurant("Owner");
		Long other = newRestaurant("Other");
		addExpense(owner, "95.50", "UTILITIES").andExpect(status().isCreated());
		Long expenseId = expenses.findByRestaurantIdOrderByExpenseDateDescIdDesc(owner).getFirst().getId();

		mvc.perform(delete("/api/restaurants/{id}/expenses/{expenseId}", other, expenseId))
			.andExpect(status().isNotFound());
		mvc.perform(delete("/api/restaurants/{id}/expenses/{expenseId}", owner, expenseId))
			.andExpect(status().isNoContent());
		mvc.perform(get("/api/restaurants/{id}/expenses", owner)).andExpect(jsonPath("$", hasSize(0)));
	}

	@Test
	void savesTheNameOfTheItem() throws Exception {
		addItem(newRestaurant("Test Restaurant"), "  Electricity ").andExpect(status().isCreated())
			.andExpect(jsonPath("$.item").value("Electricity"));
	}

	@Test
	void rejectsAnItemNameThatIsTooLong() throws Exception {
		addItem(newRestaurant("Test Restaurant"), "x".repeat(61)).andExpect(status().isBadRequest());
	}

	private ResultActions addItem(Long restaurantId, String item) throws Exception {
		String json = """
				{"date": "2026-12-22", "amount": 95.50, "category": "UTILITIES", "item": "%s"}
				""".formatted(item);

		return mvc.perform(post("/api/restaurants/{id}/expenses", restaurantId)
			.contentType(MediaType.APPLICATION_JSON)
			.content(json));
	}

	private Long newRestaurant(String name) {
		return restaurants.save(new Restaurant(name)).getId();
	}

	private ResultActions addExpense(Long restaurantId, String amount, String category) throws Exception {
		String json = """
				{"date": "2026-12-22", "amount": %s, "category": "%s", "note": "Test"}
				""".formatted(amount, category);

		return mvc.perform(post("/api/restaurants/{id}/expenses", restaurantId)
			.contentType(MediaType.APPLICATION_JSON)
			.content(json));
	}

}
