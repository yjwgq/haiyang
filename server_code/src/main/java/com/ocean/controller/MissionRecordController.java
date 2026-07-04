package com.ocean.controller;

import com.ocean.annotation.SysLogAnnotation;
import com.ocean.common.ApiResponse;
import com.ocean.model.MissionRecord;
import com.ocean.service.MissionRecordService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/mission_record")
public class MissionRecordController {

    @Resource
    private MissionRecordService service;

    @GetMapping("/page")
    public ApiResponse<Map<String, Object>> page(@RequestParam(value = "keywords", required = false) String keywords,
                                                 @RequestParam(value = "username", required = false) String username,
                                                 @RequestParam(value = "sort", required = false) String sort,
                                                 @RequestParam(value = "order", required = false) String order,
                                                 @RequestParam(value = "page", defaultValue = "1") int page,
                                                 @RequestParam(value = "limit", defaultValue = "10") int limit) {
        return ApiResponse.success(service.page(keywords, username, sort, order, page, limit));
    }

    @GetMapping("/detail/{id}")
    public ApiResponse<MissionRecord> detail(@PathVariable("id") Long id) {
        return ApiResponse.success(service.detail(id));
    }

    @SysLogAnnotation("新增观测记录")
    @PostMapping("/add")
    public ApiResponse<Void> add(@RequestBody MissionRecord r) {
        service.add(r);
        return ApiResponse.success(null);
    }

    @SysLogAnnotation("修改观测记录")
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody MissionRecord r) {
        service.update(r);
        return ApiResponse.success(null);
    }

    @SysLogAnnotation("删除观测记录")
    @PostMapping("/delete")
    public ApiResponse<Void> delete(@RequestBody List<Long> ids) {
        service.delete(ids);
        return ApiResponse.success(null);
    }

    @GetMapping("/statistics")
    public ApiResponse<Map<String, Object>> statistics() {
        return ApiResponse.success(service.statistics());
    }
}

