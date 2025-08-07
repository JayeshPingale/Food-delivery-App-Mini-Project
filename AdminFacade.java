package com.foodorder.admin;

import java.util.List;
import java.util.Scanner;

import com.foodorder.common.data.DeliveryPartnerData;
import com.foodorder.common.data.DiscountData;
import com.foodorder.common.data.ProductData;
import com.foodorder.common.models.DeliveryPartner;
import com.foodorder.common.models.Discount;
import com.foodorder.common.models.Product;

public class AdminFacade {

    private final AdminLogin adminLogin;
    private final ProductManagement productManagement;
    private final DiscountManagement discountManagement;
    private final DeliveryPartnerManagement deliveryPartnerManagement;

    private final Scanner scanner;

    public AdminFacade(ProductData productData, DiscountData discountData, DeliveryPartnerData deliveryPartnerData) {
        this.adminLogin = new AdminLogin();
        this.productManagement = new ProductManagement(productData);
        this.discountManagement = new DiscountManagement(discountData);
        this.deliveryPartnerManagement = new DeliveryPartnerManagement(deliveryPartnerData);
        this.scanner = new Scanner(System.in);
    }

 
    public void start() {
        System.out.println("=== Admin Panel Login ===");

        if (!adminLogin.login()) {
            System.out.println("Login failed. Exiting Admin Panel...");
            return;
        }

        System.out.println("Welcome to the Admin Panel!");

        boolean exit = false;
        while (!exit) {
            showMainMenu();
            int choice = getIntInput("Choose an option: ");

            switch (choice) {
                case 1 -> manageProducts();
                case 2 -> manageDiscounts();
                case 3 -> manageDeliveryPartners();
                case 4 -> {
                    System.out.println("Logging out...");
                    exit = true;
                }
                default -> System.out.println("Invalid option. Please try again.");
            }
        }
    }

    private void showMainMenu() {
        System.out.println("\n===== Admin Menu =====");
        System.out.println("1. Product Management");
        System.out.println("2. Discount Management");
        System.out.println("3. Delivery Partner Management");
        System.out.println("4. Logout");
    }

    // --- Product Management Menu ---
    private void manageProducts() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Product Management ---");
            System.out.println("1. Add Product");
            System.out.println("2. Update Product Price");
            System.out.println("3. Delete Product");
            System.out.println("4. List All Products");
            System.out.println("5. Back to Main Menu");
            int choice = getIntInput("Enter choice: ");

