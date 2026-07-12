package ru.netology.httpserver;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

public class Part {
    private final String name;
    private final String fileName;
    private final String contentType;
    private final boolean file;
    private final byte[] content;

    Part(String name, String fileName, String contentType, boolean file, byte[] content) {
        this.name = name;
        this.fileName = fileName;
        this.contentType = contentType;
        this.file = file;
        this.content = content.clone();
    }

    public String getName() {
        return name;
    }

    public String getFileName() {
        return fileName;
    }

    public String getContentType() {
        return contentType;
    }

    public boolean isFile() {
        return file;
    }

    public long getSize() {
        return content.length;
    }

    public InputStream getInputStream() {
        return new ByteArrayInputStream(content);
    }

    public String getString() {
        return getString(StandardCharsets.UTF_8);
    }

    public String getString(Charset charset) {
        return new String(content, charset);
    }
}
