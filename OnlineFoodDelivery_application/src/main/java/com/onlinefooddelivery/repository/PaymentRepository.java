package com.onlinefooddelivery.repository;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import com.onlinefooddelivery.entity.*;

public interface PaymentRepository extends JpaRepository<Payment, Long> { Optional<Payment> findByOrderId(Long orderId); }
