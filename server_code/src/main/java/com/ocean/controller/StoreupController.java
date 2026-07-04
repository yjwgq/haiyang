package com.ocean.controller;

import com.ocean.common.ApiResponse;
import com.ocean.model.Storeup;
import com.ocean.repository.StoreupRepository;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/storeup")
public class StoreupController {

    @Resource
    private StoreupRepository storeupRepository;

    @GetMapping("/list")
    public ApiResponse<List<Storeup>> list(
            @RequestParam(value = "tablename", required = false) String tablename,
            @RequestParam(value = "userid", required = false) Long userid,
            @RequestParam(value = "refid", required = false) Long refid) {
        List<Storeup> list = storeupRepository.list(tablename, userid, refid);
        return ApiResponse.success(list);
    }

    @PostMapping("/add")
    public ApiResponse<Void> add(@RequestBody Storeup s) {
        storeupRepository.add(s);
        return ApiResponse.success(null);
    }

    @PostMapping("/delete")
    public ApiResponse<Void> delete(@RequestBody Map<String, Object> body) {
        String tablename = (String) body.get("tablename");
        Long userid = body.get("userid") != null ? Long.valueOf(body.get("userid").toString()) : null;
        Long refid = body.get("refid") != null ? Long.valueOf(body.get("refid").toString()) : null;
        
        storeupRepository.delete(tablename, userid, refid);
        return ApiResponse.success(null);
    }
}

