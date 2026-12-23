package com.serveos.restaurant;

import org.springframework.data.jpa.repository.JpaRepository;

// Spring writes the save and find code for us.
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
}
