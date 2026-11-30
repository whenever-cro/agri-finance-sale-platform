package com.rongxiaotong.controller;

import com.rongxiaotong.common.BizUtil;
import com.rongxiaotong.common.BusinessException;
import com.rongxiaotong.common.Result;
import com.rongxiaotong.common.ResultCode;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 本地文件上传与读取：供「发布商品-封面图片」「融资申请-上传资料」从本机选择文件。
 * 文件保存在后端工作目录下的 uploads/，访问地址统一走 /api/files/**（前端 /api 代理已覆盖）。
 */
@RestController
public class FileController {

    /** 上传根目录：相对后端运行目录，换机器后自动落在新机器的 backend/uploads/ */
    private static final Path ROOT = Paths.get(System.getProperty("user.dir"), "uploads")
            .toAbsolutePath().normalize();

    /** 允许的文件类型，避免上传可执行脚本 */
    private static final Set<String> ALLOWED_EXT = new HashSet<String>(Arrays.asList(
            "jpg", "jpeg", "png", "gif", "webp", "bmp", "svg",
            "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx",
            "txt", "csv", "zip", "rar"));

    private static final Set<String> IMAGE_EXT = new HashSet<String>(Arrays.asList(
            "jpg", "jpeg", "png", "gif", "webp", "bmp", "svg"));

    /**
     * 上传一个本地文件 —— POST /api/upload（multipart/form-data，字段名 file）
     * 返回 { url, fileName, size, contentType, isImage }，url 可直接用于 img src / 资料 fileUrl。
     */
    @PostMapping("/api/upload")
    public Result<Object> upload(@RequestParam("file") MultipartFile file) {
        BizUtil.requireLogin();
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "请选择要上传的文件");
        }
        String original = file.getOriginalFilename();
        if (original == null || original.trim().isEmpty()) {
            original = "file";
        }
        original = original.replace("\\", "/");
        int slash = original.lastIndexOf('/');
        if (slash >= 0) {
            original = original.substring(slash + 1);
        }
        if (original.length() > 120) {
            original = original.substring(0, 120);
        }
        String ext = extOf(original);
        if (!ALLOWED_EXT.contains(ext)) {
            throw new BusinessException(ResultCode.BAD_REQUEST,
                    "不支持的文件类型：" + (ext.isEmpty() ? "无扩展名" : ext));
        }
        // 用随机文件名保存，避免中文名/路径穿越/覆盖问题
        String stored = UUID.randomUUID().toString().replace("-", "") + "." + ext;
        try {
            Files.createDirectories(ROOT);
            Path target = ROOT.resolve(stored).normalize();
            file.transferTo(target.toFile());
        } catch (IOException e) {
            throw new BusinessException(ResultCode.ERROR, "文件保存失败：" + e.getMessage());
        }
        Map<String, Object> data = new LinkedHashMap<String, Object>();
        data.put("url", "/api/files/" + stored);
        data.put("fileName", original);
        data.put("size", file.getSize());
        data.put("contentType", file.getContentType());
        data.put("isImage", IMAGE_EXT.contains(ext));
        return Result.ok(data);
    }

    /** 读取已上传文件 —— GET /api/files/{name}（该路径在 WebMvcConfig 中放行，供 img/link 直接访问） */
    @GetMapping("/api/files/{name:.+}")
    public ResponseEntity<byte[]> file(@PathVariable("name") String name) {
        if (name == null || !name.matches("[A-Za-z0-9._-]+") || name.contains("..")) {
            return ResponseEntity.notFound().build();
        }
        Path target = ROOT.resolve(name).normalize();
        if (!target.startsWith(ROOT) || !Files.isRegularFile(target)) {
            return ResponseEntity.notFound().build();
        }
        try {
            byte[] bytes = Files.readAllBytes(target);
            return ResponseEntity.ok()
                    .contentType(mediaTypeOf(name))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline")
                    .cacheControl(CacheControl.maxAge(7, TimeUnit.DAYS))
                    .body(bytes);
        } catch (IOException e) {
            return ResponseEntity.notFound().build();
        }
    }

    private static String extOf(String name) {
        int i = name.lastIndexOf('.');
        return i < 0 ? "" : name.substring(i + 1).toLowerCase(Locale.ROOT);
    }

    private static MediaType mediaTypeOf(String name) {
        String e = extOf(name);
        if ("jpg".equals(e) || "jpeg".equals(e)) return MediaType.IMAGE_JPEG;
        if ("png".equals(e)) return MediaType.IMAGE_PNG;
        if ("gif".equals(e)) return MediaType.IMAGE_GIF;
        if ("webp".equals(e)) return MediaType.parseMediaType("image/webp");
        if ("bmp".equals(e)) return MediaType.parseMediaType("image/bmp");
        if ("svg".equals(e)) return MediaType.parseMediaType("image/svg+xml");
        if ("pdf".equals(e)) return MediaType.APPLICATION_PDF;
        if ("zip".equals(e)) return MediaType.parseMediaType("application/zip");
        return MediaType.APPLICATION_OCTET_STREAM;
    }
}
