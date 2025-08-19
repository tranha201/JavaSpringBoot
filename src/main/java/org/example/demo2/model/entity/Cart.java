package org.example.demo2.model.entity;

import lombok.*;

import javax.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "carts")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Cart {
    public short getId;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private int userId;

    @Column
    private Boolean isActive;

    @Column
    private LocalDate createAt;

    @Column
    private LocalDate updateAt;

    @Column
    private String createBy;

    @Column
    private String updateBy;


}
