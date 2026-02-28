package com.oa.service;

import com.oa.common.PageResult;
import com.oa.entity.Notice;
import com.oa.mapper.NoticeMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@DisplayName("公告服务测试")
class NoticeServiceTest {

    @Autowired
    private NoticeService noticeService;

    @Autowired
    private NoticeMapper noticeMapper;

    private Long testNoticeId;

    @BeforeEach
    void setUp() {
        // 创建测试数据
        Notice notice = new Notice();
        notice.setTitle("服务测试公告");
        notice.setContent("测试内容");
        notice.setAuthor("测试作者");
        notice.setDepartment("测试部门");
        notice.setIsTop(0);
        notice.setViews(0);
        noticeMapper.insert(notice);
        testNoticeId = notice.getId();
    }

    @Test
    @DisplayName("分页查询公告列表")
    void testPageList() {
        PageResult<Notice> result = noticeService.pageList(null, 1, 10);
        
        assertNotNull(result);
        assertNotNull(result.getRecords());
        assertTrue(result.getTotal() >= 0);
    }

    @Test
    @DisplayName("分页查询 - 带关键字")
    void testPageListWithKeyword() {
        PageResult<Notice> result = noticeService.pageList("服务测试", 1, 10);
        
        assertNotNull(result);
        assertTrue(result.getRecords().stream()
            .allMatch(n -> n.getTitle().contains("服务测试")));
    }

    @Test
    @DisplayName("获取最新公告")
    void testGetLatest() {
        List<Notice> notices = noticeService.getLatest(5);
        
        assertNotNull(notices);
        assertTrue(notices.size() <= 5);
    }

    @Test
    @DisplayName("获取公告详情")
    void testGetDetail() {
        Notice notice = noticeService.getDetail(testNoticeId);
        
        assertNotNull(notice);
        assertEquals("服务测试公告", notice.getTitle());
    }

    @Test
    @DisplayName("获取公告详情 - 阅读次数增加")
    void testGetDetailViewsIncrement() {
        Notice before = noticeMapper.selectById(testNoticeId);
        int initialViews = before.getViews();
        
        noticeService.getDetail(testNoticeId);
        
        Notice after = noticeMapper.selectById(testNoticeId);
        assertEquals(initialViews + 1, after.getViews());
    }

    @Test
    @DisplayName("创建公告")
    void testCreateNotice() {
        Notice notice = new Notice();
        notice.setTitle("新建公告测试");
        notice.setContent("内容");
        notice.setAuthor("作者");
        notice.setDepartment("部门");
        
        noticeService.createNotice(notice);
        
        assertNotNull(notice.getId());
    }

    @Test
    @DisplayName("统计未读数量")
    void testCountUnread() {
        long count = noticeService.countUnread();
        assertTrue(count >= 0);
    }
}
