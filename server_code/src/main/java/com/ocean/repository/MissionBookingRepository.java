package com.ocean.repository;

import com.ocean.model.MissionBooking;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

@Repository
public class MissionBookingRepository {
    @Resource
    private JdbcTemplate jdbcTemplate;

    public List<MissionBooking> list(String keywords, String username, String status, String sort, String order, int offset, int limit) {
        StringBuilder sql = new StringBuilder("select * from mission_booking where 1=1");
        
        boolean hasKeywords = keywords != null && !keywords.isEmpty();
        boolean hasUsername = username != null && !username.isEmpty();
        boolean hasStatus = status != null && !status.isEmpty();
        
        if (hasKeywords) {
            sql.append(" and (device_code like ? or realname like ?)");
        }
        if (hasUsername) {
            sql.append(" and username=?");
        }
        if (hasStatus) {
            sql.append(" and status=?");
        }
        
        if (sort == null || sort.isEmpty()) sort = "id";
        if (!"asc".equalsIgnoreCase(order)) order = "desc";
        sql.append(" order by ").append(sort).append(" ").append(order).append(" limit ?,?");
        
        // 动态构建参数
        Object[] params = buildParams(keywords, username, status, offset, limit);
        return jdbcTemplate.query(sql.toString(), new BeanPropertyRowMapper<>(MissionBooking.class), params);
    }

    public int count(String keywords, String username, String status) {
        StringBuilder sql = new StringBuilder("select count(1) from mission_booking where 1=1");
        
        boolean hasKeywords = keywords != null && !keywords.isEmpty();
        boolean hasUsername = username != null && !username.isEmpty();
        boolean hasStatus = status != null && !status.isEmpty();
        
        if (hasKeywords) {
            sql.append(" and (device_code like ? or realname like ?)");
        }
        if (hasUsername) {
            sql.append(" and username=?");
        }
        if (hasStatus) {
            sql.append(" and status=?");
        }
        
        Object[] params = buildCountParams(keywords, username, status);
        return jdbcTemplate.queryForObject(sql.toString(), Integer.class, params);
    }

    public MissionBooking detail(Long id) {
        List<MissionBooking> list = jdbcTemplate.query("select * from mission_booking where id=?", 
                new BeanPropertyRowMapper<>(MissionBooking.class), id);
        return list.isEmpty() ? null : list.get(0);
    }

    public void add(MissionBooking b) {
        jdbcTemplate.update("insert into mission_booking(device_code,time_window,start_time,end_time,username,realname,status,reply) values(?,?,?,?,?,?,?,?)",
                b.getDeviceCode(), b.getTimeWindow(), b.getStartTime(), b.getEndTime(), 
                b.getUsername(), b.getRealname(), b.getStatus(), b.getReply());
    }

    public int update(MissionBooking b) {
        return jdbcTemplate.update("update mission_booking set device_code=?,time_window=?,start_time=?,end_time=?,username=?,realname=?,status=?,reply=? where id=?",
                b.getDeviceCode(), b.getTimeWindow(), b.getStartTime(), b.getEndTime(), 
                b.getUsername(), b.getRealname(), b.getStatus(), b.getReply(), b.getId());
    }

    public int updateStatus(Long id, String status, String reply) {
        if (reply == null) {
            return jdbcTemplate.update("update mission_booking set status=? where id=?", status, id);
        }
        return jdbcTemplate.update("update mission_booking set status=?,reply=? where id=?", status, reply, id);
    }

    public int deleteBatch(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return 0;
        String inSql = String.join(",", ids.stream().map(x -> "?").toArray(String[]::new));
        return jdbcTemplate.update("delete from mission_booking where id in (" + inSql + ")", ids.toArray());
    }

    private Object[] buildParams(String keywords, String username, String status, int offset, int limit) {
        java.util.ArrayList<Object> list = new java.util.ArrayList<>();
        if (keywords != null && !keywords.isEmpty()) {
            String like = "%" + keywords + "%";
            list.add(like);
            list.add(like);
        }
        if (username != null && !username.isEmpty()) {
            list.add(username);
        }
        if (status != null && !status.isEmpty()) {
            list.add(status);
        }
        list.add(offset);
        list.add(limit);
        return list.toArray();
    }

    private Object[] buildCountParams(String keywords, String username, String status) {
        java.util.ArrayList<Object> list = new java.util.ArrayList<>();
        if (keywords != null && !keywords.isEmpty()) {
            String like = "%" + keywords + "%";
            list.add(like);
            list.add(like);
        }
        if (username != null && !username.isEmpty()) {
            list.add(username);
        }
        if (status != null && !status.isEmpty()) {
            list.add(status);
        }
        return list.toArray();
    }

    // ========== 统计相关方法 ==========

    public int count() {
        return jdbcTemplate.queryForObject("select count(1) from mission_booking", Integer.class);
    }

    public int countByStatus(String status) {
        return jdbcTemplate.queryForObject("select count(1) from mission_booking where status=?", Integer.class, status);
    }

    public List<java.util.Map<String, Object>> countByDate() {
        return jdbcTemplate.queryForList(
            "select DATE(start_time) as date, count(1) as count from mission_booking group by DATE(start_time) order by date desc limit 30"
        );
    }
}

