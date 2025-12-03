package com.quantum.gis.service;

import com.quantum.gis.entity.Permission;
import java.util.List;
import java.util.Optional;

public interface PermissionService {
    List<Permission> getAllPermissions();
    Optional<Permission> getPermissionById(Long id);
    Optional<Permission> getPermissionByName(String name);
    Permission savePermission(Permission permission);
    void deletePermission(Long id);
}