package com.onlinefooddelivery.service;
import com.onlinefooddelivery.dto.*;

public interface CartService {
    CartView quote(String email, String couponCode);
    void add(String email, ShopRequests.CartItemRequest request);
    void setQuantity(String email, Long foodItemId, int quantity);
    void remove(String email, Long foodItemId);
    void clear(String email);
}
