package org.example.ivynotes.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.example.ivynotes.entity.ClassInfo;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 班级 Mapper
 */
public interface ClassInfoMapper extends BaseMapper<ClassInfo> {

    @Update("UPDATE class_info SET student_count = student_count + 1 WHERE id = #{id}")
    int incrStudentCount(@Param("id") Long id);

    @Update("UPDATE class_info SET student_count = GREATEST(student_count - 1, 0) WHERE id = #{id}")
    int decrStudentCount(@Param("id") Long id);
}

