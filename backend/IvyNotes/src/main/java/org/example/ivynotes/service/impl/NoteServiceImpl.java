package org.example.ivynotes.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.example.ivynotes.cache.CacheService;
import org.example.ivynotes.common.BusinessException;
import org.example.ivynotes.common.ErrorCode;
import org.example.ivynotes.dto.NoteCreateParams;
import org.example.ivynotes.dto.NoteUpdateParams;
import org.example.ivynotes.entity.Note;
import org.example.ivynotes.entity.SysUser;
import org.example.ivynotes.entity.ClassInfo;
import org.example.ivynotes.mapper.NoteMapper;
import org.example.ivynotes.mapper.SysUserMapper;
import org.example.ivynotes.mapper.ClassInfoMapper;
import org.example.ivynotes.security.SecurityUtils;
import org.example.ivynotes.service.NoteService;
import org.example.ivynotes.vo.NoteVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 笔记服务实现
 */
@Slf4j
@Service
public class NoteServiceImpl implements NoteService {

    private final NoteMapper noteMapper;
    private final SysUserMapper sysUserMapper;
    private final ClassInfoMapper classInfoMapper;
    private final CacheService cacheService;

    private static final String NOTE_CACHE_KEY = "note:";
    private static final long NOTE_CACHE_TTL = 30; // 30 分钟

    public NoteServiceImpl(NoteMapper noteMapper, SysUserMapper sysUserMapper,
                           ClassInfoMapper classInfoMapper, CacheService cacheService) {
        this.noteMapper = noteMapper;
        this.sysUserMapper = sysUserMapper;
        this.classInfoMapper = classInfoMapper;
        this.cacheService = cacheService;
    }

