package com.serveos.sales;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DailySalesResponse(Long id, LocalDate date, BigDecimal cashSales, BigDecimal cardSales,
		BigDecimal deliverySales, BigDecimal total) {

	static DailySalesResponse from(DailySales sales) {
		return new DailySalesResponse(sales.getId(), sales.getSaleDate(), sales.getCashSales(),
				sales.getCardSales(), sales.getDeliverySales(), sales.getTotal());
	}

}
