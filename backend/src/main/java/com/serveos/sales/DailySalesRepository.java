package com.serveos.sales;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface DailySalesRepository extends JpaRepository<DailySales, Long> {

	List<DailySales> findByRestaurantIdOrderBySaleDateDesc(Long restaurantId);

	List<DailySales> findByRestaurantIdAndSaleDateBetween(Long restaurantId, LocalDate from, LocalDate to);

	Optional<DailySales> findByIdAndRestaurantId(Long id, Long restaurantId);

	boolean existsByRestaurantIdAndSaleDate(Long restaurantId, LocalDate saleDate);

}
