package com.onlinefooddelivery.repository;
import org.springframework.data.jpa.repository.*;
import com.onlinefooddelivery.entity.FoodCategory;

public interface FoodCategoryRepository extends JpaRepository<FoodCategory, Long> { }
