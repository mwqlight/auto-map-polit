package com.quantum.gis.service;

import com.quantum.gis.dto.request.AssignRoleRequest;
import com.quantum.gis.dto.response.UserRoleResponse;
import com.quantum.gis.entity.UserRole;

import java.util.List;
import java.util.Optional;

public interface UserRoleService {
    List<UserRole> getAllUserRoles();
    Optional<UserRole> getUserRoleById(Long id);
    UserRole saveUserRole(UserRole userRole);
    void deleteUserRole(Long id);
    UserRoleResponse assignRoleToUser(AssignRoleRequest assignRoleRequest);
}