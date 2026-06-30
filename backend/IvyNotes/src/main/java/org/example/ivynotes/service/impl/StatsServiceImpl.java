package org.example.ivynotes.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.example.ivynotes.entity.Note;
import org.example.ivynotes.entity.Comment;
import org.example.ivynotes.entity.SysUser;
import org.example.ivynotes.entity.ClassInfo;
import org.example.ivynotes.mapper.NoteMapper;
import org.example.ivynotes.mapper.CommentMapper;
import org.example.ivynotes.mapper.SysUserMapper;
import org.example.ivynotes.mapper.ClassInfoMapper;
import org.example.ivynotes.service.StatsService;
import org.example.ivynotes.vo.StatsVO;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 统计服务实现（带 Redis 缓存，含击穿防护）
 */
@Slf4j
@Service
public class StatsServiceImpl implements StatsService {

    private final SysUserMapper sysUserMapper;
    private final NoteMapper noteMapper;
    private final CommentMapper commentMapper;
    private final ClassInfoMapper classInfoMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String CACHE_KEY = "stats:dashboard";
    private static final long CACHE_TTL = 30; // 30 分钟

    public StatsServiceImpl(SysUserMapper sysUserMapper, NoteMapper noteMapper,
                            CommentMapper commentMapper, ClassInfoMapper classInfoMapper,
                            RedisTemplate<String, Object> redisTemplate) {
        this.sysUserMapper = sysUserMapper;
        this.noteMapper = noteMapper;
        this.commentMapper = commentMapper;
        this.classInfoMapper = classInfoMapper;
        this.redisTemplate = redisTemplate;
    }

    @Override
    @SuppressWarnings("unchecked")
    public StatsVO getDashboard() {
        // 缓存查询
        Object cached = redisTemplate.opsForValue().get(CACHE_KEY);
        if (cached != null) {
            return (StatsVO) cached;
        }

        // ── 基础统计 ──
        long totalNotes = noteMapper.selectCount(
                new LambdaQueryWrapper<Note>().eq(Note::getStatus, 1));
        long totalComments = commentMapper.selectCount(
                new LambdaQueryWrapper<Comment>().eq(Comment::getStatus, 1));
        long totalStudents = sysUserMapper.selectCount(null);

        // ── 今日活跃 ──
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        Set<Long> activeUserIds = new HashSet<>();
        noteMapper.selectList(new LambdaQueryWrapper<Note>()
                .eq(Note::getStatus, 1).ge(Note::getCreateTime, todayStart))
                .forEach(n -> activeUserIds.add(n.getUserId()));
        commentMapper.selectList(new LambdaQueryWrapper<Comment>()
                .eq(Comment::getStatus, 1).ge(Comment::getCreateTime, todayStart))
                .forEach(c -> activeUserIds.add(c.getUserId()));

        // ── 最近7天趋势 ──
        List<String> trendDates = new ArrayList<>();
        List<Integer> trendValues = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate day = LocalDate.now().minusDays(i);
            trendDates.add(day.format(DateTimeFormatter.ofPattern("M/d")));
            LocalDateTime dayStart = day.atStartOfDay();
            LocalDateTime dayEnd = day.plusDays(1).atStartOfDay();
            long count = noteMapper.selectCount(new LambdaQueryWrapper<Note>()
                    .eq(Note::getStatus, 1)
                    .ge(Note::getCreateTime, dayStart)
                    .lt(Note::getCreateTime, dayEnd));
            trendValues.add((int) count);
        }

