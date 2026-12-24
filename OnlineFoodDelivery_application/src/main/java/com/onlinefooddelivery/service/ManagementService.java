package com.onlinefooddelivery.service;
import java.util.*;
import com.onlinefooddelivery.dto.AdminUserView;
import com.onlinefooddelivery.entity.CustomerOrder;

public interface ManagementService {
    List<AdminUserView> users();
    void setEnabled(Long userId, boolean enabled);
    List<CustomerOrder> allOrders();
    Map<String, Object> stats();
    Map<String, Object> ownerReport(String email);
}
