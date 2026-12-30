package com.vanthanh.orderinventory.entity;

// Relative 1-1 with Product
import java.time.LocalDateTime;
import jakarta.persistence.*;
import lombok.*;

//week 2: Index(to ensure the database locks only a single row instead of the entire table) + Locking
@Entity
@Table(name = "inventory", indexes = {
		@Index(name = "idx_inventory_product_id", columnList = "product_id", unique = true)
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Inventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @OneToOne
    @JoinColumn(name = "product_id", nullable = false, unique = true)
    private Product product;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false)
    private LocalDateTime updatedAt;
}