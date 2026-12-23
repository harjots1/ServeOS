package com.serveos.sales;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

// What someone sends us at closing time. Zero is allowed, because some days have no cash sales.
public record DailySalesRequest(
		@NotNull LocalDate date,

		@NotNull @DecimalMin("0.00") @Digits(integer = 10, fraction = 2) BigDecimal cashSales,

		@NotNull @DecimalMin("0.00") @Digits(integer = 10, fraction = 2) BigDecimal cardSales,

		@NotNull @DecimalMin("0.00") @Digits(integer = 10, fraction = 2) BigDecimal deliverySales) {
}
