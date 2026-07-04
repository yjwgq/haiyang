package com.ocean.controller;

import com.ocean.common.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/health")
public class HealthController {
    @GetMapping("/ping")
    public ApiResponse<String> ping() {
        return ApiResponse.success("ocean-server:ok");
    }
}


