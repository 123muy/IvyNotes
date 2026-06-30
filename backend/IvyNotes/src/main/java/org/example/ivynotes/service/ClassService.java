package org.example.ivynotes.service;

import org.example.ivynotes.dto.ClassCreateParams;
import org.example.ivynotes.vo.ClassVO;
import java.util.List;

/**
 * 班级服务接口 */
public interface ClassService {
    List<ClassVO> listMyClasses();
    ClassVO getClassById(Long id);
    ClassVO createClass(ClassCreateParams params);
    void joinClass(String inviteCode);
    List<ClassVO> listClassesByTeacher();
}


