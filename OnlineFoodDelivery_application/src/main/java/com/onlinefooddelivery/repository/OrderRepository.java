package com.onlinefooddelivery.repository;
import java.math.BigDecimal;
import org.springframework.data.jpa.repository.Query;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import com.onlinefooddelivery.entity.*;

public interface OrderRepository extends JpaRepository<CustomerOrder, Long> { List<CustomerOrder> findByUserIdOrderByIdDesc(Long userId);
    List<CustomerOrder> findByRestaurantIdInOrderByIdDesc(Collection<Long> ids);     @Query("select coalesce(sum(o.total), 0) from CustomerOrder o where o.status = 'DELIVERED'")
    BigDecimal revenue();
    @Query("select o.status, count(o) from CustomerOrder o group by o.status")
    List<Object[]> countByStatus();
    @Query("select o.restaurantId, sum(o.total), count(o) from CustomerOrder o where o.status = 'DELIVERED' group by o.restaurantId order by sum(o.total) desc")
    List<Object[]> revenueByRestaurant();
}
