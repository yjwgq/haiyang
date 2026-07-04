package com.ocean.service;

import com.ocean.common.BizException;
import com.ocean.model.TokenEntity;
import com.ocean.model.Users;
import com.ocean.model.Yonghu;
import com.ocean.repository.AuthRepository;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class AuthService {
    @Resource
    private AuthRepository authRepository;

    public Map<String, Object> loginAdmin(String username, String password) {
        Users u = authRepository.findUserByUsername(username);
        if (u == null || !u.getPassword().equals(password)) {
            throw new BizException(401, "用户名或密码错误");
        }
        return generateToken(u.getId(), u.getUsername(), "users", u.getRole() == null ? "管理员" : u.getRole());
    }

    public Map<String, Object> loginUser(String zhanghao, String mima) {
        Yonghu y = authRepository.findYonghuByZhanghao(zhanghao);
        if (y == null || !y.getMima().equals(mima)) {
            throw new BizException(401, "账号或密码错误");
        }
        return generateToken(y.getId(), y.getZhanghao(), "yonghu", "用户");
    }

    private Map<String, Object> generateToken(Long userId, String username, String tablename, String role) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_MONTH, 7); // 7天过期
        String tokenStr = UUID.randomUUID().toString().replace("-", "");
        TokenEntity t = new TokenEntity();
        t.setUserid(userId);
        t.setUsername(username);
        t.setTablename(tablename);
        t.setRole(role);
        t.setToken(tokenStr);
        t.setExpiratedtime(c.getTime());
        authRepository.saveToken(t);

        Map<String, Object> map = new HashMap<>();
        map.put("token", tokenStr);
        map.put("role", role);
        map.put("username", username);
        return map;
    }

    public Map<String, Object> session(String role, String token) {
        TokenEntity t = authRepository.findByToken(token);
        if (t == null) throw new BizException(401, "未登录");
        Map<String, Object> map = new HashMap<>();
        map.put("userid", t.getUserid());
        map.put("username", t.getUsername());
        map.put("role", t.getRole());
        return map;
    }

    public void logout(String token) {
        authRepository.deleteByToken(token);
    }
}


