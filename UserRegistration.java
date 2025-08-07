package com.foodorder.customer;

import com.foodorder.common.models.User;
import com.foodorder.common.data.MySQLUserDataImpl;
import com.foodorder.common.data.UserData;
import com.foodorder.utils.PasswordHasher;

import java.util.Scanner;

public class UserRegistration {

    private UserData userData;

    public UserRegistration() {
        this.userData = new MySQLUserDataImpl();
    }

    public void register() {
        Scanner sc = new Scanner(System.in);

        System.out.println("\n=== User Registration ===");

        String name, phone, email, password;
        // Name validation
        while (true) {
            System.out.print("Enter Name: ");
            name = sc.nextLine().trim();
            if (!name.isEmpty() && name.matches("[a-zA-Z\\s]+")) break;
            System.out.println("Invalid name! Only alphabets and spaces allowed.");
        }

        // Phone validation
        while (true) {
            System.out.print("Enter Phone: ");
            phone = sc.nextLine().trim();
            if (phone.matches("\\d{10}")) break;
            System.out.println("Invalid phone! Enter 10 digit number.");
        }

        // Email validation
        while (true) {
            System.out.print("Enter Email: ");
            email = sc.nextLine().trim();
            if (email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) break;
            System.out.println("Invalid email format!");
        }

        // Password validation
        while (true) {
            System.out.print("Enter Password: ");
            password = sc.nextLine().trim();
            if (password.length() >= 6) break;
            System.out.println("Password must be at least 6 characters.");
        }

        // Uniqueness check
        if (userData.isEmailOrPhoneTaken(email, phone)) {
            System.out.println("Registration failed! Email or phone already registered.");
            return;
        }

        User user = new User();
        user.setName(name);
        user.setPhone(phone);
        user.setEmail(email);
        user.setPasswordHash(PasswordHasher.hashPassword(password));

        boolean success = userData.registerUser(user);

        if (success) {
            System.out.println("Registration successful! You may now login.");
        } else {
            System.out.println("Registration failed! Unknown error.");
        }
    }
}
