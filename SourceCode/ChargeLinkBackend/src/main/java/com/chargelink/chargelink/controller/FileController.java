package com.chargelink.chargelink.controller;

import com.chargelink.chargelink.domain.CommonResult;
import com.chargelink.chargelink.service.FileStorageService;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@Hidden
@Tag(name = "file", description = "文件上传接口")
@RestController
@RequestMapping("/api/files")
public class FileController {

    @Autowired
    private FileStorageService fileStorageService;

    @Operation(summary = "上传文件到Azure Blob Storage")
    @PostMapping("/upload")
    public CommonResult<?> upload(@RequestParam("file") MultipartFile file,
                                  @RequestParam(value = "folder", required = false) String folder) {
        try {
            String url = fileStorageService.upload(folder, file);
            Map<String, Object> data = new HashMap<>();
            data.put("url", url);
            return CommonResult.success("上传成功", data);
        } catch (IllegalArgumentException e) {
            return CommonResult.error(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        } catch (Exception e) {
            return CommonResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "上传失败");
        }
    }
}


