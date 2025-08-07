package com.foodorder.customer;

import com.foodorder.common.data.CartData;
import com.foodorder.common.data.MySQLCartDataImpl;
import com.foodorder.common.data.ProductData;
import com.foodorder.common.data.MySQLProductDataImpl;
import com.foodorder.common.models.CartItem;
import com.foodorder.common.models.Product;

import java.util.List;
import java.util.Scanner;

public class CartManagement {

    private CartData cartData;
    private ProductData productData;

    public CartManagement() {
        this.cartData = new MySQLCartDataImpl();
        this.productData = new MySQLProductDataImpl();
    }

    public void showCartMenu(int userId) {
        if (userId <= 0) {
            System.out.println("Invalid user session! Please log in first.");
            return;
        }
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("\n----- Cart Menu -----");
            System.out.println("1. Add to Cart");
            System.out.println("2. View Cart");
            System.out.println("3. Remove Item from Cart");
            System.out.println("4. Clear Cart");
            System.out.println("5. Back to Main Menu");
            System.out.print("Enter choice: ");
            String input = sc.nextLine().trim();
            int ch;
            try {
                ch = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid choice! Try again.");
                continue;
            }
            if (ch == 1) {
                showProductMenu();
                System.out.print("Product ID: ");
                int pId = readInt(sc);
                // Product existence check
             // Product existence check
                Product p = productData.getProductById(pId);
                if (p == null || p.isDeleted()) {
                    System.out.println("Product ID " + pId + " does not exist or is unavailable. Please select from available menu.");
                    continue;
                }

                System.out.print("Quantity: ");
                int qty = readInt(sc);
                if (cartData.addToCart(userId, pId, qty)) {
                    System.out.println("Item added to cart!");
                } else {
                    System.out.println("Add to cart failed. Please try again.");
                }
            } else if (ch == 2) {
                List<CartItem> items = cartData.getCartItems(userId);
                if (items.isEmpty()) {
                    System.out.println("Cart is empty.");
                } else {
                    System.out.println("\nYour Cart:");
                    System.out.printf("%-5s %-10s %-20s %-8s %-20s%n", "ID", "ProductID", "Product Name", "Qty", "Added At");
                    for (CartItem item : items) {
                        Product prod = productData.getProductById(item.getProductId());
                        String prodName = (prod != null) ? prod.getName() : "N/A";
                        System.out.printf("%-5d %-10d %-20s %-8d %-20s%n",
                            item.getCartItemId(),
                            item.getProductId(),
                            prodName,
                            item.getQuantity(),
                            item.getAddedAt());
                    }
                }
            } else if (ch == 3) {
                List<CartItem> items = cartData.getCartItems(userId);
                if (items.isEmpty()) {
                    System.out.println("Cart is empty. Nothing to remove.");
                    continue;
                }
                System.out.print("Enter Cart Item ID to remove: ");
                int cartItemId = readInt(sc);
                boolean found = false;
                for (CartItem ci : items) {
                    if (ci.getCartItemId() == cartItemId) {
                        found = true; break;
                    }
                }
                if (!found) {
                    System.out.println("Invalid Cart Item ID. Please select from your current cart.");
                    continue;
                }
                if (cartData.removeFromCart(cartItemId)) {
                    System.out.println("Item removed.");
                } else {
                    System.out.println("Remove failed.");
                }
            } else if (ch == 4) {
                List<CartItem> items = cartData.getCartItems(userId);
                if (items.isEmpty()) {
                    System.out.println("Cart is already empty.");
                } else if (cartData.clearCart(userId)) {
                    System.out.println("Cart cleared.");
                } else {
                    System.out.println("Cart clear failed.");
                }
            } else if (ch == 5) {
                break;
            } else {
                System.out.println("Invalid choice!");
            }
        }
    }

    // Show current menu for users
    private void showProductMenu() {
        System.out.println("\n===== MENU =====");
        List<Product> products = productData.getAllProducts();
        if (products.isEmpty()) {
            System.out.println("No products available.");
            return;
        }
        System.out.printf("%-5s %-20s %-10s %-10s\n", "ID", "Name", "Price", "Category");
        for (Product p : products) {
            System.out.printf("%-5d %-20s %-10.2f %-10s\n",
                    p.getProductId(), p.getName(), p.getPrice(), p.getCategory());
        }
    }

    // Safe int input helper
    private int readInt(Scanner sc) {
        while (true) {
            String inp = sc.nextLine().trim();
            try {
                int value = Integer.parseInt(inp);
                if (value <= 0) throw new NumberFormatException();
                return value;
            } catch (NumberFormatException e) {
                System.out.print("Please enter a valid positive integer: ");
            }
        }
    }
}
