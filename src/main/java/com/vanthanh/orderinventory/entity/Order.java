package com.vanthanh.orderinventory.entity;

// Relative N-1 with User
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.vanthanh.orderinventory.entity.OrderStatus;
import jakarta.persistence.*;
import lombok.*;

//week 2: Index(to ensure the database locks only a single row instead of the entire table) + Locking
@Entity
@Table(name = "orders", indexes = {
		@Index(name = "idx_orders_user_id", columnList = "user_id"),
	    @Index(name = "idx_orders_status", columnList = "status"),
	 // Composite index optimized for queries: finding orders by user and filtering by status
	    @Index(name = "idx_orders_user_status", columnList = "user_id, status")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private double totalAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;
    
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();
}