package com.onlinefooddelivery.service.impl;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.onlinefooddelivery.dto.*;
import com.onlinefooddelivery.entity.*;
import com.onlinefooddelivery.repository.*;
import com.onlinefooddelivery.service.CatalogService;

@Service @Transactional
public class CatalogServiceImpl implements CatalogService {
    private final RestaurantRepository restaurants;
    private final FoodItemRepository foods;
    private final UserRepository users;

    public CatalogServiceImpl(RestaurantRepository restaurants, FoodItemRepository foods, UserRepository users) {
        this.restaurants = restaurants; this.foods = foods; this.users = users;
    }
    public List<Restaurant> search(String q, Long category) { return restaurants.search(q, category); }
    public List<FoodItem> menu(Long id) {
        if (find(id).getStatus() != Restaurant.Status.APPROVED) throw notFound();
        return foods.findByRestaurantIdAndDeletedFalse(id);
    }
    public List<Restaurant> mine(String email) { return restaurants.findByOwnerId(userId(email)); }
    public Restaurant addRestaurant(String email, RestaurantRequest r) {
        return restaurants.save(new Restaurant(userId(email), r.name(), r.address(), r.city()));
    }
    public FoodItem addFood(String email, Long restaurantId, FoodRequest r) {
        checkOwner(email, restaurantId);
        FoodItem item = new FoodItem(restaurantId);
        item.update(r.categoryId(), r.name(), r.price(), r.available());
        item.setDescription(r.description());
        return foods.save(item);
    }
    public FoodItem updateFood(String email, Long foodId, FoodRequest r) {
        FoodItem item = ownedFood(email, foodId);
        item.update(r.categoryId(), r.name(), r.price(), r.available());
        item.setDescription(r.description());
        return item;
    }
    public void deleteFood(String email, Long foodId) { ownedFood(email, foodId).delete(); }
    public Restaurant setStatus(Long id, Restaurant.Status status) {
        Restaurant r = find(id);
        r.setStatus(status);
        return r;
    }
    public Restaurant restaurant(Long id) {
        Restaurant r = find(id);
        if (r.getStatus() != Restaurant.Status.APPROVED) throw notFound();
        return r;
    }
    public List<Restaurant> all() { return restaurants.findAll(); }
    public FoodItem food(Long id) {
        FoodItem f = foods.findById(id).filter(x -> !x.isDeleted()).orElseThrow(this::notFound);
        restaurant(f.getRestaurantId());
        return f;
    }
    public void setRestaurantImage(String email, Long id, String path) { checkOwner(email, id); find(id).setImagePath(path); }
    public void setFoodImage(String email, Long id, String path) { ownedFood(email, id).setImagePath(path); }
    private FoodItem ownedFood(String email, Long id) {
        FoodItem item = foods.findById(id).filter(f -> !f.isDeleted()).orElseThrow(this::notFound);
        checkOwner(email, item.getRestaurantId());
        return item;
    }
    private void checkOwner(String email, Long restaurantId) {
        if (!find(restaurantId).getOwnerId().equals(userId(email)))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not your restaurant");
    }
    private Long userId(String email) { return users.findByEmail(email).orElseThrow().getId(); }
    private Restaurant find(Long id) { return restaurants.findById(id).orElseThrow(this::notFound); }
    private ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Not found");
    }
}
