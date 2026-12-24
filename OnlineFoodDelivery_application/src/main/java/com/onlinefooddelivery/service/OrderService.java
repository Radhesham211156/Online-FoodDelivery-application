package com.onlinefooddelivery.service;
import java.util.List;
import com.onlinefooddelivery.dto.ShopRequests.*;
import com.onlinefooddelivery.entity.*;

public interface OrderService {
    record Detail(CustomerOrder order, List<OrderItem> items, Payment payment) { }
    CustomerOrder place(String email, OrderRequest request);
    List<CustomerOrder> mine(String email);
    Detail detail(String email, Long orderId);
    List<CustomerOrder> forOwner(String email);
    CustomerOrder updateStatus(String email, Long orderId, CustomerOrder.Status next);
    Address addAddress(String email, AddressRequest request);
    List<Address> addresses(String email);
    Coupon addCoupon(CouponRequest request);
}
