package com.onlinefooddelivery.repository;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import com.onlinefooddelivery.entity.*;

public interface CartItemRepository extends JpaRepository<CartItem, Long> { List<CartItem> findByCartId(Long cartId);
    Optional<CartItem> findByCartIdAndFoodItemId(Long cartId, Long foodItemId);
    void deleteByCartId(Long cartId); }
