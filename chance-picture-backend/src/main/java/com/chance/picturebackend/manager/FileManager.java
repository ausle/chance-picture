package com.chance.picturebackend.manager;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.RandomUtil;
import com.chance.picturebackend.config.CosClientConfig;
import com.chance.picturebackend.exception.BusinessException;
import com.chance.picturebackend.exception.ErrorCode;
import com.chance.picturebackend.exception.ThrowUtils;
import com.chance.picturebackend.model.dto.file.UploadPictureResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.Date;
import java.util.Iterator;
import java.util.Locale;

@Slf4j
@Service
public class FileManager {

    @Resource
    private CosClientConfig cosClientConfig;

    @Resource
    private CosManager cosManager;

    /**
     * 上传图片
     *
     * @param multipartFile    文件
     * @param uploadPathPrefix 上传路径前缀
     * @return
     */
    public UploadPictureResult uploadPicture(MultipartFile multipartFile, String uploadPathPrefix) {
        String suffix = validatePicture(multipartFile);
        String uploadFilename = String.format("%s_%s.%s", DateUtil.formatDate(new Date()),
                RandomUtil.randomString(16), suffix);
        // COS 对象键不加前导斜杠，拼接访问地址时统一添加。
        String uploadPath = uploadPathPrefix + "/" + uploadFilename;
        File file = null;
        try {
            file = File.createTempFile("picture-", "." + suffix);
            multipartFile.transferTo(file);

            // 普通 COS 上传不返回图片信息，先在本地读取并校验，避免无效文件上传到桶里。
            UploadPictureResult result = readPictureInfo(file, suffix);
            result.setPicName(FileUtil.mainName(multipartFile.getOriginalFilename()));
            result.setPicSize(file.length());
            result.setUrl(cosClientConfig.getHost().replaceFirst("/+$", "") + "/" + uploadPath);
            cosManager.putObject(uploadPath, file);
            return result;
        } catch (BusinessException e) {
            // 保留图片格式错误等参数异常，便于前端提示用户。
            throw e;
        } catch (Exception e) {
            log.error("图片上传失败", e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "上传失败");
        } finally {
            deleteTempFile(file);
        }
    }

    private String validatePicture(MultipartFile multipartFile) {
        ThrowUtils.throwIf(multipartFile == null || multipartFile.isEmpty(), ErrorCode.PARAMS_ERROR, "文件不能为空");
        ThrowUtils.throwIf(multipartFile.getSize() > 2 * 1024 * 1024, ErrorCode.PARAMS_ERROR, "文件大小不能超过 2MB");
        String filename = multipartFile.getOriginalFilename();
        ThrowUtils.throwIf(filename == null, ErrorCode.PARAMS_ERROR, "文件名不能为空");
        String suffix = FileUtil.getSuffix(filename).toLowerCase(Locale.ROOT);
        ThrowUtils.throwIf(!Arrays.asList("jpeg", "png", "jpg", "webp").contains(suffix),
                ErrorCode.PARAMS_ERROR, "文件类型错误");
        return suffix;
    }

    /**
     * 仅读取图片头中的格式和尺寸，避免将整张图片解码到内存。
     */
    private UploadPictureResult readPictureInfo(File file, String suffix) {
        try (ImageInputStream input = ImageIO.createImageInputStream(file)) {
            ThrowUtils.throwIf(input == null, ErrorCode.SYSTEM_ERROR, "无法读取临时文件");
            Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
            ThrowUtils.throwIf(!readers.hasNext(), ErrorCode.PARAMS_ERROR, "无法识别图片格式");
            ImageReader reader = readers.next();
            try {
                reader.setInput(input, true, true);
                String format = reader.getFormatName().toLowerCase(Locale.ROOT);
                // .jpg 和 .jpeg 都对应 JPEG 编码。
                String expectedFormat = "jpg".equals(suffix) ? "jpeg" : suffix;
                ThrowUtils.throwIf(!expectedFormat.equals(format), ErrorCode.PARAMS_ERROR, "图片格式与后缀不符");
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                ThrowUtils.throwIf(width <= 0 || height <= 0, ErrorCode.PARAMS_ERROR, "图片尺寸无效");

                UploadPictureResult result = new UploadPictureResult();
                result.setPicFormat(format);
                result.setPicWidth(width);
                result.setPicHeight(height);
                result.setPicScale(NumberUtil.round((double) width / height, 2).doubleValue());
                return result;
            } finally {
                reader.dispose();
            }
        } catch (IOException e) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "图片损坏或格式错误");
        }
    }

    /**
     * 清理临时文件
     *
     * @param file
     */
    public void deleteTempFile(File file) {
        if (file == null) {
            return;
        }
        // 删除临时文件
        boolean deleteResult = file.delete();
        if (!deleteResult) {
            log.error("file delete error, filepath = {}", file.getAbsolutePath());
        }
    }
}













