package com.thesis.fridge.receipt.controller;

import com.thesis.fridge.receipt.ShopParsing.Shop;
import com.thesis.fridge.receipt.dto.ReceiptDto;
import com.thesis.fridge.receipt.ocr.Services.OcrService;
import com.thesis.fridge.receipt.service.ReceiptService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequiredArgsConstructor
public class ReceiptController {
    private final ReceiptService receiptService;
    private final OcrService ocrService;

    @PostMapping("/receipt-data/household/{householdId}")
    public ResponseEntity<ReceiptDto> provideReceiptData(@PathVariable("householdId") String householdId,
                                                   @RequestBody ReceiptDto receiptDto) {
        return ResponseEntity.ok(receiptService.editAndSaveProductsFromReceipt(householdId, receiptDto));
    }

    @PostMapping(value = "/process-receipt")
    public ResponseEntity<String> doOCR(@RequestParam MultipartFile file,
                                            @RequestParam Shop shop) throws IOException {
        return ResponseEntity.ok(ocrService.doOcr(file, shop));
    }
}
