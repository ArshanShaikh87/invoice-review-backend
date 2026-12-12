
package com.invoicereview.invoice_review_backend.validation;

import java.io.IOException;
import java.util.Locale;

import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
public class InvoiceFileValidator {

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    public String validate(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please upload a non-empty invoice file"
            );
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException(
                    "File size must not exceed 5 MB"
            );
        }

        String originalFilename = file.getOriginalFilename();

        if (originalFilename == null
                || originalFilename.isBlank()
                || originalFilename.contains("/")
                || originalFilename.contains("\\")) {
            throw new IllegalArgumentException(
                    "Invalid file name"
            );
        }

        String filename = originalFilename.toLowerCase(Locale.ROOT);

        String detectedMimeType;

        try {
            byte[] bytes = file.getBytes();

            if (isPdf(bytes)) {
                detectedMimeType = "application/pdf";
            } else if (isJpeg(bytes)) {
                detectedMimeType = "image/jpeg";
            } else if (isPng(bytes)) {
                detectedMimeType = "image/png";
            } else {
                throw new IllegalArgumentException(
                        "Only valid PDF, JPEG and PNG files are allowed"
                );
            }

        } catch (IOException exception) {
            throw new IllegalArgumentException(
                    "Unable to read uploaded file",
                    exception
            );
        }

        boolean extensionMatches =
                (filename.endsWith(".pdf")
                        && detectedMimeType.equals("application/pdf"))
                        || (filename.endsWith(".jpg")
                        || filename.endsWith(".jpeg"))
                        && detectedMimeType.equals("image/jpeg")
                        || (filename.endsWith(".png")
                        && detectedMimeType.equals("image/png"));

        if (!extensionMatches) {
            throw new IllegalArgumentException(
                    "File extension does not match actual file content"
            );
        }

        return detectedMimeType;
    }

    private boolean isPdf(byte[] bytes) {
        return bytes.length >= 5
                && bytes[0] == '%'
                && bytes[1] == 'P'
                && bytes[2] == 'D'
                && bytes[3] == 'F'
                && bytes[4] == '-';
    }

    private boolean isJpeg(byte[] bytes) {
        return bytes.length >= 3
                && (bytes[0] & 0xFF) == 0xFF
                && (bytes[1] & 0xFF) == 0xD8
                && (bytes[2] & 0xFF) == 0xFF;
    }

    private boolean isPng(byte[] bytes) {
        byte[] signature = {
                (byte) 0x89, 0x50, 0x4E, 0x47,
                0x0D, 0x0A, 0x1A, 0x0A
        };

        if (bytes.length < signature.length) {
            return false;
        }

        for (int i = 0; i < signature.length; i++) {
            if (bytes[i] != signature[i]) {
                return false;
            }
        }

        return true;
    }
}
