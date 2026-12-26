package com.jiaodian.jiaodian.service;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.jiaodian.jiaodian.common.BusinessException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

class ImageStorageServiceTest {
    @TempDir
    Path tempDirectory;

    @Test
    void storesImageWithGeneratedNameAndReturnsPublicUrl() throws Exception {
        byte[] pngSignature = {
            (byte) 0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a
        };
        ImageStorageService storage = new ImageStorageService(tempDirectory.toString());
        MockMultipartFile upload = new MockMultipartFile(
                "file", "not-trusted.html", "text/html", pngSignature);

        String url = storage.storeNewsImage(upload);

        assertTrue(url.matches("/api/uploads/news/[0-9a-f-]+\\.png"));
        Path storedFile = storage.getNewsImageDirectory().resolve(url.substring(url.lastIndexOf('/') + 1));
        assertArrayEquals(pngSignature, Files.readAllBytes(storedFile));
    }

    @Test
    void storesCatalogImageInItsOwnDirectory() throws Exception {
        byte[] pngSignature = {
            (byte) 0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a
        };
        ImageStorageService storage = new ImageStorageService(tempDirectory.toString());
        MockMultipartFile upload = new MockMultipartFile(
                "file", "product.png", "image/png", pngSignature);

        String url = storage.storeCatalogImage(upload);

        assertTrue(url.matches("/api/uploads/catalog/[0-9a-f-]+\\.png"));
        Path storedFile = storage.getCatalogImageDirectory().resolve(url.substring(url.lastIndexOf('/') + 1));
        assertArrayEquals(pngSignature, Files.readAllBytes(storedFile));
    }

    @Test
    void rejectsUnsupportedFileContentRegardlessOfItsName() {
        ImageStorageService storage = new ImageStorageService(tempDirectory.toString());
        MockMultipartFile upload = new MockMultipartFile(
                "file", "photo.png", "image/png", "<script>alert(1)</script>".getBytes());

        BusinessException error = assertThrows(
                BusinessException.class, () -> storage.storeNewsImage(upload));

        assertEquals(400, error.getCode());
    }

    @Test
    void rejectsEmptyUploads() {
        ImageStorageService storage = new ImageStorageService(tempDirectory.toString());
        MockMultipartFile upload = new MockMultipartFile("file", "empty.png", "image/png", new byte[0]);

        BusinessException error = assertThrows(
                BusinessException.class, () -> storage.storeNewsImage(upload));

        assertEquals(400, error.getCode());
    }
}
