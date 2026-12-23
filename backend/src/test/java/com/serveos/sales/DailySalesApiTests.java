package com.serveos.sales;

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
@Transactional
class DailySalesApiTests {

	@Autowired
	MockMvc mvc;

	@Autowired
	RestaurantRepository restaurants;

	@Autowired
	DailySalesRepository dailySales;

	@Test
	void savesAndListsADay() throws Exception {
		Long id = newRestaurant("Test Restaurant");

		addSales(id, "850.00").andExpect(status().isCreated());

		mvc.perform(get("/api/restaurants/{id}/daily-sales", id))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$", hasSize(1)))
			.andExpect(jsonPath("$[0].cashSales").value(0.00))
			.andExpect(jsonPath("$[0].cardSales").value(850.00))
			.andExpect(jsonPath("$[0].deliverySales").value(210.50));
	}

	@Test
	void rejectsTheSameDayTwice() throws Exception {
		Long id = newRestaurant("Test Restaurant");

		addSales(id, "850.00").andExpect(status().isCreated());
		addSales(id, "850.00").andExpect(status().isConflict());
	}

	@Test
	void letsTwoRestaurantsUseTheSameDayWithoutMixingData() throws Exception {
		Long first = newRestaurant("First");
		Long second = newRestaurant("Second");
		addSales(first, "100.00").andExpect(status().isCreated());
		addSales(second, "200.00").andExpect(status().isCreated());

		mvc.perform(get("/api/restaurants/{id}/daily-sales", second))
			.andExpect(jsonPath("$", hasSize(1)))
			.andExpect(jsonPath("$[0].cardSales").value(200.00));
	}

	@Test
	void rejectsNegativeSales() throws Exception {
		addSales(newRestaurant("Test Restaurant"), "-1.00").andExpect(status().isBadRequest());
	}

	@Test
	void returnsNotFoundForAnUnknownRestaurant() throws Exception {
		addSales(999_999L, "10.00").andExpect(status().isNotFound());
	}

	@Test
	void deletesSalesOnlyForTheirOwnRestaurant() throws Exception {
		Long owner = newRestaurant("Owner");
		Long other = newRestaurant("Other");
		addSales(owner, "850.00").andExpect(status().isCreated());
		Long salesId = dailySales.findByRestaurantIdOrderBySaleDateDesc(owner).getFirst().getId();

		mvc.perform(delete("/api/restaurants/{id}/daily-sales/{salesId}", other, salesId))
			.andExpect(status().isNotFound());
		mvc.perform(delete("/api/restaurants/{id}/daily-sales/{salesId}", owner, salesId))
			.andExpect(status().isNoContent());
		// The day is free again, so the corrected numbers can be added.
		addSales(owner, "900.00").andExpect(status().isCreated());
	}

	private Long newRestaurant(String name) {
		return restaurants.save(new Restaurant(name)).getId();
	}

	private ResultActions addSales(Long restaurantId, String cardSales) throws Exception {
		String json = """
				{"date": "2026-12-22", "cashSales": 0, "cardSales": %s, "deliverySales": 210.50}
				""".formatted(cardSales);

		return mvc.perform(post("/api/restaurants/{id}/daily-sales", restaurantId)
			.contentType(MediaType.APPLICATION_JSON)
			.content(json));
	}

}
