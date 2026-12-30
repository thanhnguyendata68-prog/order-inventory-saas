package com.vanthanh.orderinventory.respository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.vanthanh.orderinventory.entity.Inventory;

import jakarta.persistence.LockModeType;

// Control inventory table - look up and update the quantity of stock up base on product_id
public interface InventoryRepository extends JpaRepository<Inventory, Long> {
	
	// High rate of contention during flash sales or when many users purchase simultaneously
	
	// Standard read function (without @Lock)
    Optional<Inventory> findByProductId(Long productId);

 // Locking function for updating inventory (with @Lock)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT i FROM Inventory i WHERE i.product.id = :productId")
    Optional<Inventory> findByProductIdForUpdate(@Param("productId") Long productId);
}

