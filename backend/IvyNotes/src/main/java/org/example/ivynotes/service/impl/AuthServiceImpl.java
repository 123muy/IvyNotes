package org.example.ivynotes.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.example.ivynotes.common.BusinessException;
import org.example.ivynotes.common.ErrorCode;
import org.example.ivynotes.dto.LoginParams;
import org.example.ivynotes.dto.RegisterParams;
import org.example.ivynotes.entity.SysRole;
import org.example.ivynotes.entity.SysUser;
import org.example.ivynotes.entity.SysUserRole;
import org.example.ivynotes.mapper.SysPermissionMapper;
import org.example.ivynotes.mapper.SysRoleMapper;
import org.example.ivynotes.mapper.SysUserMapper;
import org.example.ivynotes.mapper.SysUserRoleMapper;
import org.example.ivynotes.security.JwtUtils;
import org.example.ivynotes.service.AuthService;
import org.example.ivynotes.vo.LoginVO;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper sysUserMapper;
    private final SysUserRoleMapper sysUserRoleMapper;
    private final SysRoleMapper sysRoleMapper;
    private final SysPermissionMapper sysPermissionMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    public AuthServiceImpl(SysUserMapper sysUserMapper, SysUserRoleMapper sysUserRoleMapper,
                           SysRoleMapper sysRoleMapper, SysPermissionMapper sysPermissionMapper,
                           PasswordEncoder passwordEncoder, JwtUtils jwtUtils) {
        this.sysUserMapper = sysUserMapper;
        this.sysUserRoleMapper = sysUserRoleMapper;
        this.sysRoleMapper = sysRoleMapper;
        this.sysPermissionMapper = sysPermissionMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtils = jwtUtils;
    }

    @Override
    public LoginVO login(LoginParams params) {
        SysUser user = sysUserMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, params.getUsername()));
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        if (!passwordEncoder.matches(params.getPassword(), user.getPassword())) {
            throw new BusinessException(ErrorCode.PASSWORD_ERROR);
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BusinessException(ErrorCode.FORBIDDEN.getCode(), "账号已被禁用");
        }
        String roleCode = "STUDENT";
        SysUserRole userRole = sysUserRoleMapper.selectOne(
                new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, user.getId()));
        if (userRole != null) {
            SysRole role = sysRoleMapper.selectById(userRole.getRoleId());
            if (role != null) roleCode = role.getRoleCode();
        }
        List<String> perms = sysPermissionMapper.selectPermsByUserId(user.getId());
        if (perms == null) perms = List.of();
        String token = jwtUtils.generateToken(user.getId(), user.getUsername());
        log.info("用户登录成功: {}", user.getUsername());
        return LoginVO.builder()
                .token(token)
                .user(LoginVO.UserInfo.builder()
                        .id(user.getId())
                        .username(user.getUsername())
                        .realName(user.getRealName())
                        .avatar(user.getAvatar())
                        .roles(List.of(roleCode))
                        .permissions(perms)
                        .build())
                .build();
    }

    @Override
    @Transactional
    public void register(RegisterParams params) {
        Long exists = sysUserMapper.selectCount(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, params.getUsername()));
        if (exists > 0) {
            throw new BusinessException(ErrorCode.USERNAME_EXISTS);
        }
        SysUser user = new SysUser();
        user.setUsername(params.getUsername());
        user.setPassword(passwordEncoder.encode(params.getPassword()));
        user.setRealName(params.getRealName());
        user.setPhone(params.getPhone());
        user.setEmail(params.getEmail());
        user.setGender(0);
        user.setStatus(1);
        sysUserMapper.insert(user);
        SysRole studentRole = sysRoleMapper.selectOne(
                new LambdaQueryWrapper<SysRole>().eq(SysRole::getRoleCode, "STUDENT"));
        if (studentRole != null) {
            SysUserRole userRole = new SysUserRole();
            userRole.setUserId(user.getId());
            userRole.setRoleId(studentRole.getId());
            sysUserRoleMapper.insert(userRole);
        }
        log.info("新用户注册:  {}", user.getUsername());
    }
}
