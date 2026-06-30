package org.example.ivynotes.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * 文件上传服务接口
 */
public interface UploadService {
    String uploadImage(MultipartFile file);
}


