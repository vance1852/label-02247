package com.oa.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.oa.entity.ServiceGuide;
import com.oa.mapper.ServiceGuideMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ServiceGuideService {
    private final ServiceGuideMapper serviceGuideMapper;

    public List<ServiceGuide> listAll() {
        return serviceGuideMapper.selectList(new LambdaQueryWrapper<ServiceGuide>()
                .orderByAsc(ServiceGuide::getCategory));
    }

    public List<ServiceGuide> listByCategory(String category) {
        return serviceGuideMapper.selectList(new LambdaQueryWrapper<ServiceGuide>()
                .eq(StringUtils.hasText(category), ServiceGuide::getCategory, category));
    }

    public Map<String, Long> countByCategory() {
        List<ServiceGuide> all = serviceGuideMapper.selectList(null);
        return all.stream().collect(Collectors.groupingBy(ServiceGuide::getCategory, Collectors.counting()));
    }

    public ServiceGuide getById(Long id) {
        return serviceGuideMapper.selectById(id);
    }
}
