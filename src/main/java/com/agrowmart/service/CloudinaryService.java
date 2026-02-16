package com.agrowmart.service;

import com.agrowmart.exception.AuthExceptions.FileUploadException;
import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class CloudinaryService {
    private static final Logger log = LoggerFactory.getLogger(CloudinaryService.class);
    private Cloudinary cloudinary;

    @Value("${cloudinary.cloud-name}")
    private String cloudName;

    @Value("${cloudinary.api-key}")
    private String apiKey;

    @Value("${cloudinary.api-secret}")
    private String apiSecret;

    @Value("${cloudinary.folder:agrowmart}")
    private String folder;

    @PostConstruct
    private void init() {
        cloudinary = new Cloudinary(ObjectUtils.asMap(
                "cloud_name", cloudName,
                "api_key", apiKey,
                "api_secret", apiSecret,
                "secure", true
        ));
    }

    // ──────────────────────────────────────────────
    // UPLOAD IMAGE WITH VALIDATION (2 MB LIMIT)
    // ──────────────────────────────────────────────
    public String upload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new FileUploadException("File is required and cannot be empty");
        }

        String contentType = file.getContentType();
        if (contentType == null ||
                !(contentType.equals("image/png") ||
                  contentType.equals("image/jpeg") ||
                  contentType.equals("image/jpg"))) {
            throw new FileUploadException("Only PNG or JPG images are allowed");
        }

        long maxSize = 2 * 1024 * 1024; // 2MB
        if (file.getSize() > maxSize) {
            throw new FileUploadException("File too large. Maximum allowed size is 2 MB.");
        }

        try {
            Map<String, Object> options = ObjectUtils.asMap(
                    "resource_type", "image",
                    "folder", folder,
                    "overwrite", true,
                    "use_filename", true
            );

            Map uploadResult = cloudinary.uploader().upload(file.getBytes(), options);
            String secureUrl = (String) uploadResult.get("secure_url");

            if (secureUrl == null || secureUrl.isBlank()) {
                throw new FileUploadException("Upload succeeded but no secure URL returned");
            }

            log.info("Image uploaded successfully: {}", secureUrl);
            return secureUrl;

        } catch (IOException e) {
            log.error("IO error during Cloudinary upload", e);
            throw new FileUploadException("Failed to read file during upload", e);
        } catch (Exception e) {
            log.error("Cloudinary upload failed", e);
            throw new FileUploadException("Failed to upload image to Cloudinary: " + e.getMessage(), e);
        }
    }

    // ──────────────────────────────────────────────
    // DELETE IMAGE USING PUBLIC ID
    // ──────────────────────────────────────────────
    public void delete(String publicId) {
        if (publicId == null || publicId.trim().isEmpty()) {
            log.warn("Delete called with empty/null public ID - ignored");
            return;
        }

        try {
            Map result = cloudinary.uploader().destroy(publicId.trim(), ObjectUtils.emptyMap());
            String status = (String) result.get("result");

            if ("ok".equals(status)) {
                log.info("Successfully deleted image from Cloudinary: {}", publicId);
            } else {
                log.warn("Cloudinary delete returned non-ok status: {} for public_id: {}", status, publicId);
            }
        } catch (Exception e) {
            log.error("Failed to delete image from Cloudinary: {}", publicId, e);
        }
    }

    // ──────────────────────────────────────────────
    // DELETE IMAGE USING FULL URL (नवीन मेथड)
    // ──────────────────────────────────────────────
    public void deleteByUrl(String url) {
        if (url == null || url.isBlank() || !url.contains("res.cloudinary.com")) {
            log.warn("Invalid Cloudinary URL provided for deletion: {}", url);
            return;
        }

        String publicId = extractPublicId(url);
        if (publicId != null) {
            delete(publicId);
        } else {
            log.error("Could not extract public_id from URL: {}", url);
        }
    }

    // ──────────────────────────────────────────────
    // EXTRACT PUBLIC ID FROM CLOUDINARY URL (Regex आधारित सुरक्षित पद्धत)
    // ──────────────────────────────────────────────
    private String extractPublicId(String urlOrId) {
        if (urlOrId == null || urlOrId.isBlank()) return null;

        if (!urlOrId.contains("http")) {
            return urlOrId.contains(".")
                    ? urlOrId.substring(0, urlOrId.lastIndexOf('.'))
                    : urlOrId;
        }

        // Regex for Cloudinary URL pattern: /v1234567/folder/public_id.jpg
        String pattern = "\\/v\\d+\\/(.+?)\\.";
        Pattern r = Pattern.compile(pattern);
        Matcher m = r.matcher(urlOrId);

        if (m.find()) {
            return m.group(1);
        }

        // Fallback split method
        try {
            String[] parts = urlOrId.split("/upload/");
            if (parts.length > 1) {
                // Remove versioning (v12345...) and extension
                String path = parts[1].split("\\?")[0];
                if (path.contains("/")) {
                    path = path.substring(path.indexOf("/") + 1);
                }
                return path.substring(0, path.lastIndexOf('.'));
            }
        } catch (Exception e) {
            log.error("Fallback extraction failed for URL: {}", urlOrId);
        }

        return null;
    }
}