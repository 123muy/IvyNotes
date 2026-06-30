package org.example.ivynotes.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.example.ivynotes.entity.Message;

import java.util.List;

/**
 * 消息 Mapper
 */
public interface MessageMapper extends BaseMapper<Message> {

    @Select("SELECT m.*, u.real_name as sender_name FROM message m LEFT JOIN sys_user u ON m.sender_id = u.id WHERE m.receiver_id = {receiverId} AND m.is_read = 0")
    List<Message> selectUnreadByReceiverId(@Param("receiverId") Long receiverId);

    @Select("SELECT m.*, u.real_name as sender_name FROM message m LEFT JOIN sys_user u ON m.sender_id = u.id WHERE m.receiver_id = {receiverId} ORDER BY m.create_time DESC")
    List<Message> selectByReceiverId(@Param("receiverId") Long receiverId);
}