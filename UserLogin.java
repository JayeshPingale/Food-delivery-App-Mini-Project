package com.foodorder.customer;

import java.util.Scanner;

import com.foodorder.common.data.MySQLUserDataImpl;
import com.foodorder.common.data.UserData;
import com.foodorder.common.models.User;
import com.foodorder.utils.PasswordHasher;

public class UserLogin {

    private UserData userData;

    public UserLogin() {
        this.userData = new MySQLUserDataImpl();
    }

    public User login() {
        Scanner sc = new Scanner(System.in);
        System.out.println("\n=== User Login ===");

     String phone;
     while (true) {
         System.out.print("Enter Phone: ");
         phone = sc.nextLine().trim();
         if (!phone.matches("\\d{10}")) {
             System.out.println("Invalid phone! Enter 10 digit number.");
         } else {
             break; 
         }
     }

     String password;
     while (true) {
         System.out.print("Enter Password: ");
         password = sc.nextLine().trim();
         if (password.length() < 6) {
             System.out.println("Password must be at least 6 characters.");
         } else {
             break; 
         }
     }


        User user = userData.getUserByPhone(phone); 

        if (user != null && PasswordHasher.verifyPassword(password, user.getPasswordHash())) {
            System.out.println("Login successful! Welcome, " + user.getName());
            return user;
        } else {
            System.out.println("Login failed! Invalid phone or password.");
            return null;
        }
    }

}
