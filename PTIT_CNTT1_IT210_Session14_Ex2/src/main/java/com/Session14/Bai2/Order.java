package com.Session14.Bai2;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "orders")
@Data
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String status; // PENDING, PAID, CANCELLED

    private Long productId; // ID sản phẩm liên kết

    private int quantity; // Số lượng mua
}