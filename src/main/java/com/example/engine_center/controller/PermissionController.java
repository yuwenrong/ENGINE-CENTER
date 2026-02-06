package com.example.engine_center.controller;

import com.example.engine_center.common.Result;
import com.example.engine_center.entity.permission.Permission;
import com.example.engine_center.entity.permission.Resource;
import com.example.engine_center.entity.permission.Role;
import com.example.engine_center.entity.permission.UserRole;
import com.example.engine_center.service.permission.PermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/permission")
@RequiredArgsConstructor
public class PermissionController {

    private final PermissionService permissionService;

    // ===== 角色管理 =====
    @PostMapping("/role")
    public Result<Role> createRole(@RequestBody Role role) {
        return Result.success(permissionService.createRole(role));
    }

    @PutMapping("/role/{id}")
    public Result<Role> updateRole(@PathVariable Long id, @RequestBody Role role) {
        return Result.success(permissionService.updateRole(id, role));
    }

    @DeleteMapping("/role/{id}")
    public Result<Void> deleteRole(@PathVariable Long id) {
        permissionService.deleteRole(id);
        return Result.success();
    }

    @GetMapping("/role/{id}")
    public Result<Role> getRoleById(@PathVariable Long id) {
        return Result.success(permissionService.getRoleById(id));
    }

    @GetMapping("/role")
    public Result<List<Role>> listAllRoles() {
        return Result.success(permissionService.listAllRoles());
    }

    @PostMapping("/role/{id}/assign-permissions")
    public Result<Void> assignPermissionsToRole(
            @PathVariable Long id,
            @RequestBody List<Long> permissionIds) {
        permissionService.assignPermissionsToRole(id, permissionIds);
        return Result.success();
    }

    // ===== 权限管理 =====
    @PostMapping("/permission")
    public Result<Permission> createPermission(@RequestBody Permission permission) {
        return Result.success(permissionService.createPermission(permission));
    }

    @PutMapping("/permission/{id}")
    public Result<Permission> updatePermission(@PathVariable Long id, @RequestBody Permission permission) {
        return Result.success(permissionService.updatePermission(id, permission));
    }

    @DeleteMapping("/permission/{id}")
    public Result<Void> deletePermission(@PathVariable Long id) {
        permissionService.deletePermission(id);
        return Result.success();
    }

    @GetMapping("/permission")
    public Result<List<Permission>> listAllPermissions() {
        return Result.success(permissionService.listAllPermissions());
    }

    // ===== 资源管理 =====
    @PostMapping("/resource")
    public Result<Resource> createResource(@RequestBody Resource resource) {
        return Result.success(permissionService.createResource(resource));
    }

    @PutMapping("/resource/{id}")
    public Result<Resource> updateResource(@PathVariable Long id, @RequestBody Resource resource) {
        return Result.success(permissionService.updateResource(id, resource));
    }

    @DeleteMapping("/resource/{id}")
    public Result<Void> deleteResource(@PathVariable Long id) {
        permissionService.deleteResource(id);
        return Result.success();
    }

    @GetMapping("/resource")
    public Result<List<Resource>> listAllResources() {
        return Result.success(permissionService.listAllResources());
    }

    // ===== 用户角色管理 =====
    @PostMapping("/user/{userId}/assign-role")
    public Result<Void> assignRoleToUser(
            @PathVariable String userId,
            @RequestBody Map<String, Long> params) {
        permissionService.assignRoleToUser(userId, params.get("roleId"));
        return Result.success();
    }

    @PostMapping("/user/{userId}/remove-role")
    public Result<Void> removeRoleFromUser(
            @PathVariable String userId,
            @RequestBody Map<String, Long> params) {
        permissionService.removeRoleFromUser(userId, params.get("roleId"));
        return Result.success();
    }

    @GetMapping("/user/{userId}/roles")
    public Result<List<UserRole>> getUserRoles(@PathVariable String userId) {
        return Result.success(permissionService.getUserRoles(userId));
    }

    @GetMapping("/user/{userId}/permissions")
    public Result<Set<String>> getUserPermissions(@PathVariable String userId) {
        return Result.success(permissionService.getUserPermissions(userId));
    }

    @GetMapping("/user/{userId}/check-permission")
    public Result<Boolean> hasPermission(
            @PathVariable String userId,
            @RequestParam String resourceCode,
            @RequestParam String action) {
        return Result.success(permissionService.hasPermission(userId, resourceCode, action));
    }

    @GetMapping("/user/{userId}/check-role")
    public Result<Boolean> hasRole(
            @PathVariable String userId,
            @RequestParam String roleCode) {
        return Result.success(permissionService.hasRole(userId, roleCode));
    }
}
