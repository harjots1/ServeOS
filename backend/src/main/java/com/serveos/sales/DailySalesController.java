package com.serveos.sales;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// Like ExpenseController, this needs a login check (Step 5) before going online.
@RestController
@RequestMapping("/api/restaurants/{restaurantId}/daily-sales")
public class DailySalesController {

	private final DailySalesService service;

	public DailySalesController(DailySalesService service) {
		this.service = service;
	}

	@GetMapping
	public List<DailySalesResponse> list(@PathVariable Long restaurantId) {
		return service.list(restaurantId);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public DailySalesResponse add(@PathVariable Long restaurantId, @Valid @RequestBody DailySalesRequest request) {
		return service.add(restaurantId, request);
	}

	@DeleteMapping("/{salesId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long restaurantId, @PathVariable Long salesId) {
		service.delete(restaurantId, salesId);
	}

}