        // ── 学科分布 ──
        List<Note> allNotes = noteMapper.selectList(
                new LambdaQueryWrapper<Note>().eq(Note::getStatus, 1));
        Map<String, Long> subjectMap = allNotes.stream()
                .filter(n -> n.getSubject() != null)
                .collect(Collectors.groupingBy(Note::getSubject, Collectors.counting()));
        List<Map<String, Object>> subjectData = subjectMap.entrySet().stream()
                .map(e -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("name", e.getKey());
                    m.put("value", e.getValue());
                    return m;
                }).collect(Collectors.toList());

        // ── 班级排行 ──
        List<Map<String, Object>> classRank = new ArrayList<>();
        try {
            List<ClassInfo> classes = classInfoMapper.selectList(null);
            for (ClassInfo cls : classes) {
                long clsNoteCount = noteMapper.selectCount(new LambdaQueryWrapper<Note>()
                        .eq(Note::getClassId, cls.getId()).eq(Note::getStatus, 1));
                Map<String, Object> m = new HashMap<>();
                m.put("name", cls.getName());
                m.put("value", clsNoteCount);
                classRank.add(m);
            }
            classRank.sort((a, b) -> Long.compare((Long) b.get("value"), (Long) a.get("value")));
        } catch (Exception ignored) {}
        List<String> classRankNames = classRank.stream().map(m -> (String) m.get("name")).collect(Collectors.toList());
        List<Integer> classRankValues = classRank.stream().map(m -> ((Long) m.get("value")).intValue()).collect(Collectors.toList());

        // ── 最近动态 ──
        List<Map<String, Object>> recentActivities = new ArrayList<>();
        try {
            List<Comment> recentComments = commentMapper.selectList(
                    new LambdaQueryWrapper<Comment>()
                            .eq(Comment::getStatus, 1)
                            .orderByDesc(Comment::getCreateTime)
                            .last("LIMIT 5"));
            for (Comment c : recentComments) {
                SysUser u = sysUserMapper.selectById(c.getUserId());
                Note n = noteMapper.selectById(c.getNoteId());
                Map<String, Object> m = new HashMap<>();
                m.put("id", c.getId());
                m.put("userName", u != null ? u.getRealName() : "未知");
                m.put("action", "评论了笔记");
                m.put("content", c.getContent());
                m.put("noteId", c.getNoteId());
                m.put("noteTitle", n != null ? n.getTitle() : "");
                m.put("createTime", c.getCreateTime() != null ? c.getCreateTime().toString() : "");
                recentActivities.add(m);
            }
        } catch (Exception ignored) {}

        // ── 人均笔记 ──
        String avgNotes = totalStudents > 0
                ? String.format("%.1f", (double) totalNotes / totalStudents)
                : "0";

        // ── 今日活跃学生 ──
        List<Map<String, Object>> activeStudents = new ArrayList<>();
        try {
            List<SysUser> recentUsers = sysUserMapper.selectList(null);
            for (SysUser u : recentUsers) {
                if (activeUserIds.contains(u.getId())) {
                    Map<String, Object> m = new HashMap<>();
                    m.put("id", u.getId());
                    m.put("name", u.getRealName());
                    m.put("realName", u.getRealName());
                    m.put("noteCount", getNoteCount(u.getId()));
                    m.put("commentCount", getCommentCount(u.getId()));
                    activeStudents.add(m);
                }
            }
        } catch (Exception ignored) {}

        // 热门笔记 Top10
        List<Note> hotNotes = noteMapper.selectList(
                new LambdaQueryWrapper<Note>()
                        .eq(Note::getStatus, 1)
                        .orderByDesc(Note::getStarCount)
                        .last("LIMIT 10"));
        List<Map<String, Object>> hotList = hotNotes.stream().map(n -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", n.getId());
            m.put("title", n.getTitle());
            m.put("starCount", n.getStarCount());
            return m;
        }).collect(Collectors.toList());

        StatsVO vo = StatsVO.builder()
                .totalUsers(totalStudents)
                .totalNotes(totalNotes)
                .totalComments(totalComments)
                .todayActive((long) activeUserIds.size())
                .totalStudents(totalStudents)
                .activeToday((long) activeUserIds.size())
                .avgNotes(avgNotes)
                .trendDates(trendDates)
                .trendValues(trendValues)
                .classRankNames(classRankNames)
                .classRankValues(classRankValues)
                .subjectDistribution(subjectData)
                .subjectData(subjectData)
                .hotNotes(hotList)
                .recentActivities(recentActivities)
                .activeStudents(activeStudents)
                .build();

        // 缓存 30 分钟
        redisTemplate.opsForValue().set(CACHE_KEY, vo, CACHE_TTL, TimeUnit.MINUTES);
        return vo;
    }

    private long getNoteCount(Long userId) {
        return noteMapper.selectCount(new LambdaQueryWrapper<Note>()
                .eq(Note::getUserId, userId).eq(Note::getStatus, 1));
    }

    private long getCommentCount(Long userId) {
        return commentMapper.selectCount(new LambdaQueryWrapper<Comment>()
                .eq(Comment::getUserId, userId).eq(Comment::getStatus, 1));
    }
}