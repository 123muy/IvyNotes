package org.example.ivynotes.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 统计看板 VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatsVO {
    // 基础统计
    private Long totalUsers;
    private Long totalNotes;
    private Long totalComments;
    private Long todayActive;

    // 教师工作台扩展字段
    private Long totalStudents;
    private Long activeToday;
    private String avgNotes;

    // 趋势图：最近7天的日期和数值
    private List<String> trendDates;
    private List<Integer> trendValues;

    // 班级笔记排行：班级名和笔记数
    private List<String> classRankNames;
    private List<Integer> classRankValues;

    // 学科分布：饼图数据
    private List<Map<String, Object>> subjectDistribution;
    private List<Map<String, Object>> subjectData;

    // 热门笔记 Top10
    private Object hotNotes;

    // 最近动态
    private List<Map<String, Object>> recentActivities;

    // 今日活跃学生列表
    private List<Map<String, Object>> activeStudents;
}