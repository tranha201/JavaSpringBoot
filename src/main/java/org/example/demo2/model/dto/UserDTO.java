package org.example.demo2.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.util.HashSet;
import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserDTO {
    private Integer id;

    @NotEmpty
    @Size(min = 4, message = "Name must be min of 4 characters")
    private String userName;

    @Email(message = "Email address is not valid")
    @NotEmpty(message = "Email is required")
    private String email;

    @NotEmpty
    @Size(min = 6, message = "Password must be min of 6 characters")
    private String password;

    @NotEmpty
    private String newPassword;

//    ^	            Bắt đầu chuỗi
//    0	            Bắt đầu bằng số
//    \\d{9}        Tiếp theo là đúng 9 chữ số (0–9)
//    Tổng cộng	    1 (số 0) + 9 = 10 chữ số
//    $	            Kết thúc chuỗi

    @NotEmpty
    @Pattern(regexp = "^0\\d{9}$", message = "Phone number must start with 0 and contain exactly 10 digits (no letters allowed)")
    private String phoneNumber;

    @NotEmpty
    private String address;

    private Set<RoleDTO> roles = new HashSet<>();

    @JsonIgnore
    public String getPassword(){
        return password;
    }

    @JsonProperty
    public void setPassword(String password) {
        this.password = password;
    }
}

