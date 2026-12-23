package com.serveos.profit;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// Like the other controllers, this needs a login check (Step 5) before going online.
@RestController
public class ProfitController {

	private final ProfitService service;

	public ProfitController(ProfitService service) {
		this.service = service;
	}

	// Example: /api/restaurants/1/profit?period=MONTH&date=2026-12-22
	@GetMapping("/api/restaurants/{restaurantId}/profit")
	public ProfitSummary getProfit(@PathVariable Long restaurantId, @RequestParam ProfitPeriod period,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
		return service.calculate(restaurantId, period, date);
	}

	// Example: /api/restaurants/1/profit/months?date=2026-12-22
	@GetMapping("/api/restaurants/{restaurantId}/profit/months")
	public List<MonthProfit> getMonths(@PathVariable Long restaurantId,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
		return service.calculateMonths(restaurantId, date);
	}

}
