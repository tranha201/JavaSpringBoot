package org.example.demo2.controller;

import org.example.demo2.model.dto.JwtRequest;
import org.example.demo2.model.dto.JwtResponse;
import org.example.demo2.model.dto.UserDTO;
import org.example.demo2.security.JwtUtil;
import org.example.demo2.service.UserService;
import org.example.demo2.model.entity.User;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/v1/auth")
@CrossOrigin(origins = "*", maxAge = 3600)
public class AuthController {

    @Autowired
    private JwtUtil jwtTokenHelper;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private UserService userService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private ModelMapper mapper;

    @PostMapping("/login")
    public ResponseEntity<?> createToken(@RequestBody JwtRequest jwtRequest) throws AuthenticationException {
        authenticate(jwtRequest.getUserName(), jwtRequest.getPassword());
        UserDetails userDetails = userDetailsService.loadUserByUsername(jwtRequest.getUserName());
        String token = jwtTokenHelper.generateToken(userDetails);
        JwtResponse response = new JwtResponse();
        response.setToken(token);
        response.setUser(mapper.map((User) userDetails, UserDTO.class));
        return new ResponseEntity<JwtResponse>(response, HttpStatus.OK);
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerNewUser(@Valid @RequestBody UserDTO userDTO) {
        return new ResponseEntity<>(userService.registerNewUser(userDTO), HttpStatus.CREATED);
    }

    private void authenticate(String username, String password) {
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(username, password);
        authenticationManager.authenticate(authentication);
    }


}
