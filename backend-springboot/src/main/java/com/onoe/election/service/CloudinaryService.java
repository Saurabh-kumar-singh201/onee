package com.onoe.election.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Service
public class CloudinaryService {

    private final Cloudinary cloudinary;

    public CloudinaryService(Cloudinary cloudinary) {
        this.cloudinary = cloudinary;
    }

    @SuppressWarnings("unchecked")
    public String uploadFile(MultipartFile file) {
        try {
            Map<String, Object> options = ObjectUtils.asMap("folder", "voters");
            Map<String, Object> result = cloudinary.uploader().upload(file.getBytes(), options);
            return (String) result.get("url");
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload file to Cloudinary", e);
        }
    }

    @SuppressWarnings("unchecked")
    public String uploadFromBuffer(byte[] data) {
        try {
            Map<String, Object> options = ObjectUtils.asMap("folder", "voters");
            Map<String, Object> result = cloudinary.uploader().upload(data, options);
            return (String) result.get("url");
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload data to Cloudinary", e);
        }
    }
}
