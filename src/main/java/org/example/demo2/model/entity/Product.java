package org.example.demo2.model.entity;

import lombok.*;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;

@Entity
@Table(name = "products")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

//    @ManyToOne
//    @JoinColumn(name = "category_id", nullable = false)
//    private Category category;

    @Column
    private int categoryId;

//    @ManyToOne
//    @JoinColumn(name = "user_id")
    @Column
    private int userId;

    @Column
    private String name;
    @Column
    private String description;
    @Column
    private BigDecimal price;
    @Column
    private String stockQuantity;
    @Column
    private String imageUrl;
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
}
