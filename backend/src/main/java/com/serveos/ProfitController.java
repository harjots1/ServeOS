package com.serveos;

import java.math.BigDecimal;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

// A controller receives web requests and sends back answers.
@RestController
public class ProfitController {

	// Runs when someone visits /api/profit
	@GetMapping("/api/profit")
	public ProfitSummary getProfit() {
		// Made-up numbers for now. In Step 2 these will come from a database.
		BigDecimal sales = new BigDecimal("9400.00");
		BigDecimal expenses = new BigDecimal("10000.00");

		return ProfitSummary.from(sales, expenses);
	}

}
