package com.oa.controller;

import com.oa.common.Result;
import com.oa.entity.Schedule;
import com.oa.service.ScheduleService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/oa/schedule")
@RequiredArgsConstructor
public class ScheduleController {
    private final ScheduleService scheduleService;

    @GetMapping("/month")
    public Result<List<Schedule>> listByMonth(
            @RequestAttribute("userId") Long userId,
            @RequestParam int year,
            @RequestParam int month) {
        return Result.success(scheduleService.listByMonth(userId, year, month));
    }

    @GetMapping("/date")
    public Result<List<Schedule>> listByDate(
            @RequestAttribute("userId") Long userId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        return Result.success(scheduleService.listByDate(userId, date));
    }

    @PostMapping
    public Result<Void> create(@RequestAttribute("userId") Long userId, @RequestBody Schedule schedule) {
        schedule.setUserId(userId);
        scheduleService.create(schedule);
        return Result.success();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody Schedule schedule) {
        schedule.setId(id);
        scheduleService.update(schedule);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        scheduleService.delete(id);
        return Result.success();
    }
}
