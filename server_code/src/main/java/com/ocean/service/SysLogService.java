package com.ocean.service;

import com.ocean.model.SysLog;
import com.ocean.repository.SysLogRepository;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 系统日志业务层
 */
@Service
public class SysLogService {

    private final SysLogRepository sysLogRepository;

    public SysLogService(SysLogRepository sysLogRepository) {
        this.sysLogRepository = sysLogRepository;
    }

    /**
     * 保存日志
     */
    public void save(SysLog log) {
        sysLogRepository.save(log);
    }

    /**
     * 分页查询
     */
    public Map<String, Object> page(int page, int limit, String sort, String order, Map<String, String> filters) {
        // 转换过滤条件
        Map<String, Object> filterMap = new HashMap<>();
        if (filters.containsKey("username")) {
            filterMap.put("username", filters.get("username"));
        }
        if (filters.containsKey("operation")) {
            filterMap.put("operation", filters.get("operation"));
        }

        return sysLogRepository.page(page, limit, sort, order, filterMap);
    }

    /**
     * 查询详情
     */
    public SysLog detail(Long id) {
        return sysLogRepository.findById(id);
    }

    /**
     * 删除
     */
    public void delete(List<Long> ids) {
        sysLogRepository.deleteByIds(ids);
    }
}

