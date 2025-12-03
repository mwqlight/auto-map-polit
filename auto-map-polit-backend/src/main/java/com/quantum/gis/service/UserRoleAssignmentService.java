package com.quantum.gis.service;

import com.quantum.gis.dto.request.AssignRoleRequest;
import com.quantum.gis.dto.response.UserRoleResponse;

public interface UserRoleAssignmentService {
    UserRoleResponse assignRoleToUser(AssignRoleRequest assignRoleRequest);
}