package com.packaguardAI.storage;


import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Iterator;
import java.util.Locale;
import java.util.UUID;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.packaguardAI.exceptions.ResourceNotFoundException;

import jakarta.annotation.PostConstruct;

@Service
public class ImageStorageService {

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    private static final long MAX_IMAGE_PIXELS = 40_000_000L;

    private final Path storageLocation;

    public ImageStorageService(
            @Value("${app.storage.location:./uploads}")
            String storagePath) {

        this.storageLocation = Paths.get(storagePath)
                .toAbsolutePath()
                .normalize();
    }

    // Create storage folder when application starts
    @PostConstruct
    public void initializeStorage() {

        try {

            Files.createDirectories(
                    storageLocation.resolve("verifications")
            );

        } catch (IOException exception) {

            throw new IllegalStateException(
                    "Unable to initialize image storage",
                    exception
            );
        }
    }

    // Validate and save verification image
    public String storeVerificationImage(MultipartFile file) {

        if (file == null || file.isEmpty()) {

            throw new IllegalArgumentException(
                    "Please select an image"
            );
        }

        if (file.getSize() > MAX_FILE_SIZE) {

            throw new IllegalArgumentException(
                    "Image size cannot exceed 5 MB"
            );
        }

        try {

            String extension = validateAndGetExtension(file);

            String filename = UUID.randomUUID() + "." + extension;

            String storageKey = "verifications/" + filename;

            Path destination = storageLocation
                    .resolve(storageKey)
                    .normalize();

            if (!destination.startsWith(storageLocation)) {

                throw new IllegalArgumentException(
                        "Invalid file location"
                );
            }

            Files.copy(
                    file.getInputStream(),
                    destination
            );

            return storageKey;

        } catch (IOException exception) {

            throw new IllegalStateException(
                    "Unable to save verification image",
                    exception
            );
        }
    }

    // Check actual image format and dimensions
    private String validateAndGetExtension(MultipartFile file)
            throws IOException {

        try (ImageInputStream input = ImageIO.createImageInputStream(
                file.getInputStream())) {

            if (input == null) {

                throw new IllegalArgumentException(
                        "Invalid image file"
                );
            }

            Iterator<ImageReader> readers =
                    ImageIO.getImageReaders(input);

            if (!readers.hasNext()) {

                throw new IllegalArgumentException(
                        "Only JPEG and PNG images are supported"
                );
            }

            ImageReader reader = readers.next();

            try {

                reader.setInput(input, true, true);

                String format = reader.getFormatName()
                        .toLowerCase(Locale.ROOT);

                String extension;

                if (format.equals("jpeg") || format.equals("jpg")) {

                    extension = "jpg";

                } else if (format.equals("png")) {

                    extension = "png";

                } else {

                    throw new IllegalArgumentException(
                            "Only JPEG and PNG images are supported"
                    );
                }

                int width = reader.getWidth(0);
                int height = reader.getHeight(0);

                if (width <= 0 || height <= 0 ||
                        (long) width * height > MAX_IMAGE_PIXELS) {

                    throw new IllegalArgumentException(
                            "Image dimensions are too large or invalid"
                    );
                }

                return extension;

            } finally {

                reader.dispose();
            }
        }
    }

    // Retrieve stored image
    public Resource loadImage(String storageKey) {

        if (storageKey == null ||
                !storageKey.matches(
                        "verifications/[a-fA-F0-9-]+\\.(jpg|png)"
                )) {

            throw new IllegalArgumentException(
                    "Invalid image reference"
            );
        }

        try {

            Path filePath = storageLocation
                    .resolve(storageKey)
                    .normalize();

            if (!filePath.startsWith(storageLocation)) {

                throw new IllegalArgumentException(
                        "Invalid file location"
                );
            }

            Resource resource = new UrlResource(
                    filePath.toUri()
            );

            if (!resource.exists() || !resource.isReadable()) {

                throw new ResourceNotFoundException(
                        "Image not found"
                );
            }

            return resource;

        } catch (IOException exception) {

            throw new IllegalStateException(
                    "Unable to retrieve image",
                    exception
            );
        }
    }

    // Determine image response type
    public MediaType getMediaType(String storageKey) {

        if (storageKey.endsWith(".png")) {

            return MediaType.IMAGE_PNG;
        }

        return MediaType.IMAGE_JPEG;
    }
}