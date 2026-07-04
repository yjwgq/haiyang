package com.ocean.service;

import com.ocean.common.BizException;
import com.ocean.model.News;
import com.ocean.repository.NewsRepository;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class NewsService {
    @Resource
    private NewsRepository repository;

    public Map<String, Object> page(String keywords, String sort, String order, int page, int limit) {
        int offset = (Math.max(page, 1) - 1) * Math.max(limit, 1);
        List<News> rows = repository.list(keywords, sort, order, offset, limit);
        int total = repository.count(keywords);
        Map<String, Object> res = new HashMap<>();
        res.put("total", total);
        res.put("rows", rows);
        return res;
    }

    public News detail(Long id) {
        News n = repository.detail(id);
        if (n == null) throw new BizException(404, "资讯不存在");
        return n;
    }

    public void add(News n) {
        repository.add(n);
    }

    public void update(News n) {
        if (n.getId() == null) throw new BizException(400, "缺少ID");
        int count = repository.update(n);
        if (count == 0) throw new BizException(404, "资讯不存在");
    }

    public void delete(List<Long> ids) {
        repository.deleteBatch(ids);
    }
}

