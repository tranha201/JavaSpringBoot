package org.example.demo2.controller;

import org.example.demo2.model.dto.UserDTO;
import org.example.demo2.security.JwtUtil;
import org.example.demo2.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

@RestController
@RequestMapping("/api/v1/users")
@CrossOrigin(origins = "*", maxAge = 3600)
public class UserController {
    @Autowired
    private UserService userService;

    @GetMapping("/{userID}")
    public ResponseEntity<?> findById(@PathVariable int userID) {
        return ResponseEntity.ok().body(userService.findById(userID));
    }

    // @post update password
    // + Find user by email
    // + validate current password
    // + set new password
    // + save user

    @PostMapping("/{userID}/password")
    public ResponseEntity<?> updatePassword( @Valid @RequestBody UserDTO userDTO) {
        UserDTO updatePw =  userService.updatePassword(userDTO);
        return ResponseEntity.ok().body(updatePw);

    }


    // @post update information
    // + validate token
    // Find user by email
    // set new information
    // save

    @PostMapping("/update/infor")
    public ResponseEntity<?> updateInfor( @Valid @RequestBody UserDTO userDTO, HttpServletRequest request) {
        UserDTO updateIf =  userService.updateInfor(userDTO, request);
        return ResponseEntity.ok().body(updateIf);

    }

}
