package com.ocean.repository;

import com.ocean.model.News;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;

@Repository
public class NewsRepository {
    @Resource
    private JdbcTemplate jdbcTemplate;

    public List<News> list(String keywords, String sort, String order, int offset, int limit) {
        StringBuilder sql = new StringBuilder("select * from news where 1=1");
        
        if (keywords != null && !keywords.isEmpty()) {
            sql.append(" and (title like ? or introduction like ?)");
        }
        
        if (sort == null || sort.isEmpty()) sort = "id";
        if (!"asc".equalsIgnoreCase(order)) order = "desc";
        sql.append(" order by ").append(sort).append(" ").append(order).append(" limit ?,?");
        
        if (keywords != null && !keywords.isEmpty()) {
            String like = "%" + keywords + "%";
            return jdbcTemplate.query(sql.toString(), new BeanPropertyRowMapper<>(News.class), like, like, offset, limit);
        }
        return jdbcTemplate.query(sql.toString(), new BeanPropertyRowMapper<>(News.class), offset, limit);
    }

    public int count(String keywords) {
        StringBuilder sql = new StringBuilder("select count(1) from news where 1=1");
        if (keywords != null && !keywords.isEmpty()) {
            sql.append(" and (title like ? or introduction like ?)");
            String like = "%" + keywords + "%";
            return jdbcTemplate.queryForObject(sql.toString(), Integer.class, like, like);
        }
        return jdbcTemplate.queryForObject(sql.toString(), Integer.class);
    }

    public News detail(Long id) {
        List<News> list = jdbcTemplate.query("select * from news where id=?", new BeanPropertyRowMapper<>(News.class), id);
        return list.isEmpty() ? null : list.get(0);
    }

    public void add(News n) {
        jdbcTemplate.update("insert into news(title,introduction,picture,content) values(?,?,?,?)",
                n.getTitle(), n.getIntroduction(), n.getPicture(), n.getContent());
    }

    public int update(News n) {
        return jdbcTemplate.update("update news set title=?,introduction=?,picture=?,content=? where id=?",
                n.getTitle(), n.getIntroduction(), n.getPicture(), n.getContent(), n.getId());
    }

    public int deleteBatch(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return 0;
        String inSql = String.join(",", ids.stream().map(x -> "?").toArray(String[]::new));
        return jdbcTemplate.update("delete from news where id in (" + inSql + ")", ids.toArray());
    }
}

