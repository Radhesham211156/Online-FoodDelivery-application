package com.onlinefooddelivery.controller;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.io.IOException;
import java.security.Principal;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.onlinefooddelivery.config.ImageStorage;
import com.onlinefooddelivery.dto.*;
import com.onlinefooddelivery.entity.CustomerOrder;
import com.onlinefooddelivery.service.*;

@RestController @RequestMapping("/api")
public class ExtraController {
    public record ReviewRequest(@Min(1) @Max(5) int rating, @Size(max = 500) String comment) { }
    private final CatalogService catalog; private final ImageStorage storage;
    private final ReviewService reviews; private final ManagementService management;

    public ExtraController(CatalogService catalog, ImageStorage storage, ReviewService reviews, ManagementService management) {
        this.catalog = catalog; this.storage = storage; this.reviews = reviews; this.management = management;
    }
    @PostMapping("/owner/restaurants/{id}/image")
    public Map<String, String> restaurantImage(Principal p, @PathVariable Long id, @RequestParam MultipartFile file) throws IOException {
        String path = storage.save(file);
        catalog.setRestaurantImage(p.getName(), id, path);
        return Map.of("path", path);
    }
    @PostMapping("/owner/foods/{id}/image")
    public Map<String, String> foodImage(Principal p, @PathVariable Long id, @RequestParam MultipartFile file) throws IOException {
        String path = storage.save(file);
        catalog.setFoodImage(p.getName(), id, path);
        return Map.of("path", path);
    }
    @PostMapping("/orders/{id}/review") @ResponseStatus(HttpStatus.CREATED)
    public void review(Principal p, @PathVariable Long id, @Valid @RequestBody ReviewRequest body) {
        reviews.add(p.getName(), id, body.rating(), body.comment());
    }
    @GetMapping("/restaurants/{id}/reviews")
    public List<ReviewView> restaurantReviews(@PathVariable Long id) { return reviews.forRestaurant(id); }

    @GetMapping("/admin/users") public List<AdminUserView> users() { return management.users(); }
    @PutMapping("/admin/users/{id}/enabled")
    public void enable(@PathVariable Long id, @RequestParam boolean value) { management.setEnabled(id, value); }
    @GetMapping("/admin/orders") public List<CustomerOrder> allOrders() { return management.allOrders(); }
    @GetMapping("/admin/stats") public Map<String, Object> stats() { return management.stats(); }
    @GetMapping("/owner/report") public Map<String, Object> report(Principal p) { return management.ownerReport(p.getName()); }
}
