package com.thesis.fridge.receipt.ocr.Services;

import com.thesis.fridge.receipt.ShopParsing.Shop;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface OcrService {
    String doOcr(MultipartFile file, Shop shop) throws IOException;
}
