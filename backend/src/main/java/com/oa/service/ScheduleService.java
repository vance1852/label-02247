package com.oa.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.oa.entity.Schedule;
import com.oa.mapper.ScheduleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ScheduleService {
    private final ScheduleMapper scheduleMapper;

    public List<Schedule> listByMonth(Long userId, int year, int month) {
        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.plusMonths(1).minusDays(1);
        return scheduleMapper.selectList(new LambdaQueryWrapper<Schedule>()
                .eq(Schedule::getUserId, userId)
                .between(Schedule::getScheduleDate, start, end)
                .orderByAsc(Schedule::getScheduleDate)
                .orderByAsc(Schedule::getStartTime));
    }

    public List<Schedule> listByDate(Long userId, LocalDate date) {
        return scheduleMapper.selectList(new LambdaQueryWrapper<Schedule>()
                .eq(Schedule::getUserId, userId)
                .eq(Schedule::getScheduleDate, date)
                .orderByAsc(Schedule::getStartTime));
    }

    public void create(Schedule schedule) {
        scheduleMapper.insert(schedule);
    }

    public void update(Schedule schedule) {
        scheduleMapper.updateById(schedule);
    }

    public void delete(Long id) {
        scheduleMapper.deleteById(id);
    }
}
