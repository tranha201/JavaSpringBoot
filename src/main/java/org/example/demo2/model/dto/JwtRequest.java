package org.example.demo2.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Size;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class JwtRequest {
    @Email(message = "Email address is not valid")
    @NotEmpty(message = "Email is required")
    private String userName;

    @NotEmpty
    @Size(min = 6, message = "Password must be min of 6 characters")
    private String password;

    @NotEmpty
    private String newPw;

    @NotEmpty
    private String phoneNumber;

    @NotEmpty
    private String address;

}
