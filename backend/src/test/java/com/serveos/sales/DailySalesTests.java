package com.serveos.sales;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.serveos.restaurant.Restaurant;

import org.junit.jupiter.api.Test;

class DailySalesTests {

	@Test
	void totalAddsCashCardAndDelivery() {
		DailySales sales = new DailySales(new Restaurant("Test"), LocalDate.of(2026, 12, 22),
				new BigDecimal("400.00"), new BigDecimal("850.00"), new BigDecimal("210.50"));

		assertThat(sales.getTotal()).isEqualByComparingTo("1460.50");
	}

}
