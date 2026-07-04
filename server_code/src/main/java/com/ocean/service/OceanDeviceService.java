package com.ocean.service;

import com.ocean.common.BizException;
import com.ocean.model.OceanDevice;
import com.ocean.repository.OceanDeviceRepository;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class OceanDeviceService {
    @Resource
    private OceanDeviceRepository repository;

    public Map<String, Object> page(String keywords, String sort, String order, int page, int limit) {
        int offset = (Math.max(page, 1) - 1) * Math.max(limit, 1);
        List<OceanDevice> rows = repository.list(keywords, sort, order, offset, limit);
        int total = repository.count(keywords);
        Map<String, Object> res = new HashMap<>();
        res.put("total", total);
        res.put("rows", rows);
        return res;
    }

    public OceanDevice detail(Long id) {
        OceanDevice d = repository.detail(id);
        if (d == null) throw new BizException(404, "设备不存在");
        return d;
    }

    public void add(OceanDevice d) {
        repository.add(d);
    }

    public void update(OceanDevice d) {
        if (d.getId() == null) throw new BizException(400, "缺少ID");
        int n = repository.update(d);
        if (n == 0) throw new BizException(404, "设备不存在");
    }

    public void delete(List<Long> ids) {
        repository.deleteBatch(ids);
    }
}


