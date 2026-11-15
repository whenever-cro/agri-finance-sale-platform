package com.rongxiaotong.controller;

import com.rongxiaotong.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/** 框架自检接口：导入 IDEA 后无需数据库即可验证运行（已在 JWT 白名单中）。 */
@RestController
@RequestMapping("/api")
public class MetaController {

    @Value("${rongxiaotong.project.name:融销通}")
    private String projectName;

    @Value("${rongxiaotong.project.version:1.0.0-SNAPSHOT}")
    private String version;

    @Value("${rongxiaotong.project.modules:}")
    private String modules;

    @GetMapping("/health")
    public Result<Map<String, Object>> health() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("status", "UP");
        data.put("time", LocalDateTime.now().toString());
        return Result.ok(data);
    }

    @GetMapping("/meta")
    public Result<Map<String, Object>> meta() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("project", projectName);
        data.put("version", version);
        data.put("architecture", "B/S · Spring Boot 2.7 + MyBatis + MySQL 8 + Redis + Vue 3");
        data.put("modules", modules);
        data.put("tables", 20);
        data.put("mappers", 16);
        data.put("services", 17);
        data.put("controllers", 16);
        data.put("endpoints", 71);
        data.put("stage", "项目框架骨架（业务实现标记 TODO）");
        return Result.ok(data);
    }
}
