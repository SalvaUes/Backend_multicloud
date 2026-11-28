package com.ues.parcial3.domain;

import java.io.InputStream;

public record DownloadedFile(FileRecord file, InputStream content) {
}
