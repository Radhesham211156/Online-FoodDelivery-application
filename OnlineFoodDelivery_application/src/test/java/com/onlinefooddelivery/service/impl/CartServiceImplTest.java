package com.onlinefooddelivery.service.impl;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.*;
import org.mockito.quality.Strictness;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;
import com.onlinefooddelivery.dto.*;
import com.onlinefooddelivery.entity.*;
import com.onlinefooddelivery.repository.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class CartServiceImplTest {
    static final String EMAIL = "asha@example.com";
    @Mock CartRepository carts;
    @Mock CartItemRepository items;
    @Mock FoodItemRepository foods;
    @Mock RestaurantRepository restaurants;
    @Mock CouponRepository coupons;
    @Mock UserRepository users;
    @InjectMocks CartServiceImpl service;
    Cart cart;

    @BeforeEach
    void setUp() {
        User user = new User(null, "Asha", EMAIL, "hash", null);
        ReflectionTestUtils.setField(user, "id", 1L);
        cart = new Cart(1L);
        ReflectionTestUtils.setField(cart, "id", 10L);
        when(users.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(carts.findByUserId(1L)).thenReturn(Optional.of(cart));
    }

    private FoodItem food(long id, long restaurantId, String price, boolean available) {
        FoodItem f = new FoodItem(restaurantId);
        f.update(1L, "Dish " + id, new BigDecimal(price), available);
        ReflectionTestUtils.setField(f, "id", id);
        when(foods.findById(id)).thenReturn(Optional.of(f));
        return f;
    }
    private CartItem line(long foodId, int qty) {
        CartItem i = new CartItem(10L, foodId);
        i.setQuantity(qty);
        return i;
    }
    private Coupon coupon(String percent, String max, String min, LocalDateTime expires) {
        Coupon c = new Coupon("SAVE", new BigDecimal(percent), new BigDecimal(max), new BigDecimal(min), expires);
        when(coupons.findByCode("SAVE")).thenReturn(Optional.of(c));
        return c;
    }
    private void assertStatus(ThrowingCallable call, int status) {
        assertThatThrownBy(call).isInstanceOfSatisfying(ResponseStatusException.class,
                e -> assertThat(e.getStatusCode().value()).isEqualTo(status));
    }

    @Test
    void totalIsPriceTimesQuantity() {
        food(5, 1, "90.00", true);
        when(items.findByCartId(10L)).thenReturn(List.of(line(5, 2)));
        CartView view = service.quote(EMAIL, null);
        assertThat(view.subtotal()).isEqualByComparingTo("180.00");
        assertThat(view.discount()).isEqualByComparingTo("0");
        assertThat(view.total()).isEqualByComparingTo("180.00");
    }

    @Test
    void percentCouponReducesTheTotal() {
        food(5, 1, "90.00", true);
        when(items.findByCartId(10L)).thenReturn(List.of(line(5, 2)));
        coupon("10", "50", "100", LocalDateTime.now().plusDays(1));
        CartView view = service.quote(EMAIL, "SAVE");
        assertThat(view.discount()).isEqualByComparingTo("18.00");
        assertThat(view.total()).isEqualByComparingTo("162.00");
    }

    @Test
    void discountIsCappedAtTheCouponMaximum() {
        food(5, 1, "90.00", true);
        when(items.findByCartId(10L)).thenReturn(List.of(line(5, 2)));
        coupon("50", "20", "0", LocalDateTime.now().plusDays(1));
        assertThat(service.quote(EMAIL, "SAVE").discount()).isEqualByComparingTo("20.00");
    }

    @Test
    void couponBelowMinimumOrderIsRejected() {
        food(5, 1, "90.00", true);
        when(items.findByCartId(10L)).thenReturn(List.of(line(5, 1)));
        coupon("10", "50", "100", LocalDateTime.now().plusDays(1));
        assertStatus(() -> service.quote(EMAIL, "SAVE"), 400);
    }

    @Test
    void expiredCouponIsRejected() {
        food(5, 1, "90.00", true);
        when(items.findByCartId(10L)).thenReturn(List.of(line(5, 2)));
        coupon("10", "50", "0", LocalDateTime.now().minusDays(1));
        assertStatus(() -> service.quote(EMAIL, "SAVE"), 400);
    }

    @Test
    void unavailableItemBlocksTheCart() {
        food(5, 1, "90.00", false);
        when(items.findByCartId(10L)).thenReturn(List.of(line(5, 1)));
        assertStatus(() -> service.quote(EMAIL, null), 409);
    }

    @Test
    void cartCannotMixRestaurants() {
        food(5, 2, "90.00", true);
        Restaurant other = new Restaurant(9L, "Other", "Road", "Pune");
        other.setStatus(Restaurant.Status.APPROVED);
        when(restaurants.findById(2L)).thenReturn(Optional.of(other));
        cart.setRestaurantId(1L);
        when(items.findByCartId(10L)).thenReturn(List.of(line(1, 1)));
        assertStatus(() -> service.add(EMAIL, new ShopRequests.CartItemRequest(5L, 1)), 409);
    }

    @Test
    void quantityIsCappedAtTwenty() {
        food(5, 1, "90.00", true);
        Restaurant r = new Restaurant(9L, "R", "Road", "Pune");
        r.setStatus(Restaurant.Status.APPROVED);
        when(restaurants.findById(1L)).thenReturn(Optional.of(r));
        cart.setRestaurantId(1L);
        CartItem existing = line(5, 19);
        when(items.findByCartId(10L)).thenReturn(List.of(existing));
        when(items.findByCartIdAndFoodItemId(10L, 5L)).thenReturn(Optional.of(existing));
        service.add(EMAIL, new ShopRequests.CartItemRequest(5L, 5));
        ArgumentCaptor<CartItem> saved = ArgumentCaptor.forClass(CartItem.class);
        verify(items).save(saved.capture());
        assertThat(saved.getValue().getQuantity()).isEqualTo(20);
    }
}
