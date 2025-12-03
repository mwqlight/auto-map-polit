package com.quantum.gis.service.impl;

import com.quantum.gis.dto.request.AssignRoleRequest;
import com.quantum.gis.dto.response.UserRoleResponse;
import com.quantum.gis.entity.User;
import com.quantum.gis.entity.UserRole;
import com.quantum.gis.entity.Role;
import com.quantum.gis.repository.UserRoleRepository;
import com.quantum.gis.repository.UserRepository;
import com.quantum.gis.repository.RoleRepository;
import com.quantum.gis.service.UserRoleService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserRoleServiceImpl implements UserRoleService {
    private final UserRoleRepository userRoleRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    public UserRoleServiceImpl(UserRoleRepository userRoleRepository, UserRepository userRepository, RoleRepository roleRepository) {
        this.userRoleRepository = userRoleRepository;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }

    @Override
    public List<UserRole> getAllUserRoles() {
        return userRoleRepository.findAll();
    }

    @Override
    public Optional<UserRole> getUserRoleById(Long id) {
        return userRoleRepository.findById(id);
    }

    @Override
    public UserRole saveUserRole(UserRole userRole) {
        return userRoleRepository.save(userRole);
    }

    @Override
    public UserRoleResponse assignRoleToUser(AssignRoleRequest assignRoleRequest) {
        // Check if user exists
        User user = userRepository.findById(assignRoleRequest.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found with id: " + assignRoleRequest.getUserId()));

        // Check if role exists
        Role role = roleRepository.findById(assignRoleRequest.getRoleId())
                .orElseThrow(() -> new RuntimeException("Role not found with id: " + assignRoleRequest.getRoleId()));

        // Check if user-role mapping already exists
        Optional<UserRole> existingUserRole = userRoleRepository.findByUserIdAndRoleId(assignRoleRequest.getUserId(), assignRoleRequest.getRoleId());
        if (existingUserRole.isPresent()) {
            throw new RuntimeException("User already has this role assigned");
        }

        // Create new user-role mapping
        UserRole userRole = new UserRole();
        userRole.setUser(user);
        userRole.setRole(role);
        UserRole savedUserRole = userRoleRepository.save(userRole);

        // Create response
        UserRoleResponse response = new UserRoleResponse();
        response.setId(savedUserRole.getId());
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setRoleId(role.getId());
        response.setRoleName(role.getName());
        response.setAssignedAt(savedUserRole.getAssignedAt());

        return response;
    }

    @Override
    public void deleteUserRole(Long id) {
        userRoleRepository.deleteById(id);
    }
}