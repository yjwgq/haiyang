package com.ocean.controller;

import com.ocean.annotation.SysLogAnnotation;
import com.ocean.common.ApiResponse;
import com.ocean.model.News;
import com.ocean.service.NewsService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/news")
public class NewsController {

    @Resource
    private NewsService service;

    @GetMapping("/page")
    public ApiResponse<Map<String, Object>> page(@RequestParam(value = "keywords", required = false) String keywords,
                                                 @RequestParam(value = "sort", required = false) String sort,
                                                 @RequestParam(value = "order", required = false) String order,
                                                 @RequestParam(value = "page", defaultValue = "1") int page,
                                                 @RequestParam(value = "limit", defaultValue = "10") int limit) {
        return ApiResponse.success(service.page(keywords, sort, order, page, limit));
    }

    @GetMapping("/detail/{id}")
    public ApiResponse<News> detail(@PathVariable("id") Long id) {
        return ApiResponse.success(service.detail(id));
    }

    @SysLogAnnotation("发布新闻资讯")
    @PostMapping("/add")
    public ApiResponse<Void> add(@RequestBody News n) {
        service.add(n);
        return ApiResponse.success(null);
    }

    @SysLogAnnotation("修改新闻资讯")
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody News n) {
        service.update(n);
        return ApiResponse.success(null);
    }

    @SysLogAnnotation("删除新闻资讯")
    @PostMapping("/delete")
    public ApiResponse<Void> delete(@RequestBody List<Long> ids) {
        service.delete(ids);
        return ApiResponse.success(null);
    }
}

