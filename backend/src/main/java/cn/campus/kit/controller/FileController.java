package cn.campus.kit.controller;

import cn.campus.kit.common.Result;
import cn.campus.kit.security.AdminOnly;
import cn.campus.kit.service.FileService;
import cn.campus.kit.vo.*;
import jakarta.servlet.http.HttpServletResponse;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import org.springframework.http.ContentDisposition;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api")
public class FileController {
    private final FileService files;
    public FileController(FileService files) { this.files = files; }

    @PostMapping("/auth/avatar")
    public Result<UserVO> avatar(@RequestParam("file") MultipartFile file) {
        return Result.ok(files.avatar(file));
    }

    @AdminOnly
    @PostMapping("/equipment/{id}/cover")
    public Result<EquipmentVO> cover(@PathVariable long id, @RequestParam("file") MultipartFile file) {
        return Result.ok(files.cover(id, file));
    }

    @PostMapping("/loans/{id}/attachments")
    public Result<Void> attach(@PathVariable long id, @RequestParam("files") MultipartFile[] parts) {
        files.attach(id, parts);
        return Result.ok();
    }

    @GetMapping("/attachments/{id}")
    public void download(@PathVariable long id, HttpServletResponse response) throws IOException {
        send(files.download(id), false, response);
    }

    @GetMapping("/images/{key}")
    public void image(@PathVariable String key, HttpServletResponse response) throws IOException {
        send(files.image(key), true, response);
    }

    private void send(FileService.Download file, boolean inline, HttpServletResponse response) throws IOException {
        var mode = inline ? ContentDisposition.inline() : ContentDisposition.attachment();
        response.setContentType(file.type());
        response.setHeader("Content-Disposition", mode.filename(file.name(), StandardCharsets.UTF_8).build().toString());
        response.setContentLengthLong(Files.size(file.path()));
        try (OutputStream output = response.getOutputStream()) {
            Files.copy(file.path(), output);
        }
    }
}
