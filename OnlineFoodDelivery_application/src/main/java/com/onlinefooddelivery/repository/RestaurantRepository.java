package com.onlinefooddelivery.repository;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import com.onlinefooddelivery.entity.Restaurant;

public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
    @Query("""
        select r from Restaurant r where r.status = 'APPROVED'
        and lower(r.name) like lower(concat('%', :q, '%'))
        and (:category is null or exists (select f.id from FoodItem f
             where f.restaurantId = r.id and f.categoryId = :category and f.deleted = false))
        order by r.name""")
    List<Restaurant> search(@Param("q") String q, @Param("category") Long category);
    List<Restaurant> findByOwnerId(Long ownerId);
}
