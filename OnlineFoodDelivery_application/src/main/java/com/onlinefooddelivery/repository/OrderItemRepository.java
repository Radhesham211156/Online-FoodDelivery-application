package com.onlinefooddelivery.repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import com.onlinefooddelivery.entity.*;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> { List<OrderItem> findByOrderId(Long orderId);     @Query("select i.itemName, sum(i.quantity), sum(i.unitPrice * i.quantity) from OrderItem i, CustomerOrder o where i.orderId = o.id and o.status = 'DELIVERED' and o.restaurantId in :ids group by i.itemName order by sum(i.quantity) desc")
    List<Object[]> topDishes(@Param("ids") Collection<Long> ids);
}
