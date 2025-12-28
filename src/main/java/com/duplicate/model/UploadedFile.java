package com.duplicate.model;

public class UploadedFile {
    private String fileName;
    private byte[] content;

    public UploadedFile(String fileName, byte[] content) {
        this.fileName = fileName;
        this.content = content;
    }

    public String getFileName() {
        return fileName;
    }

    public byte[] getContent() {
        return content;
    }
}
