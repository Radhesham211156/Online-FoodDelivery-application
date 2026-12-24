package com.onlinefooddelivery.controller;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import com.onlinefooddelivery.dto.ShopRequests.*;
import com.onlinefooddelivery.entity.*;
import com.onlinefooddelivery.service.OrderService;

@RestController @RequestMapping("/api")
public class OrderController {
    private final OrderService service;
    public OrderController(OrderService service) { this.service = service; }

    @PostMapping("/orders") @ResponseStatus(HttpStatus.CREATED)
    public CustomerOrder place(Principal p, @Valid @RequestBody OrderRequest body) { return service.place(p.getName(), body); }
    @GetMapping("/orders")
    public List<CustomerOrder> mine(Principal p) { return service.mine(p.getName()); }
    @GetMapping("/orders/{id}")
    public OrderService.Detail detail(Principal p, @PathVariable Long id) { return service.detail(p.getName(), id); }

    @GetMapping("/owner/orders")
    public List<CustomerOrder> ownerOrders(Principal p) { return service.forOwner(p.getName()); }
    @PutMapping("/owner/orders/{id}/status")
    public CustomerOrder status(Principal p, @PathVariable Long id, @RequestParam CustomerOrder.Status value) {
        return service.updateStatus(p.getName(), id, value);
    }
    @PostMapping("/admin/coupons") @ResponseStatus(HttpStatus.CREATED)
    public Coupon coupon(@Valid @RequestBody CouponRequest body) { return service.addCoupon(body); }
}
