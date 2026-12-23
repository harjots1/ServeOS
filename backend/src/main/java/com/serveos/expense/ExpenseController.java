package com.serveos.expense;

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

// There is no login yet, so anyone who can reach this server can use any restaurant's ID.
// Step 5 must check who is asking before this goes online.
@RestController
@RequestMapping("/api/restaurants/{restaurantId}/expenses")
public class ExpenseController {

	private final ExpenseService service;

	public ExpenseController(ExpenseService service) {
		this.service = service;
	}

	@GetMapping
	public List<ExpenseResponse> list(@PathVariable Long restaurantId) {
		return service.list(restaurantId);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ExpenseResponse add(@PathVariable Long restaurantId, @Valid @RequestBody ExpenseRequest request) {
		return service.add(restaurantId, request);
	}

	@DeleteMapping("/{expenseId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long restaurantId, @PathVariable Long expenseId) {
		service.delete(restaurantId, expenseId);
	}

}
