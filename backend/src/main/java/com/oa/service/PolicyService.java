package com.oa.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.common.PageResult;
import com.oa.entity.Policy;
import com.oa.mapper.PolicyMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PolicyService {
    private final PolicyMapper policyMapper;

    public PageResult<Policy> pageList(String keyword, String category, int page, int size) {
        Page<Policy> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Policy> wrapper = new LambdaQueryWrapper<Policy>()
                .like(StringUtils.hasText(keyword), Policy::getTitle, keyword)
                .eq(StringUtils.hasText(category), Policy::getCategory, category)
                .orderByDesc(Policy::getPublishDate);
        Page<Policy> result = policyMapper.selectPage(pageParam, wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    public Policy getById(Long id) {
        Policy policy = policyMapper.selectById(id);
        if (policy != null) {
            policy.setViews(policy.getViews() + 1);
            policyMapper.updateById(policy);
        }
        return policy;
    }

    public List<String> listCategories() {
        return policyMapper.selectList(new LambdaQueryWrapper<Policy>()
                .select(Policy::getCategory)
                .groupBy(Policy::getCategory))
                .stream().map(Policy::getCategory).toList();
    }
}
