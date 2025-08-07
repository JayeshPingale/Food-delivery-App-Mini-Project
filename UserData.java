package com.foodorder.common.data;

import com.foodorder.common.models.User;

public interface UserData {
    boolean registerUser(User user);
    User loginUser(String phone, String passwordHash);
    User getUserById(int userId);
    boolean isEmailOrPhoneTaken(String email, String phone);
    User getUserByPhone(String phone);

}


