package org.example.ivynotes.vo;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 班级信息响应
 */
@Data
public class ClassVO {
    private Long id;
    private String name;
    private String grade;
    private String major;
    private Long teacherId;
    private String teacherName;
    private String inviteCode;
    private Integer studentCount;
    private String description;
    private LocalDateTime createTime;
    /** 班级学生列表 */
    private List<UserVO> students;
}

