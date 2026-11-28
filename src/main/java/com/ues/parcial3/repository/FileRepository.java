package com.ues.parcial3.repository;

import com.ues.parcial3.domain.FileRecord;
import java.util.List;
import java.util.Optional;

public interface FileRepository {

    List<FileRecord> findAll();

    Optional<FileRecord> findById(Integer id);

    FileRecord insert(FileRecord file);
}
