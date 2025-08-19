package org.example.demo2.model.entity;

import lombok.*;
import org.example.demo2.model.dto.OrderStatus;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Table(name = "oders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private int userId;

    @Column(nullable = false)
    private int cartId;

    @Column
    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    @Column
    private String shippingAddress;

    @Column
    private BigDecimal totalAmount;

    @Column
    private BigDecimal discount;

    @Column
    private LocalDate createAt;

    @Column
    private LocalDate updateAt;




}
