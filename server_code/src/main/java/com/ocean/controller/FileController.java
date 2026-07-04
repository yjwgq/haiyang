package com.ocean.controller;

import com.ocean.common.ApiResponse;
import com.ocean.common.BizException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/file")
public class FileController {

    @Value("${ocean.upload-dir:uploads}")
    private String uploadDir;

    @Value("${server.port:8080}")
    private String serverPort;

    @PostMapping("/upload")
    public ApiResponse<Map<String, String>> upload(@RequestParam("file") MultipartFile file, HttpServletRequest request) {
        if (file.isEmpty()) {
            throw new BizException(400, "文件不能为空");
        }
        
        try {
            // 创建上传目录
            File dir = new File(uploadDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            
            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            String ext = originalFilename != null && originalFilename.contains(".") 
                    ? originalFilename.substring(originalFilename.lastIndexOf(".")) 
                    : "";
            String filename = UUID.randomUUID().toString().replace("-", "") + ext;
            
            // 保存文件
            Path path = Paths.get(uploadDir, filename);
            Files.write(path, file.getBytes());
            
            // 获取请求协议和主机名
            String scheme = request.getScheme();
            String serverName = request.getServerName();
            
            // 返回完整的文件访问路径
            String url = scheme + "://" + serverName + ":" + serverPort + "/file/download/" + filename;
            Map<String, String> result = new HashMap<>();
            result.put("filename", filename);
            result.put("url", url);
            return ApiResponse.success(result);
            
        } catch (IOException e) {
            throw new BizException(500, "文件上传失败: " + e.getMessage());
        }
    }

    @GetMapping("/download/{filename}")
    public void download(@PathVariable("filename") String filename, HttpServletResponse response) {
        File file = new File(uploadDir, filename);
        if (!file.exists()) {
            response.setStatus(404);
            return;
        }
        
        try (InputStream is = new FileInputStream(file);
             OutputStream os = response.getOutputStream()) {
            
            // 设置响应头
            String contentType = Files.probeContentType(file.toPath());
            response.setContentType(contentType != null ? contentType : "application/octet-stream");
            response.setContentLengthLong(file.length());
            
            // 写入响应
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = is.read(buffer)) != -1) {
                os.write(buffer, 0, bytesRead);
            }
            os.flush();
            
        } catch (IOException e) {
            response.setStatus(500);
        }
    }
}

