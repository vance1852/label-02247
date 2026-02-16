package com.oa.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oa.common.PageResult;
import com.oa.entity.Notice;
import com.oa.mapper.NoticeMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Slf4j
@Service
public class NoticeService extends ServiceImpl<NoticeMapper, Notice> {

    public PageResult<Notice> pageList(String keyword, int page, int size) {
        LambdaQueryWrapper<Notice> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Notice::getTitle, keyword);
        }
        wrapper.orderByDesc(Notice::getIsTop)
               .orderByDesc(Notice::getCreateTime);

        Page<Notice> pageResult = page(new Page<>(page, size), wrapper);
        return PageResult.of(pageResult.getRecords(), pageResult.getTotal(), page, size);
    }

    public List<Notice> getLatest(int limit) {
        return lambdaQuery()
                .orderByDesc(Notice::getIsTop)
                .orderByDesc(Notice::getCreateTime)
                .last("LIMIT " + limit)
                .list();
    }

    public Notice getDetail(Long id) {
        Notice notice = getById(id);
        if (notice != null) {
            // 增加阅读次数
            notice.setViews(notice.getViews() + 1);
            updateById(notice);
        }
        return notice;
    }

    public void createNotice(Notice notice) {
        save(notice);
        log.info("创建公告: {}", notice.getTitle());
    }

    public long countUnread() {
        // 简化实现，实际应该关联用户已读记录
        return count();
    }
}
