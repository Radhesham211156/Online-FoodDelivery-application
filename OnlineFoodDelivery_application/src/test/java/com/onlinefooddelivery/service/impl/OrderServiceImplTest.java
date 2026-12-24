package com.onlinefooddelivery.service.impl;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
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
import com.onlinefooddelivery.dto.ShopRequests.OrderRequest;
import com.onlinefooddelivery.entity.*;
import com.onlinefooddelivery.repository.*;
import com.onlinefooddelivery.service.CartService;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class OrderServiceImplTest {
    static final String EMAIL = "asha@example.com";
    @Mock CartService cart;
    @Mock OrderRepository orders;
    @Mock OrderItemRepository orderItems;
    @Mock PaymentRepository payments;
    @Mock AddressRepository addresses;
    @Mock CouponRepository coupons;
    @Mock RestaurantRepository restaurants;
    @Mock UserRepository users;
    @InjectMocks OrderServiceImpl service;

    @BeforeEach
    void setUp() {
        User user = new User(null, "Asha", EMAIL, "hash", null);
        ReflectionTestUtils.setField(user, "id", 1L);
        when(users.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(orders.save(any())).thenAnswer(i -> {
            CustomerOrder o = i.getArgument(0);
            ReflectionTestUtils.setField(o, "id", 100L);
            return o;
        });
    }

    private CartView cartWithOneDish() {
        var line = new CartView.Line(5L, "Masala Dosa", new BigDecimal("90.00"), 2, new BigDecimal("180.00"));
        return new CartView(3L, List.of(line), new BigDecimal("180.00"), new BigDecimal("18.00"), new BigDecimal("162.00"), null);
    }
    private void addressOf(long userId) {
        Address a = new Address(userId, "12 MG Road", "Pune", "411001");
        ReflectionTestUtils.setField(a, "id", 7L);
        when(addresses.findById(7L)).thenReturn(Optional.of(a));
    }
    private CustomerOrder orderIn(CustomerOrder.Status status) {
        CustomerOrder o = new CustomerOrder(1L, 3L, null, "addr", BigDecimal.TEN, BigDecimal.ZERO, BigDecimal.TEN);
        ReflectionTestUtils.setField(o, "id", 100L);
        o.setStatus(status);
        when(orders.findById(100L)).thenReturn(Optional.of(o));
        return o;
    }
    private void restaurantOwnedBy(long ownerId) {
        when(restaurants.findById(3L)).thenReturn(Optional.of(new Restaurant(ownerId, "R", "Road", "Pune")));
    }
    private void assertStatus(ThrowingCallable call, int status) {
        assertThatThrownBy(call).isInstanceOfSatisfying(ResponseStatusException.class,
                e -> assertThat(e.getStatusCode().value()).isEqualTo(status));
    }

    @Test
    void orderUsesTheServerCalculatedTotal() {
        when(cart.quote(EMAIL, "SAVE10")).thenReturn(cartWithOneDish());
        addressOf(1L);
        CustomerOrder o = service.place(EMAIL, new OrderRequest(7L, "SAVE10", Payment.Method.COD));
        assertThat(o.getTotal()).isEqualByComparingTo("162.00");
        assertThat(o.getDiscount()).isEqualByComparingTo("18.00");
        assertThat(o.getDeliveryAddress()).contains("12 MG Road");
        verify(orderItems).save(any(OrderItem.class));
        verify(cart).clear(EMAIL);
    }

    @Test
    void onlinePaymentIsMarkedPaidAndCodStaysPending() {
        when(cart.quote(any(), any())).thenReturn(cartWithOneDish());
        addressOf(1L);
        service.place(EMAIL, new OrderRequest(7L, null, Payment.Method.MOCK_ONLINE));
        service.place(EMAIL, new OrderRequest(7L, null, Payment.Method.COD));
        ArgumentCaptor<Payment> saved = ArgumentCaptor.forClass(Payment.class);
        verify(payments, times(2)).save(saved.capture());
        assertThat(saved.getAllValues()).extracting(Payment::getStatus)
                .containsExactly(Payment.Status.PAID, Payment.Status.PENDING);
    }

    @Test
    void emptyCartCannotBeOrdered() {
        when(cart.quote(any(), any())).thenReturn(new CartView(null, List.of(), BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, null));
        addressOf(1L);
        assertStatus(() -> service.place(EMAIL, new OrderRequest(7L, null, Payment.Method.COD)), 400);
    }

    @Test
    void anotherUsersAddressIsRejected() {
        when(cart.quote(any(), any())).thenReturn(cartWithOneDish());
        addressOf(99L);
        assertStatus(() -> service.place(EMAIL, new OrderRequest(7L, null, Payment.Method.COD)), 400);
    }

    @Test
    void invalidStatusJumpIsRejected() {
        orderIn(CustomerOrder.Status.PLACED);
        restaurantOwnedBy(1L);
        assertStatus(() -> service.updateStatus(EMAIL, 100L, CustomerOrder.Status.DELIVERED), 409);
    }

    @Test
    void anotherOwnerCannotChangeTheOrder() {
        orderIn(CustomerOrder.Status.PLACED);
        restaurantOwnedBy(2L);
        assertStatus(() -> service.updateStatus(EMAIL, 100L, CustomerOrder.Status.ACCEPTED), 403);
    }

    @Test
    void cashPaymentIsMarkedPaidOnDelivery() {
        CustomerOrder o = orderIn(CustomerOrder.Status.OUT_FOR_DELIVERY);
        restaurantOwnedBy(1L);
        Payment cod = new Payment(100L, Payment.Method.COD, Payment.Status.PENDING, BigDecimal.TEN);
        when(payments.findByOrderId(100L)).thenReturn(Optional.of(cod));
        service.updateStatus(EMAIL, 100L, CustomerOrder.Status.DELIVERED);
        assertThat(o.getStatus()).isEqualTo(CustomerOrder.Status.DELIVERED);
        assertThat(cod.getStatus()).isEqualTo(Payment.Status.PAID);
    }
}
