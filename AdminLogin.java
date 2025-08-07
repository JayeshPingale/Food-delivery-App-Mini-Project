package com.foodorder.admin;

import java.util.Scanner;

public class AdminLogin {

    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "admin@123";

    private static final int MAX_ATTEMPTS = 3;

    public boolean isValidUsername(String username) {
        return username != null && username.matches("[a-zA-Z]+");
    }

    public boolean isValidPassword(String password) {
        return password != null && !password.trim().isEmpty();
    }

    public boolean login() {
        Scanner scanner = new Scanner(System.in);

        int attempts = 0;

        while (attempts < MAX_ATTEMPTS) {
            System.out.print("Enter Admin Username : ");
            String username = scanner.nextLine();

            if (!isValidUsername(username)) {
                System.out.println("Invalid Username! Username must contain alphabets only and cannot be empty.");
                continue;  
            }

            System.out.print("Enter Admin Password: ");
            String password = scanner.nextLine();

            if (!isValidPassword(password)) {
                System.out.println("Invalid Password! Password cannot be empty.");
                continue;  
            }

            if (ADMIN_USERNAME.equalsIgnoreCase(username) && ADMIN_PASSWORD.equals(password)) {
                System.out.println("Login Successful! Welcome Admin.");
                return true;
            } else {
                attempts++;
                System.out.println("Incorrect credentials. Attempts remaining: " + (MAX_ATTEMPTS - attempts));
            }
        }

        System.out.println("Max login attempts reached. Access denied.");
        return false;
    }
}
