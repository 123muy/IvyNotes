package org.example.ivynotes.service;

import org.example.ivynotes.entity.Message;
import org.example.ivynotes.vo.MessageVO;
import java.util.List;

/**
 * 消息服务接口
 */
public interface MessageService {
    long getUnreadCount();
    List<MessageVO> listMessages(int page, int size);
    void markAsRead(Long id);
    void saveMessage(Message msg);
}