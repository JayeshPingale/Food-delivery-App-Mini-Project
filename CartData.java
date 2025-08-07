package com.foodorder.common.data;

import com.foodorder.common.models.CartItem;
import java.util.List;

public interface CartData {
    boolean addToCart(int userId, int productId, int quantity);
    List<CartItem> getCartItems(int userId);
    boolean removeFromCart(int cartItemId);
    boolean clearCart(int userId);
}

