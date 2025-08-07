package com.foodorder.common.data;

import com.foodorder.common.models.Discount;

import java.util.List;

public interface DiscountData {

	void addDiscount(Discount discount);

	void updateDiscount(Discount discount);

	void deleteDiscount(int discountId);

	Discount getDiscountByCoupon(String couponCode);

	Discount getDiscountById(int discountId);

	List<Discount> getAllDiscounts();
}
