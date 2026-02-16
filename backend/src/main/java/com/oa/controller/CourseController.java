package com.oa.controller;

import com.oa.common.Result;
import com.oa.entity.Course;
import com.oa.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/study/course")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;

    @GetMapping("/list")
    public Result<List<Course>> list(@RequestAttribute("userId") Long userId) {
        List<Course> courses = courseService.listWithProgress(userId);
        return Result.success(courses);
    }

    @GetMapping("/{id}")
    public Result<Course> detail(@PathVariable Long id) {
        Course course = courseService.getById(id);
        return Result.success(course);
    }
}
