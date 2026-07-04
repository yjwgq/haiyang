package com.ocean.controller;

import com.ocean.common.ApiResponse;
import com.ocean.repository.OceanDeviceRepository;
import com.ocean.repository.MissionBookingRepository;
import com.ocean.repository.MissionRecordRepository;
import com.ocean.repository.AuthRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 数据看板控制器
 */
@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    @Resource
    private OceanDeviceRepository deviceRepository;

    @Resource
    private MissionBookingRepository bookingRepository;

    @Resource
    private MissionRecordRepository recordRepository;

    @Resource
    private AuthRepository authRepository;

    /**
     * 获取统计概览数据
     */
    @GetMapping("/statistics")
    public ApiResponse<Map<String, Object>> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        // 设备统计
        stats.put("deviceTotal", deviceRepository.count());
        stats.put("deviceOnline", deviceRepository.countByStatus("在线"));
        stats.put("deviceOffline", deviceRepository.countByStatus("离线"));
        
        // 预约统计
        stats.put("bookingTotal", bookingRepository.count());
        stats.put("bookingPending", bookingRepository.countByStatus("待审核"));
        stats.put("bookingApproved", bookingRepository.countByStatus("已通过"));
        
        // 记录统计
        stats.put("recordTotal", recordRepository.count());
        
        // 用户统计
        stats.put("userTotal", authRepository.countYonghu());
        
        return ApiResponse.success(stats);
    }

    /**
     * 获取设备分布数据（用于地图展示）
     */
    @GetMapping("/device-map")
    public ApiResponse<List<Map<String, Object>>> getDeviceMap() {
        List<Map<String, Object>> devices = deviceRepository.listForMap();
        return ApiResponse.success(devices);
    }

    /**
     * 获取设备类型分布（用于饼图）
     */
    @GetMapping("/device-type-chart")
    public ApiResponse<List<Map<String, Object>>> getDeviceTypeChart() {
        List<Map<String, Object>> data = deviceRepository.countByType();
        return ApiResponse.success(data);
    }

    /**
     * 获取预约趋势数据（用于折线图）
     */
    @GetMapping("/booking-trend")
    public ApiResponse<Map<String, Object>> getBookingTrend() {
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> trendData = bookingRepository.countByDate();
        result.put("dates", trendData);
        return ApiResponse.success(result);
    }

    /**
     * 获取设备状态分布（用于柱状图）
     */
    @GetMapping("/device-status-chart")
    public ApiResponse<List<Map<String, Object>>> getDeviceStatusChart() {
        List<Map<String, Object>> data = deviceRepository.countByStatus();
        return ApiResponse.success(data);
    }
}

