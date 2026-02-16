package com.oa.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.oa.entity.Course;
import com.oa.entity.StudyRecord;
import com.oa.mapper.CourseMapper;
import com.oa.mapper.StudyRecordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StudyRecordService {
    private final StudyRecordMapper studyRecordMapper;
    private final CourseMapper courseMapper;

    public Map<String, Object> getStats(Long userId) {
        Map<String, Object> stats = new HashMap<>();
        
        List<StudyRecord> records = studyRecordMapper.selectList(
            new LambdaQueryWrapper<StudyRecord>().eq(StudyRecord::getUserId, userId));
        
        // 累计学习时长（模拟，每个课程按进度计算）
        int totalHours = records.stream()
            .mapToInt(r -> r.getProgress() != null ? r.getProgress() / 10 : 0)
            .sum();
        
        // 已完成课程数
        long completedCourses = records.stream()
            .filter(r -> r.getProgress() != null && r.getProgress() >= 100)
            .count();
        
        stats.put("totalHours", totalHours);
        stats.put("completedCourses", completedCourses);
        stats.put("avgScore", 88); // 模拟平均分
        
        return stats;
    }

    public List<StudyRecord> getRecentRecords(Long userId, int limit) {
        List<StudyRecord> records = studyRecordMapper.selectList(
            new LambdaQueryWrapper<StudyRecord>()
                .eq(StudyRecord::getUserId, userId)
                .orderByDesc(StudyRecord::getLastStudyTime)
                .last("LIMIT " + limit));
        
        // 填充课程标题
        for (StudyRecord record : records) {
            Course course = courseMapper.selectById(record.getCourseId());
            if (course != null) {
                record.setCourseTitle(course.getTitle());
            }
        }
        return records;
    }
}
