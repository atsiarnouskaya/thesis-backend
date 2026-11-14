package com.thesis.fridge.receipt.controller;

import com.thesis.fridge.receipt.ShopParsing.Shop;
import com.thesis.fridge.receipt.dto.ReceiptDto;
import com.thesis.fridge.receipt.service.ReceiptService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/household/{householdId}")
@RequiredArgsConstructor
public class ReceiptController {
    private final ReceiptService receiptService;

    @PostMapping(value = "/process-receipt")
    public ResponseEntity<ReceiptDto> processReceipt(@PathVariable("householdId") String householdId,
                                                     @RequestParam MultipartFile file,
                                                     @RequestParam Shop shop) {
        return ResponseEntity.ok(receiptService.processReceipt(file, shop));
    }

    @PostMapping("/receipt-data")
    public ResponseEntity<ReceiptDto> provideReceiptData(@PathVariable("householdId") String householdId,
                                                   @RequestBody ReceiptDto receiptDto) {
        return ResponseEntity.ok(receiptService.editAndSaveProductsFromReceipt(householdId, receiptDto));
    }
}
