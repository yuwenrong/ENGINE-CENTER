package com.example.engine_center.service.permission.impl;

import com.example.engine_center.entity.permission.Permission;
import com.example.engine_center.entity.permission.Resource;
import com.example.engine_center.entity.permission.Role;
import com.example.engine_center.entity.permission.UserRole;
import com.example.engine_center.exception.BusinessException;
import com.example.engine_center.repository.PermissionRepository;
import com.example.engine_center.repository.ResourceRepository;
import com.example.engine_center.repository.RoleRepository;
import com.example.engine_center.repository.UserRoleRepository;
import com.example.engine_center.service.permission.PermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PermissionServiceImpl implements PermissionService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final ResourceRepository resourceRepository;
    private final UserRoleRepository userRoleRepository;

    // ===== 角色管理 =====
    @Override
    @Transactional
    public Role createRole(Role role) {
        if (roleRepository.findByCodeAndDeletedFalse(role.getCode()).isPresent()) {
            throw new BusinessException("角色编码已存在");
        }
        return roleRepository.save(role);
    }

    @Override
    @Transactional
    public Role updateRole(Long id, Role role) {
        Role existing = roleRepository.findById(id)
                .orElseThrow(() -> new BusinessException("角色不存在"));
        existing.setName(role.getName());
        existing.setDescription(role.getDescription());
        return roleRepository.save(existing);
    }

    @Override
    @Transactional
    public void deleteRole(Long id) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new BusinessException("角色不存在"));
        role.setDeleted(true);
        roleRepository.save(role);
    }

    @Override
    public Role getRoleById(Long id) {
        return roleRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new BusinessException("角色不存在"));
    }

    @Override
    public List<Role> listAllRoles() {
        return roleRepository.findAll().stream()
                .filter(r -> !r.getDeleted())
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void assignPermissionsToRole(Long roleId, List<Long> permissionIds) {
        Role role = getRoleById(roleId);
        List<Permission> permissions = permissionRepository.findAllById(permissionIds);
        role.setPermissions(permissions);
        roleRepository.save(role);
    }

    // ===== 权限管理 =====
    @Override
    @Transactional
    public Permission createPermission(Permission permission) {
        return permissionRepository.save(permission);
    }

    @Override
    @Transactional
    public Permission updatePermission(Long id, Permission permission) {
        Permission existing = permissionRepository.findById(id)
                .orElseThrow(() -> new BusinessException("权限不存在"));
        existing.setName(permission.getName());
        existing.setAction(permission.getAction());
        return permissionRepository.save(existing);
    }

    @Override
    @Transactional
    public void deletePermission(Long id) {
        Permission permission = permissionRepository.findById(id)
                .orElseThrow(() -> new BusinessException("权限不存在"));
        permission.setDeleted(true);
        permissionRepository.save(permission);
    }

    @Override
    public List<Permission> listAllPermissions() {
        return permissionRepository.findAll().stream()
                .filter(p -> !p.getDeleted())
                .collect(Collectors.toList());
    }

    @Override
    public List<Permission> getPermissionsByRoleId(Long roleId) {
        Role role = getRoleById(roleId);
        return role.getPermissions();
    }

    // ===== 资源管理 =====
    @Override
    @Transactional
    public Resource createResource(Resource resource) {
        return resourceRepository.save(resource);
    }

    @Override
    @Transactional
    public Resource updateResource(Long id, Resource resource) {
        Resource existing = resourceRepository.findById(id)
                .orElseThrow(() -> new BusinessException("资源不存在"));
        existing.setName(resource.getName());
        existing.setResourceType(resource.getResourceType());
        return resourceRepository.save(existing);
    }

    @Override
    @Transactional
    public void deleteResource(Long id) {
        Resource resource = resourceRepository.findById(id)
                .orElseThrow(() -> new BusinessException("资源不存在"));
        resource.setDeleted(true);
        resourceRepository.save(resource);
    }

    @Override
    public List<Resource> listAllResources() {
        return resourceRepository.findAll().stream()
                .filter(r -> !r.getDeleted())
                .collect(Collectors.toList());
    }

    // ===== 用户角色管理 =====
    @Override
    @Transactional
    public void assignRoleToUser(String userId, Long roleId) {
        Role role = getRoleById(roleId);
        UserRole userRole = new UserRole();
        userRole.setUserId(userId);
        userRole.setRole(role);
        userRoleRepository.save(userRole);
    }

    @Override
    @Transactional
    public void removeRoleFromUser(String userId, Long roleId) {
        userRoleRepository.deleteByUserIdAndRoleId(userId, roleId);
    }

    @Override
    public List<UserRole> getUserRoles(String userId) {
        return userRoleRepository.findByUserIdAndDeletedFalse(userId);
    }

    @Override
    public Set<String> getUserPermissions(String userId) {
        List<UserRole> userRoles = getUserRoles(userId);
        Set<String> permissions = new HashSet<>();
        
        for (UserRole userRole : userRoles) {
            Role role = userRole.getRole();
            if (role.getPermissions() != null) {
                for (Permission perm : role.getPermissions()) {
                    permissions.add(perm.getCode());
                }
            }
        }
        return permissions;
    }

    // ===== 权限校验 =====
    @Override
    public boolean hasPermission(String userId, String resourceCode, String action) {
        Set<String> permissions = getUserPermissions(userId);
        return permissions.contains(resourceCode + ":" + action);
    }

    @Override
    public boolean hasRole(String userId, String roleCode) {
        List<UserRole> userRoles = getUserRoles(userId);
        return userRoles.stream()
                .anyMatch(ur -> ur.getRole().getCode().equals(roleCode));
    }
}
