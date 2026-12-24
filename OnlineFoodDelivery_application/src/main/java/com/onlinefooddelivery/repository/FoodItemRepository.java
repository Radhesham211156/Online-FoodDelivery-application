package com.onlinefooddelivery.repository;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import com.onlinefooddelivery.entity.FoodItem;

public interface FoodItemRepository extends JpaRepository<FoodItem, Long> {
    List<FoodItem> findByRestaurantIdAndDeletedFalse(Long restaurantId);
}
