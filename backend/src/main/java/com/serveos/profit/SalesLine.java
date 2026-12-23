package com.serveos.profit;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.serveos.sales.DailySales;

// One day of sales behind the total.
public record SalesLine(Long id, LocalDate date, BigDecimal total) {

	static SalesLine from(DailySales sales) {
		return new SalesLine(sales.getId(), sales.getSaleDate(), sales.getTotal());
	}

}
