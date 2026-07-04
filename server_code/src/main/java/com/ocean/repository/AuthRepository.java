package com.ocean.repository;

import com.ocean.model.TokenEntity;
import com.ocean.model.Users;
import com.ocean.model.Yonghu;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

@Repository
public class AuthRepository {
    @Resource
    private JdbcTemplate jdbcTemplate;

    public Users findUserByUsername(String username) {
        List<Users> list = jdbcTemplate.query("select * from users where username=?", new BeanPropertyRowMapper<>(Users.class), username);
        return list.isEmpty() ? null : list.get(0);
    }

    public Yonghu findYonghuByZhanghao(String zhanghao) {
        List<Yonghu> list = jdbcTemplate.query("select * from yonghu where zhanghao=?", new BeanPropertyRowMapper<>(Yonghu.class), zhanghao);
        return list.isEmpty() ? null : list.get(0);
    }

    public void saveToken(TokenEntity t) {
        jdbcTemplate.update("insert into token(userid,username,tablename,role,token,addtime,expiratedtime) values(?,?,?,?,?,?,?)",
                t.getUserid(), t.getUsername(), t.getTablename(), t.getRole(), t.getToken(), new Date(), t.getExpiratedtime());
    }

    public TokenEntity findByToken(String token) {
        List<TokenEntity> list = jdbcTemplate.query("select * from token where token=?", new BeanPropertyRowMapper<>(TokenEntity.class), token);
        return list.isEmpty() ? null : list.get(0);
    }

    public void deleteByToken(String token) {
        jdbcTemplate.update("delete from token where token=?", token);
    }

    // ========== 统计相关方法 ==========

    public int countYonghu() {
        Integer result = jdbcTemplate.queryForObject("select count(1) from yonghu", Integer.class);
        return result == null ? 0 : result;
    }
}


