package org.example.demo2.model.dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotEmpty;
import java.time.LocalDate;

@Data
@Getter
@Setter
public class CategoryDTO {
    private Integer CategoryID;
    @NotEmpty
    private String name;

    private String description;

    private LocalDate createAt;

    private LocalDate updateAt;


}
