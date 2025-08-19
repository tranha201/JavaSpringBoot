package org.example.demo2.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "cart_product")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CartProduct {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private int cartId;

    @Column(nullable = false)
    private int productId;

    @Column
    private boolean isActive;

    @Column
    private LocalDate createAt;

    @Column
    private LocalDate updateAt;

    @Column
    private String createBy;

    @Column
    private String updateBy;

    @Column
    private Integer quantity;

}
