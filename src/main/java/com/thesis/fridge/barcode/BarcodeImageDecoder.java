package com.thesis.fridge.barcode;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.DecodeHintType;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.NotFoundException;
import com.google.zxing.Result;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.GlobalHistogramBinarizer;
import com.google.zxing.common.HybridBinarizer;
import com.thesis.fridge.core.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
public class BarcodeImageDecoder {

    private static final List<BarcodeFormat> PRODUCT_BARCODE_FORMATS = List.of(
            BarcodeFormat.EAN_13,
            BarcodeFormat.EAN_8,
            BarcodeFormat.UPC_A,
            BarcodeFormat.UPC_E,
            BarcodeFormat.CODE_128);

    public String decode(byte[] imageBytes) {
        if (imageBytes == null || imageBytes.length == 0) {
            throw new ApiException("Photo file is required", HttpStatus.BAD_REQUEST);
        }

        BufferedImage image = readImage(imageBytes);
        String barcode = tryDecode(image);
        if (barcode == null) {
            throw new ApiException("Could not read barcode from photo", HttpStatus.BAD_REQUEST);
        }

        String normalized = barcode.replaceAll("\\D", "");
        if (normalized.length() < 8 || normalized.length() > 14) {
            throw new ApiException("Unsupported barcode format in photo", HttpStatus.BAD_REQUEST);
        }

        return normalized;
    }

    private BufferedImage readImage(byte[] imageBytes) {
        try {
            BufferedImage image = ImageIO.read(new ByteArrayInputStream(imageBytes));
            if (image == null) {
                throw new ApiException("Unsupported image format", HttpStatus.BAD_REQUEST);
            }
            return image;
        } catch (IOException ex) {
            throw new ApiException("Could not read image file", HttpStatus.BAD_REQUEST);
        }
    }

    private String tryDecode(BufferedImage image) {
        Map<DecodeHintType, Object> hints = buildHints();

        String fromHybrid = decodeWithBinarizer(image, hints, true);
        if (fromHybrid != null) {
            return fromHybrid;
        }

        return decodeWithBinarizer(image, hints, false);
    }

    private Map<DecodeHintType, Object> buildHints() {
        Map<DecodeHintType, Object> hints = new EnumMap<>(DecodeHintType.class);
        hints.put(DecodeHintType.POSSIBLE_FORMATS, PRODUCT_BARCODE_FORMATS);
        hints.put(DecodeHintType.TRY_HARDER, Boolean.TRUE);
        hints.put(DecodeHintType.CHARACTER_SET, "UTF-8");
        return hints;
    }

    private String decodeWithBinarizer(BufferedImage image, Map<DecodeHintType, Object> hints, boolean hybrid) {
        BufferedImageLuminanceSource source = new BufferedImageLuminanceSource(image);
        BinaryBitmap bitmap = hybrid
                ? new BinaryBitmap(new HybridBinarizer(source))
                : new BinaryBitmap(new GlobalHistogramBinarizer(source));

        try {
            Result result = new MultiFormatReader().decode(bitmap, hints);
            return result.getText();
        } catch (NotFoundException ex) {
            return null;
        }
    }
}
