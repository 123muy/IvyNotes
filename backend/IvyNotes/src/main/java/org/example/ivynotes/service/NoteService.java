package org.example.ivynotes.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.example.ivynotes.dto.NoteCreateParams;
import org.example.ivynotes.dto.NoteUpdateParams;
import org.example.ivynotes.vo.NoteVO;

/**
 * 笔记服务接口 */
public interface NoteService {
    IPage<NoteVO> listNotes(int page, int size, String type, String subject, String keyword);
    NoteVO getNoteById(Long id);
    NoteVO createNote(NoteCreateParams params);
    NoteVO updateNote(Long id, NoteUpdateParams params);
    void deleteNote(Long id);
    void starNote(Long id);
    IPage<NoteVO> listMyNotes(int page, int size);
}


