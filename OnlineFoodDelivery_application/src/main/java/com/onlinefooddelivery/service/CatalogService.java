package com.onlinefooddelivery.service;
import java.util.List;
import com.onlinefooddelivery.dto.*;
import com.onlinefooddelivery.entity.*;

public interface CatalogService {
    List<Restaurant> search(String q, Long category);
    List<FoodItem> menu(Long restaurantId);
    List<Restaurant> mine(String email);
    Restaurant addRestaurant(String email, RestaurantRequest request);
    FoodItem addFood(String email, Long restaurantId, FoodRequest request);
    FoodItem updateFood(String email, Long foodId, FoodRequest request);
    void deleteFood(String email, Long foodId);
    Restaurant restaurant(Long id);
    FoodItem food(Long id);
    void setRestaurantImage(String email, Long id, String path);
    void setFoodImage(String email, Long id, String path);
    List<Restaurant> all();
    Restaurant setStatus(Long restaurantId, Restaurant.Status status);
}
