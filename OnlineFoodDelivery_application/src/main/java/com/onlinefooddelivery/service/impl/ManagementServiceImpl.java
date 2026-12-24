package com.onlinefooddelivery.service.impl;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.onlinefooddelivery.dto.AdminUserView;
import com.onlinefooddelivery.entity.*;
import com.onlinefooddelivery.repository.*;
import com.onlinefooddelivery.service.ManagementService;

@Service @Transactional(readOnly = true)
public class ManagementServiceImpl implements ManagementService {
    private final UserRepository users; private final RestaurantRepository restaurants;
    private final OrderRepository orders; private final OrderItemRepository orderItems;
    public ManagementServiceImpl(UserRepository users, RestaurantRepository restaurants, OrderRepository orders, OrderItemRepository orderItems) {
        this.users = users; this.restaurants = restaurants; this.orders = orders; this.orderItems = orderItems;
    }
    public List<AdminUserView> users() {
        return users.findAll().stream().map(u -> new AdminUserView(u.getId(), u.getFullName(), u.getEmail(), u.getRole().getName(), u.isEnabled())).toList();
    }
    @Transactional
    public void setEnabled(Long id, boolean enabled) {
        User u = users.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        if (u.getRole().getName().equals("ADMIN")) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Admins cannot be blocked");
        u.setEnabled(enabled);
    }
    public List<CustomerOrder> allOrders() { return orders.findAll(Sort.by(Sort.Direction.DESC, "id")); }

    public Map<String, Object> stats() {
        Map<String, Long> byStatus = new LinkedHashMap<>();
        orders.countByStatus().forEach(r -> byStatus.put(r[0].toString(), (Long) r[1]));
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("customers", users.countByRoleName("CUSTOMER")); m.put("owners", users.countByRoleName("OWNER"));
        m.put("restaurants", restaurants.count()); m.put("orders", orders.count());
        m.put("revenue", orders.revenue()); m.put("byStatus", byStatus);
        m.put("topRestaurants", perRestaurant(null));
        return m;
    }
    public Map<String, Object> ownerReport(String email) {
        List<Long> ids = restaurants.findByOwnerId(users.findByEmail(email).orElseThrow().getId()).stream().map(Restaurant::getId).toList();
        List<Map<String, Object>> per = perRestaurant(ids);
        BigDecimal revenue = per.stream().map(x -> (BigDecimal) x.get("revenue")).reduce(BigDecimal.ZERO, BigDecimal::add);
        long count = per.stream().mapToLong(x -> (Long) x.get("orders")).sum();
        List<Map<String, Object>> dishes = ids.isEmpty() ? List.of() : orderItems.topDishes(ids).stream()
                .<Map<String, Object>>map(r -> Map.of("name", r[0], "quantity", r[1], "revenue", r[2])).toList();
        return Map.of("revenue", revenue, "orders", count, "restaurants", per, "topDishes", dishes);
    }
    private List<Map<String, Object>> perRestaurant(Collection<Long> only) {
        Map<Long, String> names = restaurants.findAll().stream().collect(Collectors.toMap(Restaurant::getId, Restaurant::getName));
        return orders.revenueByRestaurant().stream().filter(r -> only == null || only.contains((Long) r[0]))
                .<Map<String, Object>>map(r -> Map.of("name", names.get((Long) r[0]), "revenue", r[1], "orders", r[2])).toList();
    }
}
