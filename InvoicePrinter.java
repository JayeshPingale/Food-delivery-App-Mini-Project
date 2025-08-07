package com.foodorder.customer;

import com.foodorder.common.models.Order;
import com.foodorder.common.data.MySQLOrderDataImpl;
import com.foodorder.common.data.OrderData;

public class InvoicePrinter {

    private OrderData orderData;

    public InvoicePrinter() {
        this.orderData = new MySQLOrderDataImpl();
    }

    public void printInvoice(int orderId, int userId) {
        if (userId <= 0) {
            System.out.println("Please log in to view invoices.");
            return;
        }
        if (orderId <= 0) {
            System.out.println("Invalid order ID.");
            return;
        }
        try {
            Order order = orderData.getOrderById(orderId);
            if (order == null) {
                System.out.println("Order not found!");
                return;
            }
            if (order.getUserId() != userId) {
                System.out.println("You are not authorized to view this invoice.");
                return;
            }
            System.out.println("\n=== Invoice ===");
            System.out.println("Order ID: " + order.getOrderId());
            System.out.println("Order Date: " + order.getOrderDate());
            System.out.println("User ID: " + order.getUserId());
            System.out.printf("Total Amount: ₹%.2f\n", order.getTotalAmount());
            System.out.printf("Discount: ₹%.2f\n", order.getDiscountApplied());
            System.out.println("Payment Mode: " + order.getPaymentMode());
            System.out.println("Order Status: " + order.getOrderStatus());
            // TODO: If you want to show order items, fetch from DB and print here
        } catch (Exception e) {
            System.out.println("Failed to fetch or print invoice: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
