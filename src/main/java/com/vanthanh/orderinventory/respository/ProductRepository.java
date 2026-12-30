package com.vanthanh.orderinventory.respository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vanthanh.orderinventory.entity.Product;

// Control products table - add/edit/del product, get the item lists or sort category
public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByCategory(String category);
    List<Product> findByNameContainingIgnoreCase(String keyword);
}