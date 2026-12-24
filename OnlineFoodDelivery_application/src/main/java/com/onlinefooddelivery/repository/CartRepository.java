package com.onlinefooddelivery.repository;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import com.onlinefooddelivery.entity.*;

public interface CartRepository extends JpaRepository<Cart, Long> { Optional<Cart> findByUserId(Long userId); }
