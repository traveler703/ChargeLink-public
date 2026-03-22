package com.chargelink.chargelink.service.impl;

import com.azure.storage.blob.BlobClient;
import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.BlobServiceClient;
import com.azure.storage.blob.BlobServiceClientBuilder;
import com.chargelink.chargelink.service.FileStorageService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.UUID;

@Service
public class AzureBlobStorageService implements FileStorageService {

    @Value("${azure.storage.connection-string}")
    private String connectionString;

    @Value("${azure.storage.container}")
    private String containerName;

    @Override
    public String upload(String folder, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("文件不能为空");
        }

        BlobServiceClient blobServiceClient = new BlobServiceClientBuilder()
                .connectionString(connectionString)
                .buildClient();

        BlobContainerClient containerClient = blobServiceClient.getBlobContainerClient(containerName);
        if (!containerClient.exists()) {
            containerClient.create();
        }

        String original = file.getOriginalFilename();
        String ext = original != null && original.contains(".") ? original.substring(original.lastIndexOf('.')) : "";
        String datePath = LocalDate.now().toString();
        String safeFolder = folder == null || folder.isEmpty() ? "uploads" : folder;
        String blobName = safeFolder + "/" + datePath + "/" + UUID.randomUUID() + ext;

        BlobClient blobClient = containerClient.getBlobClient(blobName);
        try {
            blobClient.upload(file.getInputStream(), file.getSize(), true);
        } catch (IOException e) {
            throw new RuntimeException("文件上传失败", e);
        }

        String accountName = blobServiceClient.getAccountName();
        return "https://" + accountName + ".blob.core.windows.net/" + containerName + "/" + blobName;
    }
}


