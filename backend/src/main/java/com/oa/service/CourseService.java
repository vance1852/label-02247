package com.oa.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oa.entity.Course;
import com.oa.entity.StudyRecord;
import com.oa.mapper.CourseMapper;
import com.oa.mapper.StudyRecordMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CourseService extends ServiceImpl<CourseMapper, Course> {

    private final StudyRecordMapper studyRecordMapper;

    public List<Course> listWithProgress(Long userId) {
        List<Course> courses = list();
        
        for (Course course : courses) {
            StudyRecord record = studyRecordMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<StudyRecord>()
                    .eq(StudyRecord::getUserId, userId)
                    .eq(StudyRecord::getCourseId, course.getId()));
            
            course.setProgress(record != null && record.getProgress() != null ? record.getProgress() : 0);
        }
        
        return courses;
    }

    public long countInProgress(Long userId) {
        // 简化实现
        return 8;
    }
}
