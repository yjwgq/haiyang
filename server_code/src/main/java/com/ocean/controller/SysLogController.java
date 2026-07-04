package com.ocean.controller;

import com.ocean.common.ApiResponse;
import com.ocean.model.SysLog;
import com.ocean.service.SysLogService;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 系统日志控制器
 */
@RestController
@RequestMapping("/syslog")
public class SysLogController {

    private final SysLogService sysLogService;

    public SysLogController(SysLogService sysLogService) {
        this.sysLogService = sysLogService;
    }

    /**
     * 分页查询
     */
    @GetMapping("/page")
    public ApiResponse<Map<String, Object>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "desc") String order,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String operation
    ) {
        Map<String, String> filters = new HashMap<>();
        if (username != null && !username.isEmpty()) {
            filters.put("username", username);
        }
        if (operation != null && !operation.isEmpty()) {
            filters.put("operation", operation);
        }

        Map<String, Object> result = sysLogService.page(page, limit, sort, order, filters);
        return ApiResponse.success(result);
    }

    /**
     * 查询详情
     */
    @GetMapping("/detail/{id}")
    public ApiResponse<SysLog> detail(@PathVariable Long id) {
        SysLog log = sysLogService.detail(id);
        if (log == null) {
            return ApiResponse.error(404, "日志不存在");
        }
        return ApiResponse.success(log);
    }

    /**
     * 删除
     */
    @PostMapping("/delete")
    public ApiResponse<String> delete(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return ApiResponse.error(400, "请选择要删除的日志");
        }
        sysLogService.delete(ids);
        return ApiResponse.success("删除成功");
    }
}

