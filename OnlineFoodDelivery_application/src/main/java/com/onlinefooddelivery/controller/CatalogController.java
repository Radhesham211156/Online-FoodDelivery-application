package com.onlinefooddelivery.controller;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import com.onlinefooddelivery.dto.*;
import com.onlinefooddelivery.entity.*;
import com.onlinefooddelivery.repository.FoodCategoryRepository;
import com.onlinefooddelivery.service.CatalogService;

@RestController @RequestMapping("/api")
public class CatalogController {
    private final CatalogService service;
    private final FoodCategoryRepository categories;

    public CatalogController(CatalogService service, FoodCategoryRepository categories) {
        this.service = service; this.categories = categories;
    }
    @GetMapping("/restaurants")
    public List<Restaurant> search(@RequestParam(defaultValue = "") String q,
                                   @RequestParam(required = false) Long category) {
        return service.search(q, category);
    }
    @GetMapping("/restaurants/{id}/menu")
    public List<FoodItem> menu(@PathVariable Long id) { return service.menu(id); }

    @GetMapping("/categories")
    public List<FoodCategory> categories() { return categories.findAll(); }

    @PostMapping("/admin/categories") @ResponseStatus(HttpStatus.CREATED)
    public FoodCategory addCategory(@RequestBody Map<String, String> body) {
        String name = body.getOrDefault("name", "").trim();
        if (name.isEmpty() || name.length() > 60)
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.BAD_REQUEST, "Name must be 1-60 characters");
        return categories.save(new FoodCategory(name));
    }
    @PutMapping("/admin/restaurants/{id}/status")
    public Restaurant status(@PathVariable Long id, @RequestParam Restaurant.Status value) {
        return service.setStatus(id, value);
    }
    @GetMapping("/owner/restaurants")
    public List<Restaurant> mine(Principal p) { return service.mine(p.getName()); }

    @PostMapping("/owner/restaurants") @ResponseStatus(HttpStatus.CREATED)
    public Restaurant add(Principal p, @Valid @RequestBody RestaurantRequest body) {
        return service.addRestaurant(p.getName(), body);
    }
    @PostMapping("/owner/restaurants/{id}/foods") @ResponseStatus(HttpStatus.CREATED)
    public FoodItem addFood(Principal p, @PathVariable Long id, @Valid @RequestBody FoodRequest body) {
        return service.addFood(p.getName(), id, body);
    }
    @PutMapping("/owner/foods/{id}")
    public FoodItem update(Principal p, @PathVariable Long id, @Valid @RequestBody FoodRequest body) {
        return service.updateFood(p.getName(), id, body);
    }
    @DeleteMapping("/owner/foods/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(Principal p, @PathVariable Long id) { service.deleteFood(p.getName(), id); }

    @GetMapping("/restaurants/{id}")
    public Restaurant one(@PathVariable Long id) { return service.restaurant(id); }
    @GetMapping("/foods/{id}")
    public FoodItem food(@PathVariable Long id) { return service.food(id); }
    @GetMapping("/admin/restaurants")
    public List<Restaurant> all() { return service.all(); }
}
