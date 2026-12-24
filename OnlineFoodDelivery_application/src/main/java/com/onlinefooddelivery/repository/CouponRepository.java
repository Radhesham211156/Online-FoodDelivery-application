package com.onlinefooddelivery.repository;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import com.onlinefooddelivery.entity.*;

public interface CouponRepository extends JpaRepository<Coupon, Long> { Optional<Coupon> findByCode(String code); }
