package org.example.ivynotes.security;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.ivynotes.entity.SysUser;
import org.example.ivynotes.entity.SysUserRole;
import org.example.ivynotes.entity.SysRole;
import org.example.ivynotes.mapper.SysPermissionMapper;
import org.example.ivynotes.mapper.SysUserMapper;
import org.example.ivynotes.mapper.SysUserRoleMapper;
import org.example.ivynotes.mapper.SysRoleMapper;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * 自定义 UserDetailsService（加载用户信息）
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final SysUserMapper sysUserMapper;
    private final SysUserRoleMapper sysUserRoleMapper;
    private final SysRoleMapper sysRoleMapper;
    private final SysPermissionMapper sysPermissionMapper;

    public UserDetailsServiceImpl(SysUserMapper sysUserMapper, SysUserRoleMapper sysUserRoleMapper,
                                   SysRoleMapper sysRoleMapper, SysPermissionMapper sysPermissionMapper) {
        this.sysUserMapper = sysUserMapper;
        this.sysUserRoleMapper = sysUserRoleMapper;
        this.sysRoleMapper = sysRoleMapper;
        this.sysPermissionMapper = sysPermissionMapper;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 查询用户
        SysUser user = sysUserMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username));
        if (user == null) {
            throw new UsernameNotFoundException("用户不存在:  " + username);
        }

        // 查询角色
        SysUserRole userRole = sysUserRoleMapper.selectOne(
                new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, user.getId()));
        String roleCode = "STUDENT";
        if (userRole != null) {
            SysRole role = sysRoleMapper.selectById(userRole.getRoleId());
            if (role != null) {
                roleCode = role.getRoleCode();
            }
        }

        // 查询权限
        List<String> perms = sysPermissionMapper.selectPermsByUserId(user.getId());
        if (perms == null) {
            perms = Collections.emptyList();
        }

        return new JwtUserDetails(
                user.getId(), user.getUsername(), user.getPassword(),
                user.getRealName(), roleCode,
                user.getStatus() != null && user.getStatus() >= 1,
                perms);
    }
}

