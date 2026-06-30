package org.example.ivynotes.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 创建班级请求参数
 */
@Data
public class ClassCreateParams {
    @NotBlank(message = "班级名称不能为空")
    private String name;

    private String grade;
    private String major;
    private String description;
}

