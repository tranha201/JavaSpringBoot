package org.example.demo2.service.impl;

import org.example.demo2.constant.Constants;
import org.example.demo2.exception.ObjectAlreadyExistsException;
import org.example.demo2.exception.ResourceNotFoundException;
import org.example.demo2.model.dto.UserDTO;
import org.example.demo2.model.entity.User;
import org.example.demo2.repository.RoleRepository;
import org.example.demo2.repository.UserRepository;
import org.example.demo2.security.JwtUtil;
import org.example.demo2.service.UserService;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private RoleRepository roleRepo;

    @Autowired
    private ModelMapper mapper;

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public List<UserDTO> getAllUsers() {
        List<User> users = userRepo.findAll();
        return users.stream()
                .map(user -> mapper.map(user, UserDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    public UserDTO findById(Integer id) {
        User user = userRepo.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("User", "id", id)
        );
        return mapper.map(user, UserDTO.class);
    }

    @Override
    public UserDTO registerNewUser(UserDTO userDTO) {
        Boolean existsEmail = userRepo.selectExistsEmail(userDTO.getEmail());
        if (Boolean.TRUE.equals(existsEmail)) {
            throw new ObjectAlreadyExistsException("User", "email", userDTO.getEmail());
        }

        User user = mapper.map(userDTO, User.class);
        user.setPassword(new BCryptPasswordEncoder().encode(userDTO.getPassword()));
        if (user.getRoles() == null) {
            user.setRoles(new HashSet<>());
        }
        user.setPassword(new BCryptPasswordEncoder().encode(userDTO.getPassword()));

        user.getRoles().add(
                roleRepo.findById(Constants.NORMAL_USER)
                        .orElseThrow(() -> new ResourceNotFoundException("Role", "id", Constants.NORMAL_USER))
        );
        user = userRepo.save(user);
        return mapper.map(user, UserDTO.class);

    }

    @Override
    public UserDTO updatePassword(UserDTO userDTO) {
        User user = userRepo.findByEmail(userDTO.getEmail());
        if (user == null) {
            throw new ResourceNotFoundException("User", "email", userDTO.getEmail());
        }
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        if (!encoder.matches(userDTO.getPassword(), user.getPassword())) {
            throw new RuntimeException("Current password is incorrect");
        }
        if (encoder.matches(userDTO.getNewPassword(), user.getPassword())) {
            throw new RuntimeException("New password must be different from the current password");
        }
        user.setPassword(new BCryptPasswordEncoder().encode(userDTO.getPassword()));
        userDTO.setId(user.getId());
        userRepo.save(user);
        return userDTO;
    }

    @Override
    public UserDTO updateInfor(UserDTO userDTO, HttpServletRequest request) {
        User user = Optional.ofNullable(userRepo.findByEmail(userDTO.getEmail()))
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", userDTO.getEmail()));

        // Lấy token
        String token = jwtUtil.getTokenFromRequest(request);
        if (token == null) {
            throw new RuntimeException("Token is null");
        }

        // Xác thực token
        String usernameFromToken = jwtUtil.getUsernameFromToken(token);
        if (usernameFromToken == null || !usernameFromToken.equals(user.getEmail())) {
            throw new RuntimeException("Token is not valid");
        }

        // Cập nhật thông tin
        user.setPhoneNumber(userDTO.getPhoneNumber());
        user.setAddress(userDTO.getAddress());

        User savedUser = userRepo.save(user);

        return mapper.map(savedUser, UserDTO.class);
    }

}
