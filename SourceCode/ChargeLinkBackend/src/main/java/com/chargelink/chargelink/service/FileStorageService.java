package com.chargelink.chargelink.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {
    String upload(String folder, MultipartFile file);
}


