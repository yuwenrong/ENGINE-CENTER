package com.example.engine_center.service.permission;

import com.example.engine_center.entity.permission.Permission;
import com.example.engine_center.entity.permission.Resource;
import com.example.engine_center.entity.permission.Role;
import com.example.engine_center.entity.permission.UserRole;

import java.util.List;
import java.util.Set;

/**
 * 权限管理服务接口
 */
public interface PermissionService {

    // ===== 角色管理 =====
    Role createRole(Role role);
    Role updateRole(Long id, Role role);
    void deleteRole(Long id);
    Role getRoleById(Long id);
    List<Role> listAllRoles();
    void assignPermissionsToRole(Long roleId, List<Long> permissionIds);

    // ===== 权限管理 =====
    Permission createPermission(Permission permission);
    Permission updatePermission(Long id, Permission permission);
    void deletePermission(Long id);
    List<Permission> listAllPermissions();
    List<Permission> getPermissionsByRoleId(Long roleId);

    // ===== 资源管理 =====
    Resource createResource(Resource resource);
    Resource updateResource(Long id, Resource resource);
    void deleteResource(Long id);
    List<Resource> listAllResources();

    // ===== 用户角色管理 =====
    void assignRoleToUser(String userId, Long roleId);
    void removeRoleFromUser(String userId, Long roleId);
    List<UserRole> getUserRoles(String userId);
    Set<String> getUserPermissions(String userId);

    // ===== 权限校验 =====
    boolean hasPermission(String userId, String resourceCode, String action);
    boolean hasRole(String userId, String roleCode);
}
