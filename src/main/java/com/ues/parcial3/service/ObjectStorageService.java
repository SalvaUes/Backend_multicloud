package com.ues.parcial3.service;

import java.io.InputStream;

public interface ObjectStorageService {

    void upload(String key, String mimeType, byte[] content);

    InputStream download(String key);
}
