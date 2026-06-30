package org.example.ivynotes.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.example.ivynotes.entity.SysPermission;
import org.apache.ibatis.annotations.Select;
import java.util.List;

/**
 * 权限 Mapper
 */
public interface SysPermissionMapper extends BaseMapper<SysPermission> {

    @Select("SELECT p.perm_code FROM sys_permission p " +
            "JOIN sys_role_permission rp ON p.id = rp.permission_id " +
            "JOIN sys_user_role ur ON rp.role_id = ur.role_id " +
            "WHERE ur.user_id = #{userId}")
    List<String> selectPermsByUserId(Long userId);
}

