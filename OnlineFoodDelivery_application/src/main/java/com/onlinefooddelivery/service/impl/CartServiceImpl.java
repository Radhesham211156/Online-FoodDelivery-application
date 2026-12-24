package com.onlinefooddelivery.service.impl;
import java.math.*;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.onlinefooddelivery.dto.*;
import com.onlinefooddelivery.entity.*;
import com.onlinefooddelivery.repository.*;
import com.onlinefooddelivery.service.CartService;

@Service @Transactional
public class CartServiceImpl implements CartService {
    private final CartRepository carts; private final CartItemRepository items;
    private final FoodItemRepository foods; private final RestaurantRepository restaurants;
    private final CouponRepository coupons; private final UserRepository users;

    public CartServiceImpl(CartRepository carts, CartItemRepository items, FoodItemRepository foods,
                           RestaurantRepository restaurants, CouponRepository coupons, UserRepository users) {
        this.carts = carts; this.items = items; this.foods = foods;
        this.restaurants = restaurants; this.coupons = coupons; this.users = users;
    }

    public void add(String email, ShopRequests.CartItemRequest r) {
        FoodItem f = foods.findById(r.foodItemId()).filter(x -> !x.isDeleted() && x.isAvailable())
                .orElseThrow(() -> fail(HttpStatus.BAD_REQUEST, "Item is not available"));
        Restaurant rest = restaurants.findById(f.getRestaurantId()).orElseThrow();
        if (rest.getStatus() != Restaurant.Status.APPROVED) throw fail(HttpStatus.BAD_REQUEST, "Restaurant is not open");
        Cart cart = cart(email);
        if (!items.findByCartId(cart.getId()).isEmpty() && !f.getRestaurantId().equals(cart.getRestaurantId()))
            throw fail(HttpStatus.CONFLICT, "Your cart has items from another restaurant. Clear it first.");
        cart.setRestaurantId(f.getRestaurantId());
        CartItem item = items.findByCartIdAndFoodItemId(cart.getId(), f.getId())
                .orElseGet(() -> new CartItem(cart.getId(), f.getId()));
        item.setQuantity(Math.min(20, item.getQuantity() + r.quantity()));
        items.save(item);
    }
    public void setQuantity(String email, Long foodItemId, int quantity) {
        if (quantity < 1 || quantity > 20) throw fail(HttpStatus.BAD_REQUEST, "Quantity must be 1-20");
        find(email, foodItemId).setQuantity(quantity);
    }
    public void remove(String email, Long foodItemId) { items.delete(find(email, foodItemId)); }
    public void clear(String email) {
        Cart cart = cart(email);
        items.deleteByCartId(cart.getId());
        cart.setRestaurantId(null);
    }

    @Transactional(readOnly = true)
    public CartView quote(String email, String code) {
        Cart cart = cart(email);
        List<CartView.Line> lines = items.findByCartId(cart.getId()).stream().map(i -> {
            FoodItem f = foods.findById(i.getFoodItemId()).orElseThrow();
            if (f.isDeleted() || !f.isAvailable()) throw fail(HttpStatus.CONFLICT, f.getName() + " is no longer available");
            return new CartView.Line(f.getId(), f.getName(), f.getPrice(), i.getQuantity(),
                    f.getPrice().multiply(BigDecimal.valueOf(i.getQuantity())));
        }).toList();
        BigDecimal subtotal = lines.stream().map(CartView.Line::lineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal discount = BigDecimal.ZERO; Long couponId = null;
        if (code != null && !code.isBlank()) {
            Coupon c = coupons.findByCode(code.trim()).filter(Coupon::isActive)
                    .filter(x -> x.getExpiresAt().isAfter(LocalDateTime.now()))
                    .orElseThrow(() -> fail(HttpStatus.BAD_REQUEST, "Invalid or expired coupon"));
            if (subtotal.compareTo(c.getMinOrder()) < 0)
                throw fail(HttpStatus.BAD_REQUEST, "Minimum order for this coupon is " + c.getMinOrder());
            discount = subtotal.multiply(c.getDiscountPercent()).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
                    .min(c.getMaxDiscount());
            couponId = c.getId();
        }
        return new CartView(cart.getRestaurantId(), lines, subtotal, discount, subtotal.subtract(discount), couponId);
    }

    private Cart cart(String email) {
        Long uid = users.findByEmail(email).orElseThrow().getId();
        return carts.findByUserId(uid).orElseGet(() -> carts.save(new Cart(uid)));
    }
    private CartItem find(String email, Long foodItemId) {
        return items.findByCartIdAndFoodItemId(cart(email).getId(), foodItemId)
                .orElseThrow(() -> fail(HttpStatus.NOT_FOUND, "Item not in cart"));
    }
    private ResponseStatusException fail(HttpStatus s, String m) { return new ResponseStatusException(s, m); }
}
