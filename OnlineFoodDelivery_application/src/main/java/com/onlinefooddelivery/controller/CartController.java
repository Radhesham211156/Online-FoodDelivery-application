package com.onlinefooddelivery.controller;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import com.onlinefooddelivery.dto.*;
import com.onlinefooddelivery.dto.ShopRequests.*;
import com.onlinefooddelivery.entity.Address;
import com.onlinefooddelivery.service.*;

@RestController @RequestMapping("/api")
public class CartController {
    private final CartService cart; private final OrderService orders;
    public CartController(CartService cart, OrderService orders) { this.cart = cart; this.orders = orders; }

    @GetMapping("/cart")
    public CartView view(Principal p, @RequestParam(required = false) String coupon) { return cart.quote(p.getName(), coupon); }
    @PostMapping("/cart/items") @ResponseStatus(HttpStatus.CREATED)
    public void add(Principal p, @Valid @RequestBody CartItemRequest body) { cart.add(p.getName(), body); }
    @PutMapping("/cart/items/{foodId}")
    public void quantity(Principal p, @PathVariable Long foodId, @RequestParam int quantity) { cart.setQuantity(p.getName(), foodId, quantity); }
    @DeleteMapping("/cart/items/{foodId}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(Principal p, @PathVariable Long foodId) { cart.remove(p.getName(), foodId); }
    @DeleteMapping("/cart") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void clear(Principal p) { cart.clear(p.getName()); }

    @GetMapping("/addresses")
    public List<Address> addresses(Principal p) { return orders.addresses(p.getName()); }
    @PostMapping("/addresses") @ResponseStatus(HttpStatus.CREATED)
    public Address addAddress(Principal p, @Valid @RequestBody AddressRequest body) { return orders.addAddress(p.getName(), body); }
}
