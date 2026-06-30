package org.example.ivynotes.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.example.ivynotes.dto.UpdatePasswordParams;
import org.example.ivynotes.dto.UserUpdateParams;
import org.example.ivynotes.vo.UserVO;

/**
 * 用户服务接口
 */
public interface UserService {
    UserVO getCurrentUser();
    UserVO getUserById(Long id);
    void updateProfile(UserUpdateParams params);
    void updatePassword(UpdatePasswordParams params);
    IPage<UserVO> listUsers(int page, int size, String keyword);
}

