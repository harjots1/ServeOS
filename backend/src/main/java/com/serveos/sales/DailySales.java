package com.serveos.sales;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.serveos.restaurant.Restaurant;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

// One DailySales object matches one row in the daily_sales table.
@Entity
@Table(name = "daily_sales")
public class DailySales {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "restaurant_id")
	private Restaurant restaurant;

	private LocalDate saleDate;

	private BigDecimal cashSales;

	private BigDecimal cardSales;

	private BigDecimal deliverySales;

	protected DailySales() {
	}

	public DailySales(Restaurant restaurant, LocalDate saleDate, BigDecimal cashSales, BigDecimal cardSales,
			BigDecimal deliverySales) {
		this.restaurant = restaurant;
		this.saleDate = saleDate;
		this.cashSales = cashSales;
		this.cardSales = cardSales;
		this.deliverySales = deliverySales;
	}

	public Long getId() {
		return id;
	}

	public LocalDate getSaleDate() {
		return saleDate;
	}

	public BigDecimal getCashSales() {
		return cashSales;
	}

	public BigDecimal getCardSales() {
		return cardSales;
	}

	public BigDecimal getDeliverySales() {
		return deliverySales;
	}

	// All money taken that day
	public BigDecimal getTotal() {
		return cashSales.add(cardSales).add(deliverySales);
	}

}
