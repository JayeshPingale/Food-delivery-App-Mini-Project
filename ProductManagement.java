package com.foodorder.admin;

import com.foodorder.common.data.ProductData;
import com.foodorder.common.models.Product;

import java.util.List;
import java.util.stream.Collectors;

public class ProductManagement {

    private final ProductData productData;   

    public ProductManagement(ProductData productData) {
        if (productData == null) {
            throw new IllegalArgumentException("ProductData instance cannot be null");
        }
        this.productData = productData;
    }

   
    public void addProduct(Product product) {
        // Null check
        if (product == null) {
            throw new IllegalArgumentException("Product cannot be null");
        }
        // Product Name validation
        if (product.getName() == null || product.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Product name is required and cannot be empty.");
        }
        if (!product.getName().matches("[a-zA-Z0-9\\s]+")) { // letters, numbers, space allowed
            throw new IllegalArgumentException("Product name contains invalid characters. Only letters, numbers, and spaces are allowed.");
        }
        // Price validation
        if (product.getPrice() <= 0) {
            throw new IllegalArgumentException("Product price must be greater than zero.");
        }
        // Category validation
        String cat = product.getCategory();
        if (cat == null || !(cat.equalsIgnoreCase("veg") || cat.equalsIgnoreCase("nonveg"))) {
            throw new IllegalArgumentException("Product category must be either 'veg' or 'nonveg'.");
        }
        // Any further validations if needed...

        // If all good, now call to actual data layer
        productData.addProduct(product);
        System.out.println("Product added successfully: " + product.getName());
    }

    public boolean isProductExists(int productId) {
        return productData.getProductById(productId) != null;
    }
  
    public void updateProductPrice(int productId, double newPrice) {
        if (productId <= 0) {
            throw new IllegalArgumentException("Product ID must be positive.");
        }
        if (newPrice <= 0) {
            throw new IllegalArgumentException("New price must be greater than zero.");
        }

        Product existingProduct = productData.getProductById(productId);
        if (existingProduct == null) {
            System.out.println("Product with ID " + productId + " not found.");
            return;
        }

        productData.updatePrice(productId, newPrice);
        System.out.println("Price updated successfully for product: " + existingProduct.getName());
    }

    
    public void deleteProduct(int productId) {
        if (productId <= 0) {
            throw new IllegalArgumentException("Product ID must be positive.");
        }

        Product existingProduct = productData.getProductById(productId);
        if (existingProduct == null) {
            System.out.println("Product with ID " + productId + " not found.");
            return;
        }

        productData.deleteProduct(productId);
        System.out.println("Product '" + existingProduct.getName() + "' deleted successfully (soft delete).");
    }

  
    public List<Product> listAllProducts() {
        return productData.getAllProducts();
    }

    public List<Product> listProductsByCategory(String category) {
        if (category == null || !(category.equalsIgnoreCase("veg") || category.equalsIgnoreCase("nonveg"))) {
            throw new IllegalArgumentException("Category must be 'veg' or 'nonveg'.");
        }
        List<Product> allProducts = productData.getAllProducts();
        return allProducts.stream()
                .filter(p -> p.getCategory().equalsIgnoreCase(category))
                .collect(Collectors.toList());
    }

}
