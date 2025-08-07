package com.foodorder.test;

import java.util.Scanner;

import com.foodorder.admin.AdminFacade;
import com.foodorder.common.data.*;
import com.foodorder.customer.CustomerFacade;
import com.foodorder.common.data.MySQLProductDataImpl;
import com.foodorder.common.data.MySQLDiscountDataImpl;
import com.foodorder.common.data.MySQLDeliveryPartnerDataImpl;

public class MainApp {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        ProductData productData = new MySQLProductDataImpl();
        DiscountData discountData = new MySQLDiscountDataImpl();
        DeliveryPartnerData deliveryPartnerData = new MySQLDeliveryPartnerDataImpl();

        AdminFacade adminFacade = new AdminFacade(productData, discountData, deliveryPartnerData);
        CustomerFacade customerFacade = new CustomerFacade();

        System.out.println("=== Welcome to Food Ordering Application ===");

        boolean exit = false;
        while (!exit) {
            System.out.println("\nSelect mode:");
            System.out.println("1. Admin Panel");
            System.out.println("2. Customer Panel");
            System.out.println("3. Exit");
            System.out.print("Enter your choice: ");

            String input = scanner.nextLine().trim();

            switch (input) {
                case "1":
                    adminFacade.start();
                    break;
                case "2":
                    customerFacade.showMenu();
                    break;
                case "3":
                    System.out.println("Thank you for using the Food Ordering App. Goodbye!");
                    exit = true;
                    break;
                default:
                    System.out.println("Invalid choice! Please enter 1, 2, or 3.");
            }
        }

        scanner.close();
    }
}
