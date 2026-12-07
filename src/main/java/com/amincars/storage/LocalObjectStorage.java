package com.amincars.storage;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class LocalObjectStorage implements ObjectStorage {
    private final Path root;

    public LocalObjectStorage() {
        this("./data/media");
    }

    public LocalObjectStorage(String localDirectory) {
        this.root = Paths.get(localDirectory);
        try {
            Files.createDirectories(root);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to create local storage directory: " + root, e);
        }
    }

    @Override
    public String put(String key, byte[] data, String contentType) {
        try {
            Path p = root.resolve(key);
            Files.createDirectories(p.getParent());
            Files.write(p, data);
            return key;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public byte[] get(String key) {
        try { return Files.readAllBytes(root.resolve(key)); }
        catch (IOException e) { throw new RuntimeException(e); }
    }

    @Override
    public void delete(String key) {
        try { Files.deleteIfExists(root.resolve(key)); }
        catch (IOException e) { throw new RuntimeException(e); }
    }
}
