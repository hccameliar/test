package com.hongchen.smartwarehouse.service;

import java.io.OutputStream;
import org.springframework.web.multipart.MultipartFile;

public interface BackupService {

    void exportData(OutputStream outputStream);

    void importData(MultipartFile file);
}


