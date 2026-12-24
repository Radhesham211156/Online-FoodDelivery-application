package com.onlinefooddelivery.repository;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import com.onlinefooddelivery.entity.*;

public interface AddressRepository extends JpaRepository<Address, Long> { List<Address> findByUserId(Long userId); }
