package com.ocean.controller;

import com.ocean.common.ApiResponse;
import com.ocean.service.AuthService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

@RestController
public class AuthController {

    @Resource
    private AuthService authService;

    @PostMapping("/users/login")
    public ApiResponse<Map<String, Object>> adminLogin(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        return ApiResponse.success(authService.loginAdmin(username, password));
    }

    @GetMapping("/users/login")
    public ApiResponse<Map<String, Object>> adminLoginGet(@RequestParam String username, @RequestParam String password) {
        return ApiResponse.success(authService.loginAdmin(username, password));
    }

    @PostMapping("/yonghu/login")
    public ApiResponse<Map<String, Object>> userLogin(@RequestBody Map<String, String> body) {
        String zhanghao = body.get("zhanghao");
        String mima = body.get("mima");
        return ApiResponse.success(authService.loginUser(zhanghao, mima));
    }

    @GetMapping("/yonghu/login")
    public ApiResponse<Map<String, Object>> userLoginGet(@RequestParam String username, @RequestParam String password) {
        return ApiResponse.success(authService.loginUser(username, password));
    }

    @GetMapping("/{role}/session")
    public ApiResponse<Map<String, Object>> session(@PathVariable("role") String role, @RequestHeader("token") String token) {
        return ApiResponse.success(authService.session(role, token));
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(@RequestHeader("token") String token) {
        authService.logout(token);
        return ApiResponse.success(null);
    }
}


