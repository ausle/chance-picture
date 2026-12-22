package com.chance.picturebackend.manager;

import com.chance.picturebackend.config.CosClientConfig;
import com.chance.picturebackend.exception.BusinessException;
import com.chance.picturebackend.exception.ErrorCode;
import com.chance.picturebackend.model.dto.file.UploadPictureResult;
import com.qcloud.cos.model.PutObjectResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FileManagerTest {
    @Mock private CosManager cosManager;
    @Mock private CosClientConfig config;
    @InjectMocks private FileManager manager;

    private byte[] picture(String format) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        assertTrue(ImageIO.write(new BufferedImage(32, 18, BufferedImage.TYPE_INT_RGB), format, out));
        return out.toByteArray();
    }

    private UploadPictureResult upload(String name, byte[] data) {
        return manager.uploadPicture(new MockMultipartFile("file", name, null, data), "public/42");
    }

    @Test
    void ordinaryUploadNeedsNoCiResponse() throws Exception {
        when(config.getHost()).thenReturn("https://example.com");
        when(cosManager.putObject(anyString(), any(File.class))).thenReturn(new PutObjectResult());
        byte[] png = picture("png");
        UploadPictureResult result = upload("sample.png", png);
        assertEquals("png", result.getPicFormat());
        assertEquals(32, result.getPicWidth());
        assertEquals(18, result.getPicHeight());
        assertEquals(1.78, result.getPicScale());
        assertEquals((long) png.length, result.getPicSize());
        assertTrue(result.getUrl().startsWith("https://example.com/public/42/"));
        verify(cosManager).putObject(eq(result.getUrl().substring("https://example.com/".length())), any(File.class));
        verifyNoMoreInteractions(cosManager);
    }

    @Test
    void readsJpegAndWebpLocally() throws Exception {
        when(config.getHost()).thenReturn("https://example.com/");
        UploadPictureResult jpeg = upload("photo.JPG", picture("jpeg"));
        assertEquals("jpeg", jpeg.getPicFormat());
        assertTrue(jpeg.getUrl().startsWith("https://example.com/public/42/"));
        byte[] webp = Base64.getDecoder().decode("UklGRiIAAABXRUJQVlA4IBYAAAAwAQCdASoBAAEADsD+JaQAA3AAAAAA");
        UploadPictureResult result = upload("tiny.webp", webp);
        assertEquals("webp", result.getPicFormat());
        assertEquals(1, result.getPicWidth());
        assertEquals(1, result.getPicHeight());
    }

    @Test
    void removesTemporaryFileWhenUploadFails() throws Exception {
        when(config.getHost()).thenReturn("https://example.com");
        when(cosManager.putObject(anyString(), any(File.class))).thenThrow(new IllegalStateException("COS unavailable"));
        byte[] png = picture("png");
        BusinessException ex = assertThrows(BusinessException.class, () -> upload("sample.png", png));
        assertEquals(ErrorCode.SYSTEM_ERROR.getCode(), ex.getCode());
        ArgumentCaptor<File> temp = ArgumentCaptor.forClass(File.class);
        verify(cosManager).putObject(anyString(), temp.capture());
        assertFalse(temp.getValue().exists());
    }

    @Test
    void rejectsInvalidFilesBeforeUpload() throws Exception {
        for (byte[] data : new byte[][]{new byte[0], {1, 2, 3}, picture("jpeg"), new byte[2 * 1024 * 1024 + 1]}) {
            BusinessException ex = assertThrows(BusinessException.class, () -> upload("fake.png", data));
            assertEquals(ErrorCode.PARAMS_ERROR.getCode(), ex.getCode());
        }
        verifyNoInteractions(cosManager);
    }
}
