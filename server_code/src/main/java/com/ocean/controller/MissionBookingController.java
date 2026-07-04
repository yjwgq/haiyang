package com.ocean.controller;

import com.ocean.annotation.SysLogAnnotation;
import com.ocean.common.ApiResponse;
import com.ocean.model.MissionBooking;
import com.ocean.service.MissionBookingService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/mission_booking")
public class MissionBookingController {

    @Resource
    private MissionBookingService service;

    @GetMapping("/page")
    public ApiResponse<Map<String, Object>> page(@RequestParam(value = "keywords", required = false) String keywords,
                                                 @RequestParam(value = "username", required = false) String username,
                                                 @RequestParam(value = "status", required = false) String status,
                                                 @RequestParam(value = "sort", required = false) String sort,
                                                 @RequestParam(value = "order", required = false) String order,
                                                 @RequestParam(value = "page", defaultValue = "1") int page,
                                                 @RequestParam(value = "limit", defaultValue = "10") int limit) {
        return ApiResponse.success(service.page(keywords, username, status, sort, order, page, limit));
    }

    @GetMapping("/detail/{id}")
    public ApiResponse<MissionBooking> detail(@PathVariable("id") Long id) {
        return ApiResponse.success(service.detail(id));
    }

    @SysLogAnnotation("新增任务预约")
    @PostMapping("/add")
    public ApiResponse<Void> add(@RequestBody MissionBooking b) {
        service.add(b);
        return ApiResponse.success(null);
    }

    @SysLogAnnotation("修改任务预约")
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody MissionBooking b) {
        service.update(b);
        return ApiResponse.success(null);
    }

    @SysLogAnnotation("审核任务预约")
    @PostMapping("/audit")
    public ApiResponse<Void> audit(@RequestBody Map<String, Object> body) {
        Long id = Long.valueOf(body.get("id").toString());
        String status = body.get("status").toString();
        String reply = body.get("reply") != null ? body.get("reply").toString() : "";
        service.audit(id, status, reply);
        return ApiResponse.success(null);
    }

    @SysLogAnnotation("取消任务预约")
    @PostMapping("/cancel/{id}")
    public ApiResponse<Void> cancel(@PathVariable("id") Long id) {
        service.cancel(id);
        return ApiResponse.success(null);
    }

    @SysLogAnnotation("删除任务预约")
    @PostMapping("/delete")
    public ApiResponse<Void> delete(@RequestBody List<Long> ids) {
        service.delete(ids);
        return ApiResponse.success(null);
    }
}

