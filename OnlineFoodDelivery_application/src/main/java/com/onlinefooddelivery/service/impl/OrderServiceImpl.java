package com.onlinefooddelivery.service.impl;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.onlinefooddelivery.dto.*;
import com.onlinefooddelivery.dto.ShopRequests.*;
import com.onlinefooddelivery.entity.*;
import com.onlinefooddelivery.repository.*;
import com.onlinefooddelivery.service.*;

@Service @Transactional
public class OrderServiceImpl implements OrderService {
    private final CartService cart; private final OrderRepository orders; private final OrderItemRepository orderItems;
    private final PaymentRepository payments; private final AddressRepository addresses;
    private final CouponRepository coupons; private final RestaurantRepository restaurants; private final UserRepository users;

    public OrderServiceImpl(CartService cart, OrderRepository orders, OrderItemRepository orderItems,
            PaymentRepository payments, AddressRepository addresses, CouponRepository coupons,
            RestaurantRepository restaurants, UserRepository users) {
        this.cart = cart; this.orders = orders; this.orderItems = orderItems; this.payments = payments;
        this.addresses = addresses; this.coupons = coupons; this.restaurants = restaurants; this.users = users;
    }

    public CustomerOrder place(String email, OrderRequest r) {
        Long uid = uid(email);
        CartView view = cart.quote(email, r.couponCode()); // prices always come from the database
        if (view.lines().isEmpty()) throw fail(HttpStatus.BAD_REQUEST, "Cart is empty");
        Address a = addresses.findById(r.addressId()).filter(x -> x.getUserId().equals(uid))
                .orElseThrow(() -> fail(HttpStatus.BAD_REQUEST, "Choose a valid delivery address"));
        CustomerOrder o = orders.save(new CustomerOrder(uid, view.restaurantId(), view.couponId(), a.text(),
                view.subtotal(), view.discount(), view.total()));
        view.lines().forEach(l -> orderItems.save(new OrderItem(o.getId(), l.foodItemId(), l.name(), l.price(), l.quantity())));
        boolean online = r.paymentMethod() == Payment.Method.MOCK_ONLINE;
        payments.save(new Payment(o.getId(), r.paymentMethod(),
                online ? Payment.Status.PAID : Payment.Status.PENDING, view.total()));
        cart.clear(email);
        return o;
    }
    @Transactional(readOnly = true)
    public List<CustomerOrder> mine(String email) { return orders.findByUserIdOrderByIdDesc(uid(email)); }

    @Transactional(readOnly = true)
    public Detail detail(String email, Long id) {
        CustomerOrder o = orders.findById(id).filter(x -> x.getUserId().equals(uid(email)))
                .orElseThrow(() -> fail(HttpStatus.NOT_FOUND, "Order not found"));
        return new Detail(o, orderItems.findByOrderId(id), payments.findByOrderId(id).orElse(null));
    }
    @Transactional(readOnly = true)
    public List<CustomerOrder> forOwner(String email) {
        List<Long> ids = restaurants.findByOwnerId(uid(email)).stream().map(Restaurant::getId).toList();
        return ids.isEmpty() ? List.of() : orders.findByRestaurantIdInOrderByIdDesc(ids);
    }
    public CustomerOrder updateStatus(String email, Long id, CustomerOrder.Status next) {
        CustomerOrder o = orders.findById(id).orElseThrow(() -> fail(HttpStatus.NOT_FOUND, "Order not found"));
        Restaurant rest = restaurants.findById(o.getRestaurantId()).orElseThrow();
        if (!rest.getOwnerId().equals(uid(email))) throw fail(HttpStatus.FORBIDDEN, "Not your restaurant");
        if (!o.getStatus().canMoveTo(next)) throw fail(HttpStatus.CONFLICT, "Cannot move from " + o.getStatus() + " to " + next);
        o.setStatus(next);
        payments.findByOrderId(id).ifPresent(p -> {
            if (next == CustomerOrder.Status.DELIVERED && p.getMethod() == Payment.Method.COD) p.setStatus(Payment.Status.PAID);
            if (next == CustomerOrder.Status.REJECTED && p.getStatus() == Payment.Status.PAID) p.setStatus(Payment.Status.REFUNDED);
        });
        return o;
    }
    public Address addAddress(String email, AddressRequest r) {
        return addresses.save(new Address(uid(email), r.line1(), r.city(), r.pincode()));
    }
    @Transactional(readOnly = true)
    public List<Address> addresses(String email) { return addresses.findByUserId(uid(email)); }

    public Coupon addCoupon(CouponRequest r) {
        if (coupons.findByCode(r.code().trim()).isPresent()) throw fail(HttpStatus.CONFLICT, "Coupon code already exists");
        return coupons.save(new Coupon(r.code().trim(), r.percent(), r.maxDiscount(), r.minOrder(), r.expiresAt()));
    }
    private Long uid(String email) { return users.findByEmail(email).orElseThrow().getId(); }
    private ResponseStatusException fail(HttpStatus s, String m) { return new ResponseStatusException(s, m); }
}