            switch (choice) {
                case 1 -> addProductFlow();
                case 2 -> updateProductPriceFlow();
                case 3 -> deleteProductFlow();
                case 4 -> listProductsFlow();
                case 5 -> back = true;
                default -> System.out.println("Invalid option. Try again.");
            }
        }
    }

    private void addProductFlow() {
        String name;
        while (true) {
            System.out.print("Product Name: ");
            name = scanner.nextLine();
            if (name == null || name.trim().isEmpty()) {
                System.out.println("Product name cannot be empty!");
                continue;
            }
            if (!name.matches("[a-zA-Z\\s]+")) {
                System.out.println("Invalid Product Name! Name must contain only alphabets and spaces.");
                continue;
            }
            break;
        }

        double price;
        while (true) {
            System.out.print("Product Price: ");
            String input = scanner.nextLine();
            try {
                price = Double.parseDouble(input);
                if (price <= 0) {
                    System.out.println("Price must be greater than zero!");
                    continue;
                }
                break;
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a valid number.");
            }
        }

        String category;
        while (true) {
            System.out.print("Category (veg/nonveg): ");
            category = scanner.nextLine().trim();
            if (!(category.equalsIgnoreCase("veg") || category.equalsIgnoreCase("nonveg"))) {
                System.out.println("Category must be 'veg' or 'nonveg'.");
                continue;
            }
            break;
        }

        // Now create the product and add it
        try {
            Product p = new Product();
            p.setName(name);
            p.setPrice(price);
            p.setCategory(category);
            productManagement.addProduct(p); // yeh business validation bhi karega
        } catch (IllegalArgumentException e) {
            System.out.println("Could not add product: " + e.getMessage());
        }
    }


    private void updateProductPriceFlow() {
        int productId;
        while (true) {
            productId = getIntInput("Product ID to update: ");
            // Product existence check using method in ProductManagement
            if (!productManagement.isProductExists(productId)) {
                System.out.println("Product ID " + productId + " does not exist. Please re-enter a valid ID.");
                continue;  // Fir se prompt priksha ke liye
            }
            break;  // Valid productId mil gaya, exit loop
        }

        double newPrice;
        while (true) {
            newPrice = getDoubleInput("New Price: ");
            if (newPrice <= 0) {
                System.out.println("Price must be greater than zero. Please re-enter.");
                continue;
            }
            break;
        }

        try {
            productManagement.updateProductPrice(productId, newPrice);
            System.out.println("Product price updated successfully.");
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }



    private void deleteProductFlow() {
        int productId = getIntInput("Product ID to delete: ");
        productManagement.deleteProduct(productId);
    }

    private void listProductsFlow() {
        List<Product> products = productManagement.listAllProducts();
        System.out.println("\n--- Product List ---");
        if (products.isEmpty()) {
            System.out.println("No products found.");
        } else {
            for (Product p : products) {
                System.out.printf("ID: %d | Name: %s | Price: %.2f | Category: %s\n",
                        p.getProductId(), p.getName(), p.getPrice(), p.getCategory());
            }
        }
    }

    // --- Discount Management Menu ---
    private void manageDiscounts() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Discount Management ---");
            System.out.println("1. Add Discount");
            System.out.println("2. Update Discount");
            System.out.println("3. Delete Discount");
            System.out.println("4. List All Discounts");
            System.out.println("5. Back to Main Menu");
            int choice = getIntInput("Enter choice: ");

            switch (choice) {
                case 1 -> addDiscountFlow();
                case 2 -> updateDiscountFlow();
                case 3 -> deleteDiscountFlow();
                case 4 -> listDiscountsFlow();
                case 5 -> back = true;
                default -> System.out.println("Invalid option. Try again.");
            }
        }
    }

    private void addDiscountFlow() throws NumberFormatException {
        try {
            System.out.print("Coupon Code (uppercase letters/digits only): ");
            String couponCode = scanner.nextLine();

            double discountPerc = getDoubleInput("Discount Percentage (0 < x <= 100): ");

            System.out.print("Max Discount Amount (press Enter for no limit): ");
            String maxDiscStr = scanner.nextLine();
            Double maxDiscount = maxDiscStr.isBlank() ? null : Double.parseDouble(maxDiscStr);

            double minOrder = getDoubleInput("Minimum Order Amount (>= 0): ");

            System.out.print("Usage Limit (press Enter for no limit): ");
            String usageLimitStr = scanner.nextLine();
            Integer usageLimit = usageLimitStr.isBlank() ? null : Integer.parseInt(usageLimitStr);

            Discount discount = new Discount();
            discount.setCouponCode(couponCode);
            discount.setDiscountPercentage(discountPerc);
            discount.setMaxDiscountAmount(maxDiscount);
            discount.setMinimumOrderAmount(minOrder);
            discount.setUsageLimit(usageLimit);
            discount.setTimesUsed(0);

            discountManagement.addDiscount(discount);
            System.out.println("Discount added.");

        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void updateDiscountFlow() throws NumberFormatException {
        try {
            int discountId = getIntInput("Discount ID to update: ");

            System.out.print("New Coupon Code: ");
            String couponCode = scanner.nextLine();

            double discountPerc = getDoubleInput("New Discount Percentage (0 < x <= 100): ");

            System.out.print("Max Discount Amount (Enter blank for no change): ");
            String maxDiscStr = scanner.nextLine();

            Double maxDiscount = null;
            if (!maxDiscStr.isBlank()) maxDiscount = Double.parseDouble(maxDiscStr);

            double minOrder = getDoubleInput("Minimum Order Amount (>= 0): ");

            System.out.print("Usage Limit (Enter blank for no change): ");
            String usageLimitStr = scanner.nextLine();
            Integer usageLimit = usageLimitStr.isBlank() ? null : Integer.parseInt(usageLimitStr);

            int timesUsed = getIntInput("Times Used: ");

            Discount discount = new Discount();
            discount.setDiscountId(discountId);
            discount.setCouponCode(couponCode);
            discount.setDiscountPercentage(discountPerc);
            discount.setMaxDiscountAmount(maxDiscount);
            discount.setMinimumOrderAmount(minOrder);
            discount.setUsageLimit(usageLimit);
            discount.setTimesUsed(timesUsed);

            discountManagement.updateDiscount(discount);
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void deleteDiscountFlow() {
        int discountId = getIntInput("Discount ID to delete: ");
        discountManagement.deleteDiscount(discountId);
    }

    private void listDiscountsFlow() {
        List<Discount> discounts = discountManagement.listAllDiscounts();
        System.out.println("\n--- Discounts List ---");
        if (discounts.isEmpty()) {
            System.out.println("No discounts found.");
        } else {
            for (Discount d : discounts) {
                System.out.printf("ID: %d | Coupon: %s | Discount: %.2f%% | Max: %s | Min Order: %.2f | Usage Limit: %s | Times Used: %d\n",
                        d.getDiscountId(),
                        d.getCouponCode(),
                        d.getDiscountPercentage(),
                        (d.getMaxDiscountAmount() == null ? "No limit" : "₹" + d.getMaxDiscountAmount()),
                        d.getMinimumOrderAmount(),
                        (d.getUsageLimit() == null ? "No limit" : d.getUsageLimit()),
                        d.getTimesUsed());
            }
        }
    }

    // --- Delivery Partner Management Menu ---
    private void manageDeliveryPartners() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Delivery Partner Management ---");
            System.out.println("1. Add Delivery Partner");
            System.out.println("2. Update Delivery Partner");
            System.out.println("3. Delete Delivery Partner");
            System.out.println("4. List All Delivery Partners");
            System.out.println("5. Back to Main Menu");
            int choice = getIntInput("Enter choice: ");

            switch (choice) {
                case 1 -> addDeliveryPartnerFlow();
                case 2 -> updateDeliveryPartnerFlow();
                case 3 -> deleteDeliveryPartnerFlow();
                case 4 -> listDeliveryPartnersFlow();
                case 5 -> back = true;
                default -> System.out.println("Invalid option. Try again.");
            }
        }
    }

    private void addDeliveryPartnerFlow() {
        try {
            System.out.print("Delivery Partner Name: ");
            String name = scanner.nextLine();

            int totalDeliveries = getIntInput("Total Deliveries (>=0): ");
            double rating = getDoubleInput("Rating (0.0 to 5.0): ");

            DeliveryPartner partner = new DeliveryPartner();
            partner.setName(name);
            partner.setTotalDeliveries(totalDeliveries);
            partner.setRating(rating);

            deliveryPartnerManagement.addDeliveryPartner(partner);
            System.out.println("Delivery partner added.");

        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void updateDeliveryPartnerFlow() {
        try {
            int partnerId = getIntInput("Delivery Partner ID to update: ");
            System.out.print("New Name: ");
            String name = scanner.nextLine();

            int totalDeliveries = getIntInput("Total Deliveries (>=0): ");
            double rating = getDoubleInput("Rating (0.0 to 5.0): ");

            DeliveryPartner partner = new DeliveryPartner();
            partner.setPartnerId(partnerId);
            partner.setName(name);
            partner.setTotalDeliveries(totalDeliveries);
            partner.setRating(rating);

            deliveryPartnerManagement.updateDeliveryPartner(partner);
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void deleteDeliveryPartnerFlow() {
        int partnerId = getIntInput("Delivery Partner ID to delete: ");
        deliveryPartnerManagement.deleteDeliveryPartner(partnerId);
    }

    private void listDeliveryPartnersFlow() {
        List<DeliveryPartner> partners = deliveryPartnerManagement.listAllDeliveryPartners();
        System.out.println("\n--- Delivery Partners List ---");
        if (partners.isEmpty()) {
            System.out.println("No delivery partners found.");
        } else {
            for (DeliveryPartner p : partners) {
                System.out.printf("ID: %d | Name: %s | Total Deliveries: %d | Rating: %.2f\n",
                        p.getPartnerId(), p.getName(), p.getTotalDeliveries(), p.getRating());
            }
        }
    }

    // --- Helper input methods ---
    private int getIntInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine();
            try {
                int val = Integer.parseInt(input);
                if (val < 0) {
                    System.out.println("Please enter a non-negative integer.");
                    continue;
                }
                return val;
            } catch (NumberFormatException e) {
                System.out.println("Invalid integer input. Try again.");
            }
        }
    }

    private double getDoubleInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine();
            try {
                double val = Double.parseDouble(input);
                if (val < 0) {
                    System.out.println("Please enter a non-negative number.");
                    continue;
                }
                return val;
            } catch (NumberFormatException e) {
                System.out.println("Invalid number input. Try again.");
            }
        }
    }
}
