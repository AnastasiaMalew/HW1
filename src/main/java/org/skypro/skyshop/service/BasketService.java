package org.skypro.skyshop.service;

import org.skypro.skyshop.StorageService;
import org.skypro.skyshop.exceptions.NoSuchProductException;
import org.skypro.skyshop.model.basket.BasketItem;
import org.skypro.skyshop.model.basket.ProductBasket;
import org.skypro.skyshop.model.basket.UserBasket;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class BasketService {

    private final ProductBasket productBasket;
    private final StorageService storageService;

    public BasketService(ProductBasket productBasket, StorageService storageService) {
        this.productBasket = productBasket;
        this.storageService = storageService;
    }

    public void addProductToBasket(UUID id) {
        if (storageService.getById(id).isEmpty()) {
            throw new NoSuchProductException("Продукт с id " + id + " не найден");
        }
        productBasket.addProduct(id);
    }

    public UserBasket getUserBasket() {
        Map<UUID, Integer> productsInBasket = productBasket.getProductsInBasket();

        List<BasketItem> items = productsInBasket.entrySet().stream()
                .map(entry -> new BasketItem(
                        storageService.getProductById(entry.getKey()),
                        entry.getValue()))
                .toList();

        return new UserBasket(items);
    }
}
