package com.ocean.repository;

import com.ocean.model.MissionRecord;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class MissionRecordRepository {
    @Resource
    private JdbcTemplate jdbcTemplate;

    public List<MissionRecord> list(String keywords, String username, String sort, String order, int offset, int limit) {
        StringBuilder sql = new StringBuilder("select * from mission_record where 1=1");
        
        boolean hasKeywords = keywords != null && !keywords.isEmpty();
        boolean hasUsername = username != null && !username.isEmpty();
        
        if (hasKeywords) {
            sql.append(" and (device_code like ? or remark like ?)");
        }
        if (hasUsername) {
            sql.append(" and username=?");
        }
        
        if (sort == null || sort.isEmpty()) sort = "id";
        if (!"asc".equalsIgnoreCase(order)) order = "desc";
        sql.append(" order by ").append(sort).append(" ").append(order).append(" limit ?,?");
        
        Object[] params = buildParams(keywords, username, offset, limit);
        return jdbcTemplate.query(sql.toString(), new BeanPropertyRowMapper<>(MissionRecord.class), params);
    }

    public int count(String keywords, String username) {
        StringBuilder sql = new StringBuilder("select count(1) from mission_record where 1=1");
        
        boolean hasKeywords = keywords != null && !keywords.isEmpty();
        boolean hasUsername = username != null && !username.isEmpty();
        
        if (hasKeywords) {
            sql.append(" and (device_code like ? or remark like ?)");
        }
        if (hasUsername) {
            sql.append(" and username=?");
        }
        
        Object[] params = buildCountParams(keywords, username);
        return jdbcTemplate.queryForObject(sql.toString(), Integer.class, params);
    }

    public MissionRecord detail(Long id) {
        List<MissionRecord> list = jdbcTemplate.query("select * from mission_record where id=?", 
                new BeanPropertyRowMapper<>(MissionRecord.class), id);
        return list.isEmpty() ? null : list.get(0);
    }

    public void add(MissionRecord r) {
        jdbcTemplate.update("insert into mission_record(device_code,username,begin_time,finish_time,duration_min,remark) values(?,?,?,?,?,?)",
                r.getDeviceCode(), r.getUsername(), r.getBeginTime(), r.getFinishTime(), r.getDurationMin(), r.getRemark());
    }

    public int update(MissionRecord r) {
        return jdbcTemplate.update("update mission_record set device_code=?,username=?,begin_time=?,finish_time=?,duration_min=?,remark=? where id=?",
                r.getDeviceCode(), r.getUsername(), r.getBeginTime(), r.getFinishTime(), r.getDurationMin(), r.getRemark(), r.getId());
    }

    public int deleteBatch(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return 0;
        String inSql = String.join(",", ids.stream().map(x -> "?").toArray(String[]::new));
        return jdbcTemplate.update("delete from mission_record where id in (" + inSql + ")", ids.toArray());
    }

    public Map<String, Object> statistics() {
        Map<String, Object> result = new HashMap<>();
        
        // 总记录数
        Integer totalCount = jdbcTemplate.queryForObject("select count(1) from mission_record", Integer.class);
        result.put("totalCount", totalCount == null ? 0 : totalCount);
        
        // 总观测时长（分钟）
        Integer totalDuration = jdbcTemplate.queryForObject("select sum(duration_min) from mission_record", Integer.class);
        result.put("totalDurationMin", totalDuration == null ? 0 : totalDuration);
        
        // 按设备统计
        List<Map<String, Object>> deviceStats = jdbcTemplate.queryForList(
            "select device_code, count(1) as count, sum(duration_min) as total_duration from mission_record group by device_code order by count desc limit 10"
        );
        result.put("deviceStats", deviceStats);
        
        // 按用户统计
        List<Map<String, Object>> userStats = jdbcTemplate.queryForList(
            "select username, count(1) as count, sum(duration_min) as total_duration from mission_record group by username order by count desc limit 10"
        );
        result.put("userStats", userStats);
        
        return result;
    }

    private Object[] buildParams(String keywords, String username, int offset, int limit) {
        java.util.ArrayList<Object> list = new java.util.ArrayList<>();
        if (keywords != null && !keywords.isEmpty()) {
            String like = "%" + keywords + "%";
            list.add(like);
            list.add(like);
        }
        if (username != null && !username.isEmpty()) {
            list.add(username);
        }
        list.add(offset);
        list.add(limit);
        return list.toArray();
    }

    private Object[] buildCountParams(String keywords, String username) {
        java.util.ArrayList<Object> list = new java.util.ArrayList<>();
        if (keywords != null && !keywords.isEmpty()) {
            String like = "%" + keywords + "%";
            list.add(like);
            list.add(like);
        }
        if (username != null && !username.isEmpty()) {
            list.add(username);
        }
        return list.toArray();
    }

    // ========== 统计相关方法 ==========

    public int count() {
        Integer result = jdbcTemplate.queryForObject("select count(1) from mission_record", Integer.class);
        return result == null ? 0 : result;
    }
}

