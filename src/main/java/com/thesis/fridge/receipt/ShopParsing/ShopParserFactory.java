package com.thesis.fridge.receipt.ShopParsing;

import com.thesis.fridge.core.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class ShopParserFactory {
    public ShopParser getShopParser(Shop shop) {
        switch (shop) {
            case LIDL -> {
                return new LidlParser();
            }
            case BIEDRONKA ->  {
                return new BiedronkaParser();
            }
            case AUCHAN -> {
                return new AuchanParser();
            }
            case KAUFLAND -> {
                return new KauflandParser();
            }
            case POLO -> {
                return new PoloParser();
            }
            default -> {
                throw new ApiException("This shop is not supported", HttpStatus.NOT_FOUND);
            }
        }
    }
}
