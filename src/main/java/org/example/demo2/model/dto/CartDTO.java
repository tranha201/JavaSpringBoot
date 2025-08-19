package org.example.demo2.model.dto;

import lombok.*;

import javax.persistence.Column;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class CartDTO {
    private Integer cartID;

    private int userID;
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
