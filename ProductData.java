package com.foodorder.common.data;

import com.foodorder.common.models.Product;

import java.util.List;

public interface ProductData {

	
	void addProduct(Product product);

	
	void updatePrice(int productId, double newPrice);

	
	void deleteProduct(int productId);

	
	Product getProductById(int productId);


	List<Product> getAllProducts();
}
