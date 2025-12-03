package com.quantum.gis.service;

import com.quantum.gis.dto.request.AssignRoleRequest;
import com.quantum.gis.dto.response.UserRoleResponse;
import com.quantum.gis.entity.User;
import com.quantum.gis.entity.UserRole;
import com.quantum.gis.entity.Role;
import com.quantum.gis.repository.UserRoleRepository;
import com.quantum.gis.repository.UserRepository;
import com.quantum.gis.repository.RoleRepository;
import com.quantum.gis.service.impl.UserRoleAssignmentServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UserRoleAssignmentServiceTest {

    @Mock
    private UserRoleRepository userRoleRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @InjectMocks
    private UserRoleAssignmentServiceImpl userRoleAssignmentService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void assignRoleToUser_Success() {
        // Arrange
        AssignRoleRequest request = new AssignRoleRequest();
        request.setUserId(1L);
        request.setRoleId(1L);

        User user = new User();
        user.setId(1L);
        user.setUsername("testuser");

        Role role = new Role();
        role.setId(1L);
        role.setName("ROLE_USER");

        UserRole userRole = new UserRole();
        userRole.setId(1L);
        userRole.setUser(user);
        userRole.setRole(role);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(roleRepository.findById(1L)).thenReturn(Optional.of(role));
        when(userRoleRepository.findByUserIdAndRoleId(1L, 1L)).thenReturn(Optional.empty());
        when(userRoleRepository.save(any(UserRole.class))).thenReturn(userRole);

        // Act
        UserRoleResponse response = userRoleAssignmentService.assignRoleToUser(request);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals(1L, response.getUserId());
        assertEquals("testuser", response.getUsername());
        assertEquals(1L, response.getRoleId());
        assertEquals("ROLE_USER", response.getRoleName());

        verify(userRepository, times(1)).findById(1L);
        verify(roleRepository, times(1)).findById(1L);
        verify(userRoleRepository, times(1)).findByUserIdAndRoleId(1L, 1L);
        verify(userRoleRepository, times(1)).save(any(UserRole.class));
    }

    @Test
    void assignRoleToUser_UserNotFound() {
        // Arrange
        AssignRoleRequest request = new AssignRoleRequest();
        request.setUserId(1L);
        request.setRoleId(1L);

        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            userRoleAssignmentService.assignRoleToUser(request);
        });

        assertEquals("User not found with id: 1", exception.getMessage());

        verify(userRepository, times(1)).findById(1L);
        verify(roleRepository, never()).findById(anyLong());
        verify(userRoleRepository, never()).findByUserIdAndRoleId(anyLong(), anyLong());
        verify(userRoleRepository, never()).save(any(UserRole.class));
    }

    @Test
    void assignRoleToUser_RoleNotFound() {
        // Arrange
        AssignRoleRequest request = new AssignRoleRequest();
        request.setUserId(1L);
        request.setRoleId(1L);

        User user = new User();
        user.setId(1L);
        user.setUsername("testuser");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(roleRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            userRoleAssignmentService.assignRoleToUser(request);
        });

        assertEquals("Role not found with id: 1", exception.getMessage());

        verify(userRepository, times(1)).findById(1L);
        verify(roleRepository, times(1)).findById(1L);
        verify(userRoleRepository, never()).findByUserIdAndRoleId(anyLong(), anyLong());
        verify(userRoleRepository, never()).save(any(UserRole.class));
    }

    @Test
    void assignRoleToUser_AlreadyAssigned() {
        // Arrange
        AssignRoleRequest request = new AssignRoleRequest();
        request.setUserId(1L);
        request.setRoleId(1L);

        User user = new User();
        user.setId(1L);
        user.setUsername("testuser");

        Role role = new Role();
        role.setId(1L);
        role.setName("ROLE_USER");

        UserRole existingUserRole = new UserRole();
        existingUserRole.setId(1L);
        existingUserRole.setUser(user);
        existingUserRole.setRole(role);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(roleRepository.findById(1L)).thenReturn(Optional.of(role));
        when(userRoleRepository.findByUserIdAndRoleId(1L, 1L)).thenReturn(Optional.of(existingUserRole));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            userRoleAssignmentService.assignRoleToUser(request);
        });

        assertEquals("User already has this role assigned", exception.getMessage());

        verify(userRepository, times(1)).findById(1L);
        verify(roleRepository, times(1)).findById(1L);
        verify(userRoleRepository, times(1)).findByUserIdAndRoleId(1L, 1L);
        verify(userRoleRepository, never()).save(any(UserRole.class));
    }
}