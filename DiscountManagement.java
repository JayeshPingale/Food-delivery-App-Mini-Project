package com.foodorder.admin;

import com.foodorder.common.data.DiscountData;
import com.foodorder.common.models.Discount;

import java.util.List;

public class DiscountManagement {

    private final DiscountData discountData;

    public DiscountManagement(DiscountData discountData) {
        if (discountData == null) {
            throw new IllegalArgumentException("DiscountData instance cannot be null");
        }
        this.discountData = discountData;
    }

    public void addDiscount(Discount discount) {
        validateDiscount(discount);

        // Check if coupon code already exists
        Discount existing = discountData.getDiscountByCoupon(discount.getCouponCode());
        if (existing != null) {
            throw new IllegalArgumentException("Coupon code '" + discount.getCouponCode() + "' already exists.");
        }

        discountData.addDiscount(discount);
        System.out.println("Discount added successfully: " + discount.getCouponCode());
    }

 
    public void updateDiscount(Discount discount) {
        validateDiscount(discount);

        Discount existing = discountData.getDiscountById(discount.getDiscountId());
        if (existing == null) {
            System.out.println("Discount with ID " + discount.getDiscountId() + " does not exist.");
            return;
        }

        if (!existing.getCouponCode().equals(discount.getCouponCode())) {
            Discount byCoupon = discountData.getDiscountByCoupon(discount.getCouponCode());
            if (byCoupon != null) {
                throw new IllegalArgumentException("Coupon code '" + discount.getCouponCode() + "' already exists.");
            }
        }

        discountData.updateDiscount(discount);
        System.out.println("Discount updated successfully: " + discount.getCouponCode());
    }


    public void deleteDiscount(int discountId) {
        Discount existing = discountData.getDiscountById(discountId);
        if (existing == null) {
            System.out.println("Discount with ID " + discountId + " does not exist.");
            return;
        }

        discountData.deleteDiscount(discountId);
        System.out.println("Discount deleted successfully: " + existing.getCouponCode());
    }

 
    public List<Discount> listAllDiscounts() {
        return discountData.getAllDiscounts();
    }

 
    private void validateDiscount(Discount discount) {
        if (discount == null) {
            throw new IllegalArgumentException("Discount cannot be null.");
        }

        if (discount.getCouponCode() == null || discount.getCouponCode().trim().isEmpty()) {
            throw new IllegalArgumentException("Coupon code is required.");
        }

        double percentage = discount.getDiscountPercentage();
        if (percentage <= 0 || percentage > 100) {
            throw new IllegalArgumentException("Discount percentage must be > 0 and <= 100.");
        }

        if (discount.getMaxDiscountAmount() != null && discount.getMaxDiscountAmount() <= 0) {
            throw new IllegalArgumentException("Max discount amount must be positive if set.");
        }

        if (discount.getMinimumOrderAmount() < 0) {
            throw new IllegalArgumentException("Minimum order amount cannot be negative.");
        }

        if (discount.getUsageLimit() != null && discount.getUsageLimit() <= 0) {
            throw new IllegalArgumentException("Usage limit must be positive if set.");
        }

        if (discount.getTimesUsed() < 0) {
            throw new IllegalArgumentException("Times used cannot be negative.");
        }

        if (discount.getUsageLimit() != null && discount.getTimesUsed() > discount.getUsageLimit()) {
            throw new IllegalArgumentException("Times used cannot exceed usage limit.");
        }
    }
}
