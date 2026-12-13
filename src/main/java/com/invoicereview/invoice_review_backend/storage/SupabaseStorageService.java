
package com.invoicereview.invoice_review_backend.storage;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class SupabaseStorageService {

    @Value("${supabase.url}")
    private String supabaseUrl;

    @Value("${supabase.secret-key}")
    private String secretKey;

    @Value("${supabase.bucket}")
    private String bucket;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();

    public String uploadFile(
            byte[] fileBytes,
            String contentType,
            String objectPath) {

        try {
            String baseUrl = supabaseUrl.replaceAll("/+$", "");

            String encodedPath = encodePath(objectPath);

            String uploadUrl = baseUrl
                    + "/storage/v1/object/"
                    + encodeSegment(bucket)
                    + "/"
                    + encodedPath;

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(uploadUrl))
                    .timeout(Duration.ofSeconds(60))
                    .header("apikey", secretKey)
                    .header("Content-Type", contentType)
                    .POST(HttpRequest.BodyPublishers.ofByteArray(fileBytes))
                    .build();

            HttpResponse<String> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() < 200
                    || response.statusCode() >= 300) {

                throw new IllegalStateException(
                        "Supabase Storage upload failed. HTTP status: "
                                + response.statusCode()
                                + ", Response: "
                                + response.body()
                );
            }

            return objectPath;

        } catch (IOException exception) {

            throw new IllegalStateException(
                    "Unable to communicate with Supabase Storage",
                    exception
            );

        } catch (InterruptedException exception) {

            Thread.currentThread().interrupt();

            throw new IllegalStateException(
                    "Supabase Storage upload was interrupted",
                    exception
            );
        }
    }

    private String encodePath(String path) {

        return java.util.Arrays.stream(path.split("/"))
                .map(this::encodeSegment)
                .collect(java.util.stream.Collectors.joining("/"));
    }

    private String encodeSegment(String value) {

        return URLEncoder.encode(value, StandardCharsets.UTF_8)
                .replace("+", "%20");
    }


    public byte[] downloadFile(String objectPath) {

        try {
            String baseUrl = supabaseUrl.replaceAll("/+$", "");

            String downloadUrl = baseUrl
                    + "/storage/v1/object/"
                    + encodeSegment(bucket)
                    + "/"
                    + encodePath(objectPath);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(downloadUrl))
                    .timeout(Duration.ofSeconds(60))
                    .header("apikey", secretKey)
                    .GET()
                    .build();

            HttpResponse<byte[]> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofByteArray()
            );

            if (response.statusCode() < 200
                    || response.statusCode() >= 300) {

                String errorBody = new String(
                        response.body(),
                        StandardCharsets.UTF_8
                );

                throw new IllegalStateException(
                        "Supabase Storage download failed. HTTP status: "
                                + response.statusCode()
                                + ", Response: "
                                + errorBody
                );
            }

            return response.body();

        } catch (IOException exception) {

            throw new IllegalStateException(
                    "Unable to download file from Supabase Storage",
                    exception
            );

        } catch (InterruptedException exception) {

            Thread.currentThread().interrupt();

            throw new IllegalStateException(
                    "Supabase Storage download was interrupted",
                    exception
            );
        }
    }


    public void deleteFile(String objectPath) {

        try {
            String baseUrl = supabaseUrl.replaceAll("/+$", "");

            String deleteUrl = baseUrl
                    + "/storage/v1/object/"
                    + encodeSegment(bucket)
                    + "/"
                    + encodePath(objectPath);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(deleteUrl))
                    .timeout(Duration.ofSeconds(30))
                    .header("apikey", secretKey)
                    .DELETE()
                    .build();

            HttpResponse<String> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() < 200
                    || response.statusCode() >= 300) {
                throw new IllegalStateException(
                        "Supabase Storage delete failed. HTTP status: "
                                + response.statusCode()
                );
            }

        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Unable to communicate with Supabase Storage",
                    exception
            );

        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();

            throw new IllegalStateException(
                    "Supabase Storage delete was interrupted",
                    exception
            );
        }
    }

}
