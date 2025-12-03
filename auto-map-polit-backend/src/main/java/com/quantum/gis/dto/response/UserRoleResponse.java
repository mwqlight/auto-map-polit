package com.quantum.gis.dto.response;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserRoleResponse {
    private Long id;
    private Long userId;
    private String username;
    private Long roleId;
    private String roleName;
    private LocalDateTime assignedAt;
}