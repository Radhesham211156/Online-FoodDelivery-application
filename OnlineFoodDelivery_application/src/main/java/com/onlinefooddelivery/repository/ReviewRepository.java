package com.onlinefooddelivery.repository;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import com.onlinefooddelivery.dto.ReviewView;
import com.onlinefooddelivery.entity.Review;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    boolean existsByOrderId(Long orderId);
    @Query("select new com.onlinefooddelivery.dto.ReviewView(r.rating, r.comment) from Review r, CustomerOrder o where r.orderId = o.id and o.restaurantId = :rid order by r.id desc")
    List<ReviewView> forRestaurant(@Param("rid") Long restaurantId);
}
