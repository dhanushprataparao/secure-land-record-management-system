package com.slrms.service;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Path;

public interface FileStorageService {

    StoredFile store(MultipartFile file) throws IOException;

    Resource loadAsResource(String fileName) throws IOException;

    void delete(String fileName) throws IOException;

    Path getStorageLocation();

    record StoredFile(String originalFilename, String storedFilename, String contentType, long size, String sha256Hash) {}
}
