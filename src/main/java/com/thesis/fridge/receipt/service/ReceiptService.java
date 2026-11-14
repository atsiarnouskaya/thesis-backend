package com.thesis.fridge.receipt.service;

import com.thesis.fridge.auth.entities.User;
import com.thesis.fridge.auth.repository.UserInfoRepository;
import com.thesis.fridge.core.ApiException;
import com.thesis.fridge.core.SecurityUtils;
import com.thesis.fridge.receipt.ShopParsing.Shop;
import com.thesis.fridge.receipt.ShopParsing.ShopParser;
import com.thesis.fridge.receipt.ShopParsing.ShopParserFactory;
import com.thesis.fridge.receipt.dto.ReceiptDto;
import com.thesis.fridge.receipt.entity.ReceiptMap;
import com.thesis.fridge.receipt.repository.ReceiptRepository;
import lombok.RequiredArgsConstructor;
import net.sourceforge.tess4j.Tesseract;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class ReceiptService {
    private final ShopParserFactory shopParserFactory;
    private final ReceiptRepository receiptRepository;
    private final SecurityUtils utils;
    private final UserInfoRepository userInfoRepository;


    public ReceiptDto processReceipt(MultipartFile receipt, Shop shop) {
        UUID userId = utils.getCurrentUserId();
        Tesseract tesseract = new Tesseract();
        tesseract.setDatapath("Z:\\studia\\Uni\\PRACA DYPLOMOWA\\tessdata_best");
        tesseract.setLanguage("pol");
        ShopParser shopParser = shopParserFactory.getShopParser(shop);
        try {
            File tmpFile = File.createTempFile("receipt", ".jpeg").toPath().toFile();
            tmpFile.deleteOnExit();
            receipt.transferTo(tmpFile);
            String result = tesseract.doOCR(tmpFile);
            List<String> list = shopParser.parseTheReceipt(result);
            List<ReceiptDto.ReceiptResponseRow> rows = receiptRepository.getAllByNameIn(list, userId);

            list.forEach(row -> {
                if (rows.stream().noneMatch(r -> r.getProductNameFromReceipt().equals(row))) {
                    rows.add(new ReceiptDto.ReceiptResponseRow(row, ""));
                }
            });

        return new ReceiptDto(rows);

        } catch (Exception ex) {
            throw new ApiException(ex.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Transactional
    public ReceiptDto editAndSaveProductsFromReceipt(
            String householdId,
            ReceiptDto receiptDto) {

        UUID userId = utils.getCurrentUserId();

        User user = userInfoRepository.findById(userId)
                .orElseThrow(() -> new ApiException(
                        "user not found",
                        HttpStatus.NOT_FOUND
                ));

        List<ReceiptMap> receiptMapListFromDb =
                receiptRepository.getAllByUser(user);

        List<ReceiptMap> receiptMapListToSave = new ArrayList<>();

        for (var item : receiptDto.getItems()) {

            String productName = item.getProductNameFromReceipt();

            Optional<ReceiptMap> existingReceiptMap =
                    receiptMapListFromDb.stream()
                            .filter(r -> r.getProductNameFromRecipe()
                                    .equalsIgnoreCase(productName))
                            .findFirst();

            if (existingReceiptMap.isPresent()) {
                ReceiptMap receiptMap = existingReceiptMap.get();

                receiptMap.setProductNameProvidedByUser(
                        item.getUserProvidedProductName()
                );

                receiptMapListToSave.add(receiptMap);

            } else {
                ReceiptMap receiptMap = new ReceiptMap(
                        user,
                        item.getProductNameFromReceipt(),
                        item.getUserProvidedProductName()
                );

                receiptMapListToSave.add(receiptMap);
            }
        }

        List<ReceiptMap> savedReceiptMaps =
                receiptRepository.saveAll(receiptMapListToSave);

        return toDto(savedReceiptMaps);
    }

    private ReceiptDto toDto(List<ReceiptMap> receiptMapList) {
        List<ReceiptDto.ReceiptResponseRow> items = new ArrayList<>();

        receiptMapList.forEach(receiptMap -> {
            items.add(new ReceiptDto.ReceiptResponseRow(receiptMap.getProductNameFromRecipe(), receiptMap.getProductNameProvidedByUser()));
        });

        return new ReceiptDto(items);
    }
}
