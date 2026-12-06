package com.reloop.api.service;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import com.reloop.api.common.ApiException;
import com.reloop.api.common.ErrorCode;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

/**
 * JPEG 画像の検証と正規化
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class JpegImages {

    /**
     * 画像の最大バイト数
     */
    private static final long MAX_BYTES = 1024L * 1024;

    /**
     * 画像の正規化
     * JPEG の形式と寸法を検証し、付加情報を除いた画像に変換する。
     *
     * @param image アップロード画像
     * @param maxEdge 最大辺
     * @param square 正方形を必須とするか
     * @param invalidError 入力画像のエラーコード
     * @return JPEG 画像
     */
    static byte[] normalize(MultipartFile image, int maxEdge, boolean square, ErrorCode invalidError) {

        if (image.isEmpty() || image.getSize() >= MAX_BYTES) {
            throw new ApiException(invalidError);
        }

        try (var input = image.getInputStream();
             ImageInputStream stream = ImageIO.createImageInputStream(input)) {
            if (stream == null) {
                throw new ApiException(invalidError);
            }
            var readers = ImageIO.getImageReaders(stream);
            if (!readers.hasNext()) {
                throw new ApiException(invalidError);
            }
            ImageReader reader = readers.next();
            try {
                reader.setInput(stream, true, true);
                if (!"JPEG".equalsIgnoreCase(reader.getFormatName())) {
                    throw new ApiException(invalidError);
                }
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                if (width < 1 || height < 1 || width > maxEdge || height > maxEdge || (square && width != height)) {
                    throw new ApiException(invalidError);
                }
                BufferedImage source = reader.read(0);
                BufferedImage normalized = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
                var graphics = normalized.createGraphics();
                try {
                    graphics.drawImage(source, 0, 0, null);
                } finally {
                    graphics.dispose();
                }
                ByteArrayOutputStream output = new ByteArrayOutputStream();
                if (!ImageIO.write(normalized, "jpeg", output)) {
                    throw new ApiException(ErrorCode.INTERNAL_ERROR);
                }
                return output.toByteArray();
            } finally {
                reader.dispose();
            }
        } catch (IOException exception) {
            throw new ApiException(invalidError);
        }
    }
}
