package com.foodorder.customer;

import com.foodorder.common.models.CartItem;
import com.foodorder.common.models.Product;
import com.foodorder.common.models.Order;
import com.foodorder.common.models.Discount;
import com.foodorder.common.data.*;
import java.util.*;

public class Checkout {
    private final CartData cartData = new MySQLCartDataImpl();
    private final ProductData productData = new MySQLProductDataImpl();
    private final DiscountData discountData = new MySQLDiscountDataImpl();
    private final OrderData orderData = new MySQLOrderDataImpl();
    private final Scanner sc = new Scanner(System.in);

    public void checkout(int userId) {
        if (userId <= 0) {
            System.out.println("Invalid user. Please log in again.");
            return;
        }

        List<CartItem> cartItems = cartData.getCartItems(userId);
        if (cartItems.isEmpty()) {
            System.out.println("Your cart is empty. Add items before checkout!");
            return;
        }

        // 1. Show order summary
        double total = 0.0;
        System.out.println("\n==== Order Summary ====");
        System.out.printf("%-20s %-8s %-10s %-10s\n", "Product", "Qty", "Unit Price", "Total");
        for (CartItem item : cartItems) {
            Product product = productData.getProductById(item.getProductId());
            if (product == null || product.isDeleted()) {
                System.out.printf("[ERROR] Product ID %d (in cart) does not exist or is no longer available. Please remove it from cart.\n", item.getProductId());
                return;
            }
            double itemTotal = product.getPrice() * item.getQuantity();
            total += itemTotal;
            System.out.printf("%-20s %-8d %-10.2f %-10.2f\n",
                product.getName(), item.getQuantity(), product.getPrice(), itemTotal);
        }
        if (total == 0.0) {
            System.out.println("Cart total is zero! Cannot place empty order.");
            return;
        }
        System.out.printf("Order Total: ₹%.2f\n", total);

        // 2. Coupon/discount logic
        double discountAmount = 0.0;
        Discount appliedDiscount = null;
        System.out.print("Do you have a coupon code? (yes/no): ");
        String couponResponse = sc.nextLine().trim();
        if (couponResponse.equalsIgnoreCase("yes")) {
            System.out.print("Enter Coupon Code: ");
            String code = sc.nextLine().trim();
            Discount discount = discountData.getDiscountByCoupon(code);
            if (discount != null && total >= discount.getMinimumOrderAmount()) {
                discountAmount = (total * discount.getDiscountPercentage() / 100.0);
                if (discount.getMaxDiscountAmount() != null && discountAmount > discount.getMaxDiscountAmount()) {
                    discountAmount = discount.getMaxDiscountAmount();
                }
                System.out.printf("Coupon '%s' applied. Discount: ₹%.2f\n", code, discountAmount);
                appliedDiscount = discount;
            } else {
                System.out.println("Invalid coupon or minimum order amount not met.");
            }
        }

        // 3. Show final amount to pay
        double finalAmount = total - discountAmount;
        if (finalAmount < 0) finalAmount = 0;
        System.out.printf("You have to pay: ₹%.2f\n", finalAmount);

        // 4. Ask for payment mode
        String paymentMode;
        while (true) {
            System.out.print("Enter Payment Mode (cash/card/upi): ");
            paymentMode = sc.nextLine().trim().toLowerCase();
            if (paymentMode.matches("cash|card|upi")) break;
            System.out.println("Invalid mode! Try again.");
        }

        // 5. Assign delivery partner (for now 1)
        int deliveryPartnerId = 1;

        // 6. Confirm order
        System.out.print("Confirm order? (yes/no): ");
        String confirmation = sc.nextLine().trim();
        if (!confirmation.equalsIgnoreCase("yes")) {
            System.out.println("Order cancelled.");
            return;
        }

        // 7. Place order in DB
        Order order = new Order();
        order.setUserId(userId);
        order.setTotalAmount(finalAmount);
        order.setDiscountApplied(discountAmount);
        order.setPaymentMode(paymentMode);
        order.setDeliveryPartnerId(deliveryPartnerId);
        order.setOrderStatus("PLACED");
        order.setOrderDate(new java.sql.Timestamp(System.currentTimeMillis()));

        int orderId = orderData.placeOrder(order);

        if (orderId > 0) {
            System.out.println("Order placed! Your Order ID: " + orderId);
            cartData.clearCart(userId);
            // Directly generate & display invoice after order
            InvoicePrinter invoice = new InvoicePrinter();
            invoice.printInvoice(orderId, userId);
        } else {
            System.out.println("Order placement failed. Please try again.");
        }
    }
}
