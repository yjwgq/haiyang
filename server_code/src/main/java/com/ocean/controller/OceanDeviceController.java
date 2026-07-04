package com.ocean.controller;

import com.ocean.annotation.SysLogAnnotation;
import com.ocean.common.ApiResponse;
import com.ocean.model.OceanDevice;
import com.ocean.service.OceanDeviceService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/ocean_device")
public class OceanDeviceController {

    @Resource
    private OceanDeviceService service;

    @GetMapping("/page")
    public ApiResponse<Map<String, Object>> page(@RequestParam(value = "keywords", required = false) String keywords,
                                                 @RequestParam(value = "sort", required = false) String sort,
                                                 @RequestParam(value = "order", required = false) String order,
                                                 @RequestParam(value = "page", defaultValue = "1") int page,
                                                 @RequestParam(value = "limit", defaultValue = "10") int limit) {
        return ApiResponse.success(service.page(keywords, sort, order, page, limit));
    }

    @GetMapping("/detail/{id}")
    public ApiResponse<OceanDevice> detail(@PathVariable("id") Long id) {
        return ApiResponse.success(service.detail(id));
    }

    @SysLogAnnotation("新增海洋设备")
    @PostMapping("/add")
    public ApiResponse<Void> add(@RequestBody OceanDevice d) {
        service.add(d);
        return ApiResponse.success(null);
    }

    @SysLogAnnotation("修改海洋设备")
    @PostMapping("/update")
    public ApiResponse<Void> update(@RequestBody OceanDevice d) {
        service.update(d);
        return ApiResponse.success(null);
    }

    @SysLogAnnotation("删除海洋设备")
    @PostMapping("/delete")
    public ApiResponse<Void> delete(@RequestBody List<Long> ids) {
        service.delete(ids);
        return ApiResponse.success(null);
    }
}


