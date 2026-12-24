package com.onlinefooddelivery.service.impl;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.onlinefooddelivery.dto.ReviewView;
import com.onlinefooddelivery.entity.*;
import com.onlinefooddelivery.repository.*;
import com.onlinefooddelivery.service.ReviewService;

@Service @Transactional
public class ReviewServiceImpl implements ReviewService {
    private final ReviewRepository reviews; private final OrderRepository orders; private final UserRepository users;
    public ReviewServiceImpl(ReviewRepository reviews, OrderRepository orders, UserRepository users) {
        this.reviews = reviews; this.orders = orders; this.users = users;
    }
    public void add(String email, Long orderId, int rating, String comment) {
        Long uid = users.findByEmail(email).orElseThrow().getId();
        CustomerOrder o = orders.findById(orderId).filter(x -> x.getUserId().equals(uid))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
        if (o.getStatus() != CustomerOrder.Status.DELIVERED)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You can review an order after it is delivered");
        if (reviews.existsByOrderId(orderId)) throw new ResponseStatusException(HttpStatus.CONFLICT, "Already reviewed");
        reviews.save(new Review(orderId, rating, comment));
    }
    @Transactional(readOnly = true)
    public List<ReviewView> forRestaurant(Long id) { return reviews.forRestaurant(id); }
}
