package com.quantum.gis.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.quantum.gis.dto.request.AssignRoleRequest;
import com.quantum.gis.dto.response.UserRoleResponse;
import com.quantum.gis.entity.UserRole;
import com.quantum.gis.service.UserRoleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserRoleController.class)
@AutoConfigureWebMvc
class UserRoleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserRoleService userRoleService;

    @Autowired
    private ObjectMapper objectMapper;

    private UserRole userRole;
    private UserRoleResponse userRoleResponse;

    @BeforeEach
    void setUp() {
        userRole = new UserRole();
        userRole.setId(1L);

        userRoleResponse = new UserRoleResponse();
        userRoleResponse.setId(1L);
        userRoleResponse.setUserId(1L);
        userRoleResponse.setUsername("testuser");
        userRoleResponse.setRoleId(1L);
        userRoleResponse.setRoleName("ROLE_USER");
        userRoleResponse.setAssignedAt(LocalDateTime.now());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getAllUserRoles_ReturnsListOfUserRoles() throws Exception {
        Mockito.when(userRoleService.getAllUserRoles()).thenReturn(Arrays.asList(userRole));

        mockMvc.perform(get("/api/user-roles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L));

        Mockito.verify(userRoleService, Mockito.times(1)).getAllUserRoles();
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getUserRoleById_ExistingId_ReturnsUserRole() throws Exception {
        Mockito.when(userRoleService.getUserRoleById(1L)).thenReturn(Optional.of(userRole));

        mockMvc.perform(get("/api/user-roles/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));

        Mockito.verify(userRoleService, Mockito.times(1)).getUserRoleById(1L);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getUserRoleById_NonExistingId_ReturnsNotFound() throws Exception {
        Mockito.when(userRoleService.getUserRoleById(1L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/user-roles/1"))
                .andExpect(status().isNotFound());

        Mockito.verify(userRoleService, Mockito.times(1)).getUserRoleById(1L);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void assignRoleToUser_ValidRequest_ReturnsUserRoleResponse() throws Exception {
        AssignRoleRequest request = new AssignRoleRequest();
        request.setUserId(1L);
        request.setRoleId(1L);

        Mockito.when(userRoleService.assignRoleToUser(any(AssignRoleRequest.class))).thenReturn(userRoleResponse);

        mockMvc.perform(post("/api/user-roles/assign")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.userId").value(1L))
                .andExpect(jsonPath("$.username").value("testuser"))
                .andExpect(jsonPath("$.roleId").value(1L))
                .andExpect(jsonPath("$.roleName").value("ROLE_USER"));

        Mockito.verify(userRoleService, Mockito.times(1)).assignRoleToUser(any(AssignRoleRequest.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteUserRole_ValidId_ReturnsOk() throws Exception {
        mockMvc.perform(delete("/api/user-roles/1"))
                .andExpect(status().isOk());

        Mockito.verify(userRoleService, Mockito.times(1)).deleteUserRole(1L);
    }
}