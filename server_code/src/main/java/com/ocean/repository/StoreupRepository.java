package com.ocean.repository;

import com.ocean.model.Storeup;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

@Repository
public class StoreupRepository {
    @Resource
    private JdbcTemplate jdbcTemplate;

    public List<Storeup> list(String tablename, Long userid, Long refid) {
        StringBuilder sql = new StringBuilder("select * from storeup where 1=1");
        
        java.util.ArrayList<Object> params = new java.util.ArrayList<>();
        
        if (tablename != null && !tablename.isEmpty()) {
            sql.append(" and tablename=?");
            params.add(tablename);
        }
        if (userid != null) {
            sql.append(" and userid=?");
            params.add(userid);
        }
        if (refid != null) {
            sql.append(" and refid=?");
            params.add(refid);
        }
        
        sql.append(" order by id desc");
        
        return jdbcTemplate.query(sql.toString(), new BeanPropertyRowMapper<>(Storeup.class), params.toArray());
    }

    public void add(Storeup s) {
        jdbcTemplate.update("insert into storeup(userid,refid,tablename,name,picture,inteltype) values(?,?,?,?,?,?)",
                s.getUserid(), s.getRefid(), s.getTablename(), s.getName(), s.getPicture(), s.getInteltype());
    }

    public int delete(String tablename, Long userid, Long refid) {
        return jdbcTemplate.update("delete from storeup where tablename=? and userid=? and refid=?", 
                tablename, userid, refid);
    }
}

