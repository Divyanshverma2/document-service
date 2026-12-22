package com.document.service;

import java.nio.file.Path;

import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {

    String storeFile(MultipartFile file, String subFolder);

    String storeBytes(byte[] content, String fileName, String subFolder);

    byte[] loadBytes(String storagePath);

    Path resolvePath(String storagePath);

    void deleteFile(String storagePath);
}