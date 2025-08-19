package org.example.demo2.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductDTO {

    private Integer id;

    @NotEmpty
    @Size(min = 4, message = "Name must be min of 4 characters")
    private String name;

    private String description;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = true, message = "Giá không được âm")
    private BigDecimal price;

    @NotEmpty
    private String stockQuantity;

    @NotEmpty
    private String imageUrl;

    @NotNull(message = "Trạng thái hoạt động không được để trống")
    private Boolean isActive;

    @NotNull
    private LocalDate createAt;

    @NotNull
    private LocalDate updateAt;

    private int categoryId;
}
