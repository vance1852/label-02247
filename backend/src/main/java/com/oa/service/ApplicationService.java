package com.oa.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.common.PageResult;
import com.oa.entity.Application;
import com.oa.mapper.ApplicationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
public class ApplicationService {
    private final ApplicationMapper applicationMapper;

    public PageResult<Application> pageList(Long userId, String status, int page, int size) {
        Page<Application> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Application> wrapper = new LambdaQueryWrapper<Application>()
                .eq(Application::getUserId, userId)
                .eq(StringUtils.hasText(status), Application::getStatus, status)
                .orderByDesc(Application::getCreateTime);
        Page<Application> result = applicationMapper.selectPage(pageParam, wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    public void create(Application application) {
        application.setCode(generateCode());
        application.setStatus("pending");
        applicationMapper.insert(application);
    }

    public Application getById(Long id) {
        return applicationMapper.selectById(id);
    }

    public void cancel(Long id) {
        Application app = applicationMapper.selectById(id);
        if (app != null && "pending".equals(app.getStatus())) {
            applicationMapper.deleteById(id);
        }
    }

    private String generateCode() {
        String prefix = "AP" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        Long count = applicationMapper.selectCount(new LambdaQueryWrapper<Application>()
                .likeRight(Application::getCode, prefix));
        return prefix + String.format("%03d", count + 1);
    }
}
