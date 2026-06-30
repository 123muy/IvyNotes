package org.example.ivynotes.controller;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.annotation.ExcelProperty;
import jakarta.servlet.http.HttpServletResponse;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.example.ivynotes.aop.OperationLog;
import org.example.ivynotes.common.Result;
import org.example.ivynotes.entity.Note;
import org.example.ivynotes.entity.SysUser;
import org.example.ivynotes.mapper.NoteMapper;
import org.example.ivynotes.mapper.SysUserMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 数据导出控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/export")
public class ExportController {

    private final NoteMapper noteMapper;
    private final SysUserMapper sysUserMapper;

    public ExportController(NoteMapper noteMapper, SysUserMapper sysUserMapper) {
        this.noteMapper = noteMapper;
        this.sysUserMapper = sysUserMapper;
    }

    /**
     * 导出笔记数据为 Excel
     */
    @OperationLog("导出笔记Excel")
    @GetMapping("/notes")
    @PreAuthorize("hasAuthority('export:excel')")
    public void exportNotes(HttpServletResponse response) throws IOException {
        List<Note> notes = noteMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Note>()
                        .eq(Note::getStatus, 1)
                        .orderByDesc(Note::getCreateTime));

        List<NoteExcelVO> data = new ArrayList<>();
        for (Note note : notes) {
            NoteExcelVO vo = new NoteExcelVO();
            vo.setId(note.getId());
            vo.setTitle(note.getTitle());
            vo.setType("TEACHER".equals(note.getType()) ? "老师干货" : "学习笔记");
            vo.setSubject(note.getSubject());
            SysUser author = sysUserMapper.selectById(note.getUserId());
            vo.setAuthor(author != null ? author.getRealName() : "未知");
            vo.setStarCount(note.getStarCount());
            vo.setCommentCount(note.getCommentCount());
            vo.setViewCount(note.getViewCount());
            vo.setCreateTime(note.getCreateTime() != null
                    ? note.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
                    : "");
            data.add(vo);
        }

        String fileName = URLEncoder.encode("笔记数据导出_" +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmm"))
                + ".xlsx", StandardCharsets.UTF_8);
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + fileName);

        EasyExcel.write(response.getOutputStream(), NoteExcelVO.class)
                .sheet("笔记数据")
                .doWrite(data);
    }

    /**
     * Excel 导出 VO
     */
    @Data
    public static class NoteExcelVO {
        @ExcelProperty("ID")
        private Long id;

        @ExcelProperty("标题")
        private String title;

        @ExcelProperty("类型")
        private String type;

        @ExcelProperty("学科")
        private String subject;

        @ExcelProperty("作者")
        private String author;

        @ExcelProperty("收藏数")
        private Integer starCount;

        @ExcelProperty("评论数")
        private Integer commentCount;

        @ExcelProperty("浏览数")
        private Integer viewCount;

        @ExcelProperty("创建时间")
        private String createTime;
    }
}