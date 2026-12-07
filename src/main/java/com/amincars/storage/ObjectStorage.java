package com.amincars.storage;

public interface ObjectStorage {
    String put(String key, byte[] data, String contentType);
    byte[] get(String key);
    void delete(String key);
}
