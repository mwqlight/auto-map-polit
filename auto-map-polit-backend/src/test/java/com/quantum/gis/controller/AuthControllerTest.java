package com.quantum.gis.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.quantum.gis.dto.request.LoginRequest;
import com.quantum.gis.dto.request.SignupRequest;
import com.quantum.gis.dto.response.JwtResponse;
import com.quantum.gis.dto.response.MessageResponse;
import com.quantum.gis.entity.User;
import com.quantum.gis.repository.UserRepository;
import com.quantum.gis.util.JwtUtils;
import com.quantum.gis.service.UserDetailsImpl;
import com.quantum.gis.service.UserDetailsServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@AutoConfigureWebMvc
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthenticationManager authenticationManager;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private PasswordEncoder encoder;

    @MockBean
    private JwtUtils jwtUtils;

    @MockBean
    private UserDetailsServiceImpl userDetailsService;

    @Autowired
    private ObjectMapper objectMapper;

    private User user;
    private UserDetailsImpl userDetails;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setUsername("testuser");
        user.setEmail("test@example.com");
        user.setPassword("password");

        userDetails = UserDetailsImpl.build(user);
    }

    @Test
    void authenticateUser_ValidCredentials_ReturnsJwtResponse() throws Exception {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("password");

        Authentication authentication = Mockito.mock(Authentication.class);
        Mockito.when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        Mockito.when(authentication.getPrincipal()).thenReturn(userDetails);
        Mockito.when(jwtUtils.generateJwtToken(authentication)).thenReturn("jwt-token");

        mockMvc.perform(post("/api/auth/signin")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt-token"))
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.username").value("testuser"))
                .andExpect(jsonPath("$.email").value("test@example.com"));

        Mockito.verify(authenticationManager, Mockito.times(1))
                .authenticate(any(UsernamePasswordAuthenticationToken.class));
        Mockito.verify(jwtUtils, Mockito.times(1)).generateJwtToken(authentication);
    }

    @Test
    void registerUser_ValidRequest_ReturnsSuccessMessage() throws Exception {
        SignupRequest signupRequest = new SignupRequest();
        signupRequest.setUsername("newuser");
        signupRequest.setEmail("newuser@example.com");
        signupRequest.setPassword("password");
        signupRequest.setFullName("New User");
        signupRequest.setPhoneNumber("1234567890");

        Mockito.when(userRepository.existsByUsername("newuser")).thenReturn(false);
        Mockito.when(userRepository.existsByEmail("newuser@example.com")).thenReturn(false);
        Mockito.when(encoder.encode("password")).thenReturn("encoded-password");

        mockMvc.perform(post("/api/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(signupRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("User registered successfully!"));

        Mockito.verify(userRepository, Mockito.times(1)).existsByUsername("newuser");
        Mockito.verify(userRepository, Mockito.times(1)).existsByEmail("newuser@example.com");
        Mockito.verify(userRepository, Mockito.times(1)).save(any(User.class));
    }

    @Test
    void registerUser_UsernameAlreadyExists_ReturnsErrorMessage() throws Exception {
        SignupRequest signupRequest = new SignupRequest();
        signupRequest.setUsername("existinguser");
        signupRequest.setEmail("newuser@example.com");
        signupRequest.setPassword("password");

        Mockito.when(userRepository.existsByUsername("existinguser")).thenReturn(true);

        mockMvc.perform(post("/api/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(signupRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Error: Username is already taken!"));

        Mockito.verify(userRepository, Mockito.times(1)).existsByUsername("existinguser");
        Mockito.verify(userRepository, Mockito.never()).save(any(User.class));
    }

    @Test
    void registerUser_EmailAlreadyExists_ReturnsErrorMessage() throws Exception {
        SignupRequest signupRequest = new SignupRequest();
        signupRequest.setUsername("newuser");
        signupRequest.setEmail("existing@example.com");
        signupRequest.setPassword("password");

        Mockito.when(userRepository.existsByUsername("newuser")).thenReturn(false);
        Mockito.when(userRepository.existsByEmail("existing@example.com")).thenReturn(true);

        mockMvc.perform(post("/api/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(signupRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Error: Email is already in use!"));

        Mockito.verify(userRepository, Mockito.times(1)).existsByUsername("newuser");
        Mockito.verify(userRepository, Mockito.times(1)).existsByEmail("existing@example.com");
        Mockito.verify(userRepository, Mockito.never()).save(any(User.class));
    }
}