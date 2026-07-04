package com.ocean.repository;

import com.ocean.model.SysLog;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 系统日志数据访问层
 */
@Repository
public class SysLogRepository {

    private final JdbcTemplate jdbcTemplate;

    public SysLogRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * 保存日志
     */
    public void save(SysLog log) {
        String sql = "INSERT INTO syslog (username, operation, method, params, time, ip) VALUES (?, ?, ?, ?, ?, ?)";
        jdbcTemplate.update(sql, log.getUsername(), log.getOperation(), log.getMethod(),
                log.getParams(), log.getTime(), log.getIp());
    }

    /**
     * 分页查询
     */
    public Map<String, Object> page(int page, int limit, String sort, String order, Map<String, Object> filters) {
        StringBuilder sql = new StringBuilder("SELECT * FROM syslog WHERE 1=1");
        List<Object> params = new ArrayList<>();

        // 动态添加查询条件
        if (filters.containsKey("username")) {
            sql.append(" AND username LIKE ?");
            params.add(filters.get("username"));
        }
        if (filters.containsKey("operation")) {
            sql.append(" AND operation LIKE ?");
            params.add(filters.get("operation"));
        }

        // 统计总数
        String countSql = "SELECT COUNT(*) FROM (" + sql + ") AS t";
        Integer total = jdbcTemplate.queryForObject(countSql, Integer.class, params.toArray());

        // 排序和分页
        sql.append(" ORDER BY ").append(sort).append(" ").append(order);
        sql.append(" LIMIT ?, ?");
        params.add((page - 1) * limit);
        params.add(limit);

        List<SysLog> list = jdbcTemplate.query(sql.toString(), params.toArray(),
                new BeanPropertyRowMapper<>(SysLog.class));

        Map<String, Object> result = new java.util.HashMap<>();
        result.put("list", list);
        result.put("total", total != null ? total : 0);
        return result;
    }

    /**
     * 根据ID查询
     */
    public SysLog findById(Long id) {
        String sql = "SELECT * FROM syslog WHERE id = ?";
        List<SysLog> list = jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(SysLog.class), id);
        return list.isEmpty() ? null : list.get(0);
    }

    /**
     * 删除
     */
    public void deleteByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        String placeholders = String.join(",", ids.stream().map(id -> "?").toArray(String[]::new));
        String sql = "DELETE FROM syslog WHERE id IN (" + placeholders + ")";
        jdbcTemplate.update(sql, ids.toArray());
    }
}

