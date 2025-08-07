package com.foodorder.common.data;

import java.util.List;

import com.foodorder.common.models.Order;


public interface OrderData {
    int placeOrder(Order order);
    List<Order> getOrderHistory(int userId);
    Order getOrderById(int orderId);
}

