package org.example.ivynotes.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.example.ivynotes.common.BusinessException;
import org.example.ivynotes.common.ErrorCode;
import org.example.ivynotes.dto.UpdatePasswordParams;
import org.example.ivynotes.dto.UserUpdateParams;
import org.example.ivynotes.entity.SysRole;
import org.example.ivynotes.entity.SysUser;
import org.example.ivynotes.entity.SysUserRole;
import org.example.ivynotes.mapper.SysRoleMapper;
import org.example.ivynotes.mapper.SysUserMapper;
import org.example.ivynotes.mapper.SysUserRoleMapper;
import org.example.ivynotes.security.SecurityUtils;
import org.example.ivynotes.service.UserService;
import org.example.ivynotes.vo.UserVO;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 用户服务实现
 */
@Slf4j
@Service
public class UserServiceImpl implements UserService {

    private final SysUserMapper sysUserMapper;
    private final SysUserRoleMapper sysUserRoleMapper;
    private final SysRoleMapper sysRoleMapper;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(SysUserMapper sysUserMapper, SysUserRoleMapper sysUserRoleMapper,
                           SysRoleMapper sysRoleMapper, PasswordEncoder passwordEncoder) {
        this.sysUserMapper = sysUserMapper;
        this.sysUserRoleMapper = sysUserRoleMapper;
        this.sysRoleMapper = sysRoleMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserVO getCurrentUser() {
        Long userId = SecurityUtils.getCurrentUserId();
        return getUserById(userId);
    }

    @Override
    public UserVO getUserById(Long id) {
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        Map<Long, SysRole> roleMap = batchLoadRoles(List.of(user));
        return toVO(user, roleMap);
    }

    @Override
    public void updateProfile(UserUpdateParams params) {
        Long userId = SecurityUtils.getCurrentUserId();
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        if (StringUtils.hasText(params.getRealName())) user.setRealName(params.getRealName());
        if (StringUtils.hasText(params.getPhone())) user.setPhone(params.getPhone());
        if (StringUtils.hasText(params.getEmail())) user.setEmail(params.getEmail());
        if (StringUtils.hasText(params.getAvatar())) user.setAvatar(params.getAvatar());
        if (params.getGender() != null) user.setGender(params.getGender());
        sysUserMapper.updateById(user);
        log.info("用户 {} 更新了个人资料", user.getUsername());
    }

    @Override
    public void updatePassword(UpdatePasswordParams params) {
        Long userId = SecurityUtils.getCurrentUserId();
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        if (!passwordEncoder.matches(params.getOldPassword(), user.getPassword())) {
            throw new BusinessException(ErrorCode.OLD_PASSWORD_ERROR);
        }
        user.setPassword(passwordEncoder.encode(params.getNewPassword()));
        sysUserMapper.updateById(user);
        log.info("用户 {} 修改了密码", user.getUsername());
    }

    @Override
    public IPage<UserVO> listUsers(int page, int size, String keyword) {
        Page<SysUser> p = new Page<>(page, size);
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(SysUser::getUsername, keyword).or()
                   .like(SysUser::getRealName, keyword);
        }
        wrapper.orderByDesc(SysUser::getCreateTime);
        IPage<SysUser> userPage = sysUserMapper.selectPage(p, wrapper);

        // 批量加载角色信息
        List<SysUser> records = userPage.getRecords();
        Map<Long, SysRole> roleMap = batchLoadRoles(records);

        return userPage.convert(user -> toVO(user, roleMap));
    }

    private Map<Long, SysRole> batchLoadRoles(List<SysUser> users) {
        List<Long> userIds = users.stream().map(SysUser::getId).collect(Collectors.toList());
        if (userIds.isEmpty()) return Map.of();

        List<SysUserRole> userRoles = sysUserRoleMapper.selectList(
                new LambdaQueryWrapper<SysUserRole>().in(SysUserRole::getUserId, userIds));
        if (userRoles.isEmpty()) return Map.of();

        List<Long> roleIds = userRoles.stream().map(SysUserRole::getRoleId).distinct().collect(Collectors.toList());
        List<SysRole> roles = sysRoleMapper.selectBatchIds(roleIds);
        Map<Long, SysRole> roleMap = roles.stream().collect(Collectors.toMap(SysRole::getId, r -> r));

        // 映射 userId -> role
        Map<Long, Long> userIdRoleIdMap = userRoles.stream()
                .collect(Collectors.toMap(SysUserRole::getUserId, SysUserRole::getRoleId, (a, b) -> a));
        return userIds.stream()
                .filter(userIdRoleIdMap::containsKey)
                .collect(Collectors.toMap(
                        uid -> uid,
                        uid -> roleMap.get(userIdRoleIdMap.get(uid)),
                        (a, b) -> a));
    }

    private UserVO toVO(SysUser user, Map<Long, SysRole> roleMap) {
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);
        SysRole role = roleMap.get(user.getId());
        if (role != null) {
            vo.setRoleCode(role.getRoleCode());
            vo.setRoleName(role.getRoleName());
        }
        return vo;
    }
}