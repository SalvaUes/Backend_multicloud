package com.ues.parcial3.service;

import com.ues.parcial3.domain.DownloadedFile;
import com.ues.parcial3.domain.FileRecord;
import java.util.List;

public interface FileService {

    FileRecord uploadFile(String originalName, byte[] content);

    List<FileRecord> listFiles();

    FileRecord getFile(Integer id);

    DownloadedFile downloadFile(Integer id);
}
