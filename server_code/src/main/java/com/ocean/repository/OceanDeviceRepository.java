package com.ocean.repository;

import com.ocean.model.OceanDevice;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

@Repository
public class OceanDeviceRepository {
    @Resource
    private JdbcTemplate jdbcTemplate;

    public List<OceanDevice> list(String keywords, String sort, String order, int offset, int limit) {
        String base = "select * from ocean_device where 1=1";
        StringBuilder sql = new StringBuilder(base);
        if (keywords != null && !keywords.isEmpty()) {
            sql.append(" and (device_name like ? or device_code like ? or device_location like ?)");
        }
        if (sort == null || sort.isEmpty()) sort = "id";
        if (!"asc".equalsIgnoreCase(order)) order = "desc";
        sql.append(" order by ").append(sort).append(" ").append(order).append(" limit ?,?");
        if (keywords != null && !keywords.isEmpty()) {
            String like = "%" + keywords + "%";
            return jdbcTemplate.query(sql.toString(), new BeanPropertyRowMapper<>(OceanDevice.class), like, like, like, offset, limit);
        }
        return jdbcTemplate.query(sql.toString(), new BeanPropertyRowMapper<>(OceanDevice.class), offset, limit);
    }

    public int count(String keywords) {
        String base = "select count(1) from ocean_device where 1=1";
        StringBuilder sql = new StringBuilder(base);
        if (keywords != null && !keywords.isEmpty()) {
            sql.append(" and (device_name like ? or device_code like ? or device_location like ?)");
            String like = "%" + keywords + "%";
            return jdbcTemplate.queryForObject(sql.toString(), Integer.class, like, like, like);
        }
        return jdbcTemplate.queryForObject(sql.toString(), Integer.class);
    }

    public OceanDevice detail(Long id) {
        List<OceanDevice> list = jdbcTemplate.query("select * from ocean_device where id=?", new BeanPropertyRowMapper<>(OceanDevice.class), id);
        return list.isEmpty() ? null : list.get(0);
    }

    public void add(OceanDevice d) {
        jdbcTemplate.update("insert into ocean_device(device_code,device_name,device_location,device_status,pictures,model,description) values(?,?,?,?,?,?,?)",
                d.getDeviceCode(), d.getDeviceName(), d.getDeviceLocation(), d.getDeviceStatus(), d.getPictures(), d.getModel(), d.getDescription());
    }

    public int update(OceanDevice d) {
        return jdbcTemplate.update("update ocean_device set device_code=?,device_name=?,device_location=?,device_status=?,pictures=?,model=?,description=? where id=?",
                d.getDeviceCode(), d.getDeviceName(), d.getDeviceLocation(), d.getDeviceStatus(), d.getPictures(), d.getModel(), d.getDescription(), d.getId());
    }

    public int deleteBatch(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return 0;
        String inSql = String.join(",", ids.stream().map(x -> "?").toArray(String[]::new));
        return jdbcTemplate.update("delete from ocean_device where id in (" + inSql + ")", ids.toArray());
    }

    // ========== 统计相关方法 ==========

    public int count() {
        return jdbcTemplate.queryForObject("select count(1) from ocean_device", Integer.class);
    }

    public int countByStatus(String status) {
        return jdbcTemplate.queryForObject("select count(1) from ocean_device where device_status=?", Integer.class, status);
    }

    public List<java.util.Map<String, Object>> countByStatus() {
        return jdbcTemplate.queryForList("select device_status as name, count(1) as value from ocean_device group by device_status");
    }

    public List<java.util.Map<String, Object>> countByType() {
        return jdbcTemplate.queryForList("select model as name, count(1) as value from ocean_device group by model");
    }

    public List<java.util.Map<String, Object>> listForMap() {
        return jdbcTemplate.queryForList("select id, device_name as name, device_location as location, device_status as status, latitude, longitude from ocean_device");
    }
}


