package org.example.demo2.service.impl;

import org.example.demo2.constant.Constants;
import org.example.demo2.exception.ObjectAlreadyExistsException;
import org.example.demo2.exception.ResourceNotFoundException;
import org.example.demo2.model.dto.UserDTO;
import org.example.demo2.model.entity.Role;
import org.example.demo2.model.entity.User;
import org.example.demo2.repository.RoleRepository;
import org.example.demo2.repository.UserRepository;
import org.example.demo2.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.modelmapper.ModelMapper;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import javax.servlet.http.HttpServletRequest;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@SpringBootTest
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class UserServiceImplTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private ModelMapper modelMapper;
    @Mock
    private UserDTO userDTO;
    @Mock
    private RoleRepository roleRepository;

    @InjectMocks
    private UserServiceImpl userService;
    @Mock
    private JwtUtil jwtUtil;


    @Test
    void getAllUsers() {
        User user = new User();
        List<User> listUser = List.of(user);
        when(userRepository.findAll()).thenReturn(listUser);
        when(modelMapper.map(any(User.class), eq(UserDTO.class))).thenReturn(userDTO);

        List<UserDTO> userDTO = userService.getAllUsers();
        assertNotNull(userDTO);
        assertEquals(1, listUser.size());
        verify(userRepository, times(1)).findAll();


    }

    @Test
    void findById_success() {
        User user = new User();
        user.setId(1);

        when(userRepository.findById(anyInt())).thenReturn(Optional.of(user));
        when(modelMapper.map(any(User.class), eq(UserDTO.class))).thenReturn(userDTO);
        UserDTO userDTO = userService.findById(1);
        assertNotNull(userDTO);
        verify(userRepository, times(1)).findById(anyInt());

    }

    @Test
    void findById_notFound_throwException() {
        when(userRepository.findById(anyInt())).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> userService.findById(1));
    }

    @Test
    void registerNewUser_shouldThrowException_whenEmailExists() {
        // Given
        when(userRepository.selectExistsEmail(userDTO.getEmail())).thenReturn(true); // phải là true
        userDTO.setPassword("123456");

        assertThrows(ObjectAlreadyExistsException.class,
                () -> userService.registerNewUser(userDTO));

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void registerNewUser_shouldThrowException_whenRoleNotFound() {
        User user = new User();
        user.setRoles(new HashSet<>());

        UserDTO dto = new UserDTO();
        dto.setEmail("email@email.com");
        dto.setPassword("123456");

        Role role = new Role();
        role.setId(Constants.NORMAL_USER);
        when(userRepository.selectExistsEmail(dto.getEmail())).thenReturn(false);
        when(modelMapper.map(dto, User.class)).thenReturn(user);
        when(roleRepository.findById(Constants.NORMAL_USER)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class,
                () -> userService.registerNewUser(dto));

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void registerNewUser_shouldReturnUserDTO_whenSuccess() {
        User user = new User();
        user.setRoles(new HashSet<>());
        user.setPassword("123456");

        UserDTO userDTO = new UserDTO();
        userDTO.setEmail("email@email.com");
        userDTO.setPassword("123456");
        userDTO.setNewPassword("123456");

        Role role = new Role();
        role.setId(Constants.NORMAL_USER);
        when(userRepository.selectExistsEmail(userDTO.getEmail())).thenReturn(null);
        when(modelMapper.map(userDTO, User.class)).thenReturn(user);
        when(roleRepository.findById(Constants.NORMAL_USER)).thenReturn(Optional.of(role));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(modelMapper.map(user, UserDTO.class)).thenReturn(userDTO);

        // When
        UserDTO result = userService.registerNewUser(userDTO);

        // Then
        assertNotNull(result);
        assertEquals(userDTO.getEmail(), result.getEmail());
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        assertTrue(encoder.matches(userDTO.getNewPassword(), user.getPassword()));
        verify(userRepository, times(1)).save(any(User.class));
    }


    @Test
    void updatePassword_WrongCurrentPassword() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        User user = new User();
        user.setEmail("email@email.com");
        user.setPassword(encoder.encode("123456"));

        UserDTO userDTO = new UserDTO();
        userDTO.setEmail("email@email.com");
        userDTO.setPassword("password");
        userDTO.setNewPassword("123456");

        when(userRepository.findByEmail(anyString())).thenReturn(user);

        assertThrows(RuntimeException.class, () -> userService.updatePassword(userDTO));
    }

    @Test
    void updatePassword_NewSameAsOld() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        User user = new User();
        user.setEmail("email@email.com");
        user.setPassword(encoder.encode("password123"));
        UserDTO userDTO = new UserDTO();
        userDTO.setEmail("email@email.com");
        userDTO.setPassword("password123");
        userDTO.setNewPassword("password123");

        when(userRepository.findByEmail(anyString())).thenReturn(user);

        assertThrows(RuntimeException.class, () -> userService.updatePassword(userDTO));
    }

    @Test
    void updatePassword_success() {
        // Encode mật khẩu cũ
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        User user = new User();
        user.setId(1);
        user.setEmail("email@email.com");
        user.setUserName("admin");

        user.setPassword(encoder.encode("123456"));

        UserDTO userDTO = new UserDTO();
        userDTO.setEmail("email@email.com");
        userDTO.setPassword("123456");
        userDTO.setNewPassword("password123");

        when(userRepository.findByEmail(userDTO.getEmail())).thenReturn(user);

        UserDTO result = userService.updatePassword(userDTO);

        assertNotNull(result);
        assertEquals(1, result.getId());
        verify(userRepository, times(1)).save(any(User.class));
    }


    @Test
    void updateInfor_success() {
        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        String token = "mockToken";
        String email = "email@email.com";
        User user = new User();
        user.setEmail("email@email.com");
        user.setPassword("123456");

        UserDTO userDTO = new UserDTO();
        userDTO.setEmail("email@email.com");
        userDTO.setPassword("123456");
        userDTO.setNewPassword("password123");
        when(userRepository.findByEmail(userDTO.getEmail())).thenReturn(user);
        when(jwtUtil.getTokenFromRequest(request)).thenReturn(token);
        when(jwtUtil.getUsernameFromToken(token)).thenReturn(email);

        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(modelMapper.map(any(UserDTO.class),eq(UserDTO.class))).thenReturn(userDTO);
        when(modelMapper.map(user, UserDTO.class)).thenReturn(userDTO);

        UserDTO result = userService.updateInfor(userDTO,request);
        assertNotNull(result);
        assertEquals(userDTO.getPhoneNumber(), result.getPhoneNumber());
        assertEquals(userDTO.getAddress(), result.getAddress());

        verify(jwtUtil).getTokenFromRequest(request);
        verify(jwtUtil).getUsernameFromToken(token);
        verify(userRepository, times(1)).findByEmail(email);
        verify(userRepository, times(1)).save(any(User.class));




    }

    @Test
    void updateInfor_tokenNull_throwsException() {
        UserDTO userDTO = new UserDTO();
        userDTO.setEmail("test@example.com");

        User user = new User();
        user.setEmail("test@example.com");
        HttpServletRequest request = mock(HttpServletRequest.class);

        when(userRepository.findByEmail(userDTO.getEmail())).thenReturn(user);
        when(jwtUtil.getTokenFromRequest(any(HttpServletRequest.class))).thenReturn(null);

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                userService.updateInfor(userDTO, request));

        assertEquals("Token is null", ex.getMessage());
    }

    @Test
    void updateInfor_invalidToken_throwsException() {
        UserDTO userDTO = new UserDTO();
        userDTO.setEmail("test@example.com");

        User user = new User();
        user.setEmail("test@example.com");

        HttpServletRequest request = mock(HttpServletRequest.class);

        when(userRepository.findByEmail(userDTO.getEmail())).thenReturn(user);
        when(jwtUtil.getTokenFromRequest(any(HttpServletRequest.class))).thenReturn("mock-token");
        when(jwtUtil.getUsernameFromToken("mock-token")).thenReturn("other@example.com");

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                userService.updateInfor(userDTO, request));

        assertEquals("Token is not valid", ex.getMessage());
    }
}
