package com.ocean.service;

import com.ocean.common.BizException;
import com.ocean.model.MissionRecord;
import com.ocean.repository.MissionRecordRepository;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class MissionRecordService {
    @Resource
    private MissionRecordRepository repository;

    public Map<String, Object> page(String keywords, String username, String sort, String order, int page, int limit) {
        int offset = (Math.max(page, 1) - 1) * Math.max(limit, 1);
        List<MissionRecord> rows = repository.list(keywords, username, sort, order, offset, limit);
        int total = repository.count(keywords, username);
        Map<String, Object> res = new HashMap<>();
        res.put("total", total);
        res.put("rows", rows);
        return res;
    }

    public MissionRecord detail(Long id) {
        MissionRecord r = repository.detail(id);
        if (r == null) throw new BizException(404, "记录不存在");
        return r;
    }

    public void add(MissionRecord r) {
        // 自动计算时长
        if (r.getBeginTime() != null && r.getFinishTime() != null) {
            long diffMs = r.getFinishTime().getTime() - r.getBeginTime().getTime();
            r.setDurationMin((int) (diffMs / 1000 / 60));
        }
        repository.add(r);
    }

    public void update(MissionRecord r) {
        if (r.getId() == null) throw new BizException(400, "缺少ID");
        // 重新计算时长
        if (r.getBeginTime() != null && r.getFinishTime() != null) {
            long diffMs = r.getFinishTime().getTime() - r.getBeginTime().getTime();
            r.setDurationMin((int) (diffMs / 1000 / 60));
        }
        int n = repository.update(r);
        if (n == 0) throw new BizException(404, "记录不存在");
    }

    public void delete(List<Long> ids) {
        repository.deleteBatch(ids);
    }

    public Map<String, Object> statistics() {
        return repository.statistics();
    }
}

