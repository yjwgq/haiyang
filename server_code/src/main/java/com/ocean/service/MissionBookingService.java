package com.ocean.service;

import com.ocean.common.BizException;
import com.ocean.model.MissionBooking;
import com.ocean.repository.MissionBookingRepository;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class MissionBookingService {
    @Resource
    private MissionBookingRepository repository;

    public Map<String, Object> page(String keywords, String username, String status, String sort, String order, int page, int limit) {
        int offset = (Math.max(page, 1) - 1) * Math.max(limit, 1);
        List<MissionBooking> rows = repository.list(keywords, username, status, sort, order, offset, limit);
        int total = repository.count(keywords, username, status);
        Map<String, Object> res = new HashMap<>();
        res.put("total", total);
        res.put("rows", rows);
        return res;
    }

    public MissionBooking detail(Long id) {
        MissionBooking b = repository.detail(id);
        if (b == null) throw new BizException(404, "预约不存在");
        return b;
    }

    public void add(MissionBooking b) {
        if (b.getStatus() == null || b.getStatus().isEmpty()) {
            b.setStatus("待审核");
        }
        repository.add(b);
    }

    public void update(MissionBooking b) {
        if (b.getId() == null) throw new BizException(400, "缺少ID");
        int n = repository.update(b);
        if (n == 0) throw new BizException(404, "预约不存在");
    }

    public void audit(Long id, String status, String reply) {
        if (!"通过".equals(status) && !"拒绝".equals(status)) {
            throw new BizException(400, "状态只能为'通过'或'拒绝'");
        }
        MissionBooking b = repository.detail(id);
        if (b == null) throw new BizException(404, "预约不存在");
        if (!"待审核".equals(b.getStatus())) {
            throw new BizException(400, "当前状态不允许审核");
        }
        // 转换状态：通过 -> 已通过，拒绝 -> 已拒绝
        String finalStatus = "通过".equals(status) ? "已通过" : "已拒绝";
        int n = repository.updateStatus(id, finalStatus, reply);
        if (n == 0) throw new BizException(500, "审核失败");
    }

    public void cancel(Long id) {
        MissionBooking b = repository.detail(id);
        if (b == null) throw new BizException(404, "预约不存在");
        if ("已取消".equals(b.getStatus())) {
            throw new BizException(400, "预约已取消");
        }
        if ("拒绝".equals(b.getStatus())) {
            throw new BizException(400, "已拒绝的预约不可取消");
        }
        int n = repository.updateStatus(id, "已取消", null);
        if (n == 0) throw new BizException(500, "取消失败");
    }

    public void delete(List<Long> ids) {
        repository.deleteBatch(ids);
    }
}

