package com.foodorder.customer;

import com.foodorder.common.models.User;
import java.util.Scanner;

public class CustomerFacade {
    private UserRegistration reg;
    private UserLogin login;
    private CartManagement cartMgmt;
    private OrderHistory history;
    private InvoicePrinter invoice;
    private Checkout checkout;

    public CustomerFacade() {
        this.reg = new UserRegistration();
        this.login = new UserLogin();
        this.cartMgmt = new CartManagement();
        this.history = new OrderHistory();
        this.invoice = new InvoicePrinter();
        this.checkout = new Checkout();
    }

    public void showMenu() {
        Scanner sc = new Scanner(System.in);
        User currentUser = null;
        boolean exit = false;

        while (!exit) {
            System.out.println("\n===== Welcome to Food Ordering App =====");
            if (currentUser == null) {
                System.out.println("1. Register");
                System.out.println("2. Login");
                System.out.println("3. Exit");
                System.out.print("Select option: ");
                String input = sc.nextLine().trim();

                switch (input) {
                    case "1":
                        reg.register();
                        break;
                    case "2":
                        currentUser = login.login();
                        if (currentUser == null) {
                            System.out.println("Login failed. Please try again.");
                        }
                        break;
                    case "3":
                        System.out.println("Thank you for using the Food Ordering App. Goodbye!");
                        exit = true;
                        break;
                    default:
                        System.out.println("Invalid option. Please try again.");
                }
            } else { // user logged in
                System.out.println("3. Cart Management");
                System.out.println("4. Checkout (Place Order)");
                System.out.println("5. Order History");
                System.out.println("7. Logout");
                System.out.print("Select option: ");
                String input = sc.nextLine().trim();

                switch (input) {
                    case "3":
                        cartMgmt.showCartMenu(currentUser.getUserId());
                        break;
                    case "4":
                        checkout.checkout(currentUser.getUserId());
                        break;
                    case "5":
                        history.showOrderHistory(currentUser.getUserId());
                        break;
                    case "6":
                        System.out.print("Enter order ID to print invoice: ");
                        int orderId = Integer.parseInt(sc.nextLine().trim());
                        invoice.printInvoice(orderId, currentUser.getUserId());
                        break;
                    case "7":
                        System.out.println("Logging out...");
                        currentUser = null;
                        break;
                    default:
                        System.out.println("Invalid option. Please try again.");
                }
            }
        }
    }
}
