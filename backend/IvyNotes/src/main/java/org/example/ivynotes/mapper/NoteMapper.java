package org.example.ivynotes.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.example.ivynotes.entity.Note;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 笔记 Mapper
 */
public interface NoteMapper extends BaseMapper<Note> {

    @Update("UPDATE note SET star_count = star_count + 1 WHERE id = #{id}")
    int incrStarCount(@Param("id") Long id);

    @Update("UPDATE note SET star_count = GREATEST(star_count - 1, 0) WHERE id = #{id}")
    int decrStarCount(@Param("id") Long id);

    @Update("UPDATE note SET view_count = view_count + 1 WHERE id = #{id}")
    int incrViewCount(@Param("id") Long id);

    @Update("UPDATE note SET comment_count = comment_count + 1 WHERE id = #{id}")
    int incrCommentCount(@Param("id") Long id);

    @Update("UPDATE note SET comment_count = GREATEST(comment_count - 1, 0) WHERE id = #{id}")
    int decrCommentCount(@Param("id") Long id);
}

