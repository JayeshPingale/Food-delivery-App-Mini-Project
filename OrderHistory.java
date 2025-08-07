package com.foodorder.customer;

import com.foodorder.common.models.Order;
import com.foodorder.common.data.MySQLOrderDataImpl;
import com.foodorder.common.data.OrderData;

import java.util.List;

public class OrderHistory {

    private OrderData orderData;

    public OrderHistory() {
        this.orderData = new MySQLOrderDataImpl();
    }

    public void showOrderHistory(int userId) {
        if (userId <= 0) {
            System.out.println("Please log in to view your order history.");
            return;
        }

        List<Order> orders = orderData.getOrderHistory(userId);
        System.out.println("\n=== Your Order History ===");
        if (orders == null || orders.isEmpty()) {
            System.out.println("No orders found.");
        } else {
            for (Order order : orders) {
                System.out.println("Order ID: " + order.getOrderId()
                        + " | Amount: " + order.getTotalAmount()
                        + " | Status: " + order.getOrderStatus()
                        + " | Date: " + order.getOrderDate());
            }
        }
    }
}
