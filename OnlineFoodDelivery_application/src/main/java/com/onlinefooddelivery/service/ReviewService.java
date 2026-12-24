package com.onlinefooddelivery.service;
import java.util.List;
import com.onlinefooddelivery.dto.ReviewView;

public interface ReviewService {
    void add(String email, Long orderId, int rating, String comment);
    List<ReviewView> forRestaurant(Long restaurantId);
}
