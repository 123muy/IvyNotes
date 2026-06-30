package org.example.ivynotes.service;

import org.example.ivynotes.dto.LoginParams;
import org.example.ivynotes.dto.RegisterParams;
import org.example.ivynotes.vo.LoginVO;

/**
 * 认证服务接口 */
public interface AuthService {
    LoginVO login(LoginParams params);
    void register(RegisterParams params);
}


