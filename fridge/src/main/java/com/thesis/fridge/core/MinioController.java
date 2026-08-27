package com.thesis.fridge.core;

import io.minio.errors.ErrorResponseException;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@AllArgsConstructor
@RequestMapping("/file")
public class MinioController {
    private final MinioService minioService;

    @PostMapping
    public byte[] uploadFile(@RequestParam("file") MultipartFile file) throws IOException {
        return minioService.uploadFile(file.getOriginalFilename(), file.getBytes(), "user-pictures");
    }

    @GetMapping
    public byte[] getFile(@RequestParam("filename") String filename) throws ErrorResponseException {
        return minioService.obtainFile(filename, "user-pictures");
    }
}