    @Override
    public IPage<NoteVO> listNotes(int page, int size, String type, String subject, String keyword) {
        Page<Note> p = new Page<>(page, size);
        LambdaQueryWrapper<Note> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Note::getStatus, 1);
        if (StringUtils.hasText(type)) {
            wrapper.eq(Note::getType, type);
        }
        if (StringUtils.hasText(subject)) {
            wrapper.eq(Note::getSubject, subject);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Note::getTitle, keyword).or().like(Note::getSummary, keyword));
        }
        wrapper.orderByDesc(Note::getCreateTime);
        IPage<Note> notePage = noteMapper.selectPage(p, wrapper);

        // 批量加载用户和班级信息
        List<Note> records = notePage.getRecords();
        Map<Long, SysUser> userMap = batchLoadUsers(records);
        Map<Long, ClassInfo> classMap = batchLoadClasses(records);

        return notePage.convert(note -> toVO(note, userMap, classMap));
    }

    @Override
    public NoteVO getNoteById(Long id) {
        return cacheService.getWithBreakdownProtection(NOTE_CACHE_KEY + id, NOTE_CACHE_TTL * 60, () -> {
            Note note = noteMapper.selectById(id);
            if (note == null || note.getStatus() == 0) {
                return null;
            }
            Map<Long, SysUser> userMap = batchLoadUsers(List.of(note));
            Map<Long, ClassInfo> classMap = batchLoadClasses(List.of(note));
            return toVO(note, userMap, classMap);
        });
    }

    @Override
    @Transactional
    public NoteVO createNote(NoteCreateParams params) {
        Long userId = SecurityUtils.getCurrentUserId();
        Note note = new Note();
        note.setTitle(params.getTitle());
        note.setContent(params.getContent());
        note.setSummary(params.getSummary() != null ? params.getSummary() : "");
        note.setType(params.getType() != null ? params.getType() : "STUDENT");
        note.setSubject(params.getSubject());
        note.setTags(params.getTags());
        note.setCover(params.getCover());
        note.setUserId(userId);
        note.setClassId(params.getClassId());
        note.setIsPublic(params.getIsPublic() != null ? params.getIsPublic() : 1);
        note.setStarCount(0);
        note.setCommentCount(0);
        note.setViewCount(0);
        note.setStatus(1);
        noteMapper.insert(note);
        log.info("笔记发布成功: id={}, title={}", note.getId(), note.getTitle());
        Map<Long, SysUser> userMap = batchLoadUsers(List.of(note));
        Map<Long, ClassInfo> classMap = batchLoadClasses(List.of(note));
        return toVO(note, userMap, classMap);
    }

    @Override
    @Transactional
    public NoteVO updateNote(Long id, NoteUpdateParams params) {
        Note note = noteMapper.selectById(id);
        if (note == null || note.getStatus() == 0) {
            throw new BusinessException(ErrorCode.NOTE_NOT_FOUND);
        }
        Long userId = SecurityUtils.getCurrentUserId();
        if (!note.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        note.setTitle(params.getTitle());
        note.setContent(params.getContent());
        if (params.getSummary() != null) note.setSummary(params.getSummary());
        if (params.getSubject() != null) note.setSubject(params.getSubject());
        if (params.getTags() != null) note.setTags(params.getTags());
        if (params.getCover() != null) note.setCover(params.getCover());
        if (params.getClassId() != null) note.setClassId(params.getClassId());
        if (params.getIsPublic() != null) note.setIsPublic(params.getIsPublic());
        noteMapper.updateById(note);
        cacheService.evict(NOTE_CACHE_KEY + id);
        log.info("笔记更新成功: id={}", note.getId());
        Map<Long, SysUser> userMap = batchLoadUsers(List.of(note));
        Map<Long, ClassInfo> classMap = batchLoadClasses(List.of(note));
        return toVO(note, userMap, classMap);
    }

    @Override
    @Transactional
    public void deleteNote(Long id) {
        Note note = noteMapper.selectById(id);
        if (note == null || note.getStatus() == 0) {
            throw new BusinessException(ErrorCode.NOTE_NOT_FOUND);
        }
        Long userId = SecurityUtils.getCurrentUserId();
        if (!note.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        noteMapper.deleteById(id);
        cacheService.evict(NOTE_CACHE_KEY + id);
        log.info("笔记删除成功: id={}", id);
    }

    @Override
    @Transactional
    public void starNote(Long id) {
        Note note = noteMapper.selectById(id);
        if (note == null || note.getStatus() == 0) {
            throw new BusinessException(ErrorCode.NOTE_NOT_FOUND);
        }
        noteMapper.incrStarCount(id);
        cacheService.evict(NOTE_CACHE_KEY + id);
    }

    @Override
    public IPage<NoteVO> listMyNotes(int page, int size) {
        Long userId = SecurityUtils.getCurrentUserId();
        Page<Note> p = new Page<>(page, size);
        LambdaQueryWrapper<Note> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Note::getUserId, userId).eq(Note::getStatus, 1);
        wrapper.orderByDesc(Note::getCreateTime);
        IPage<Note> notePage = noteMapper.selectPage(p, wrapper);

        List<Note> records = notePage.getRecords();
        Map<Long, SysUser> userMap = batchLoadUsers(records);
        Map<Long, ClassInfo> classMap = batchLoadClasses(records);

        return notePage.convert(note -> toVO(note, userMap, classMap));
    }

    private Map<Long, SysUser> batchLoadUsers(List<Note> notes) {
        List<Long> userIds = notes.stream()
                .map(Note::getUserId).distinct().collect(Collectors.toList());
        if (userIds.isEmpty()) return Map.of();
        return sysUserMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(SysUser::getId, u -> u));
    }

    private Map<Long, ClassInfo> batchLoadClasses(List<Note> notes) {
        List<Long> classIds = notes.stream()
                .map(Note::getClassId).filter(id -> id != null).distinct().collect(Collectors.toList());
        if (classIds.isEmpty()) return Map.of();
        return classInfoMapper.selectBatchIds(classIds).stream()
                .collect(Collectors.toMap(ClassInfo::getId, c -> c));
    }

    private NoteVO toVO(Note note, Map<Long, SysUser> userMap, Map<Long, ClassInfo> classMap) {
        NoteVO vo = new NoteVO();
        BeanUtils.copyProperties(note, vo);
        SysUser author = userMap.get(note.getUserId());
        if (author != null) {
            vo.setAuthorName(author.getRealName());
            vo.setAuthorAvatar(author.getAvatar());
        }
        if (note.getClassId() != null) {
            ClassInfo cls = classMap.get(note.getClassId());
            if (cls != null) {
                vo.setClassName(cls.getName());
            }
        }
        return vo;
    }
}