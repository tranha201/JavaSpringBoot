package org.example.demo2.service;

import org.example.demo2.model.dto.UserDTO;
import org.example.demo2.model.entity.User;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.List;

public interface UserService {
    List<UserDTO> getAllUsers();

    UserDTO findById(Integer id);

    UserDTO registerNewUser(UserDTO userDTO);

    UserDTO updatePassword(UserDTO userDTO);

    UserDTO updateInfor(UserDTO userDTO, HttpServletRequest request);
}
