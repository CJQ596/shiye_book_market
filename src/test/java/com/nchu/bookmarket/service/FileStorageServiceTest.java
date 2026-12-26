package com.nchu.bookmarket.service;

import com.nchu.bookmarket.exception.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileStorageServiceTest {

    @TempDir
    Path tempDir;

    private FileStorageService storage;

    private static final byte[] JPEG_HEADER = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0, 0x10, 'J', 'F', 'I', 'F'};

    @BeforeEach
    void setUp() {
        storage = new FileStorageService();
        ReflectionTestUtils.setField(storage, "configuredUploadDir", tempDir.toString());
        storage.afterPropertiesSet();
    }

    @Test
    void initializationCreatesDirectoryAndCopiesSeedCovers() {
        assertTrue(Files.isDirectory(tempDir));
        assertTrue(Files.exists(tempDir.resolve("seed_01.jpg")));
        assertTrue(Files.exists(tempDir.resolve("seed_18.jpg")));
        assertEquals(tempDir.toAbsolutePath().normalize(), storage.getUploadDir());
    }

    @Test
    void validJpegIsRenamedWithUuidAndStoredOutsideWar() throws Exception {
        MockMultipartFile file = new MockMultipartFile("cover", "..\\..\\我的照片.JPG", "image/jpeg", JPEG_HEADER);
        String filename = storage.saveCover(file);
        assertTrue(filename.matches("[a-f0-9]{32}\\.jpg"), filename);
        assertFalse(filename.contains("照片"));
        assertFalse(filename.contains(".."));
        Path stored = tempDir.resolve(filename);
        assertTrue(Files.exists(stored));
        assertEquals(JPEG_HEADER.length, Files.size(stored));
        storage.deleteQuietly(filename);
        assertFalse(Files.exists(stored));
    }

    @Test
    void invalidExtensionMimeMagicAndSizeAreRejectedWithChineseMessages() {
        MockMultipartFile txt = new MockMultipartFile("cover", "notes.txt", "text/plain", "hello".getBytes(StandardCharsets.UTF_8));
        BusinessException e1 = assertThrows(BusinessException.class, () -> storage.saveCover(txt));
        assertTrue(e1.getMessage().contains("仅支持 JPG"));

        MockMultipartFile mismatch = new MockMultipartFile("cover", "cover.jpg", "image/png", JPEG_HEADER);
        BusinessException e2 = assertThrows(BusinessException.class, () -> storage.saveCover(mismatch));
        assertTrue(e2.getMessage().contains("文件类型与扩展名不一致"));

        MockMultipartFile fake = new MockMultipartFile("cover", "cover.jpg", "image/jpeg", "not an image".getBytes(StandardCharsets.UTF_8));
        BusinessException e3 = assertThrows(BusinessException.class, () -> storage.saveCover(fake));
        assertTrue(e3.getMessage().contains("文件内容不是有效的图片"));

        byte[] tooLarge = new byte[5 * 1024 * 1024 + 1];
        System.arraycopy(JPEG_HEADER, 0, tooLarge, 0, JPEG_HEADER.length);
        MockMultipartFile big = new MockMultipartFile("cover", "big.jpg", "image/jpeg", tooLarge);
        BusinessException e4 = assertThrows(BusinessException.class, () -> storage.saveCover(big));
        assertTrue(e4.getMessage().contains("5MB"));

        MockMultipartFile empty = new MockMultipartFile("cover", "empty.jpg", "image/jpeg", new byte[0]);
        BusinessException e5 = assertThrows(BusinessException.class, () -> storage.saveCover(empty));
        assertNotNull(e5.getMessage());
    }

    @Test
    void storedFilenameWhitelistBlocksTraversal() {
        assertTrue(FileStorageService.isStoredFilename("seed_01.jpg"));
        assertTrue(FileStorageService.isStoredFilename("3d0ebadf6c8f4cb1901a7e0cf65dc519.webp"));
        assertFalse(FileStorageService.isStoredFilename("../WEB-INF/web.xml"));
        assertFalse(FileStorageService.isStoredFilename("..\\web.xml"));
        assertFalse(FileStorageService.isStoredFilename("shell.jsp"));
        assertFalse(FileStorageService.isStoredFilename("sub/seed_01.jpg"));
    }
}
