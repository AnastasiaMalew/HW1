package org.skypro.skyshop;

import org.skypro.skyshop.product.DiscountedProduct;
import org.skypro.skyshop.product.FixPriceProduct;
import org.skypro.skyshop.product.SimpleProduct;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class DataInitializer implements CommandLineRunner {
    private final StorageService storageService;

    public DataInitializer(StorageService storageService) {
        this.storageService = storageService;
    }

    @Override
    public void run(String... args) {
        SimpleProduct milk = new SimpleProduct(UUID.randomUUID(), "Растительное молоко", 130.0);
        SimpleProduct chocolate = new SimpleProduct(UUID.randomUUID(), "Шоколад", 340.0);
        FixPriceProduct buckwheat = new FixPriceProduct(UUID.randomUUID(), "Гречка");
        DiscountedProduct tea = new DiscountedProduct(UUID.randomUUID(), "Зеленый чай", 129.0, 25);

        storageService.add(milk);
        storageService.add(chocolate);
        storageService.add(buckwheat);
        storageService.add(tea);

        storageService.add(new Article(UUID.randomUUID(),
                "Как выбрать растительное молоко: обзор видов и цен",
                "Сравним овсяное, миндальное, кокосовое и соевое молоко: вкус, цена и польза."));
        storageService.add(new Article(UUID.randomUUID(),
                "Польза зеленого чая: что говорят исследования",
                "Разбираем состав зеленого чая и его влияние на здоровье."));

        System.out.println("Магазин заполнен товарами! Всего записей: " + storageService.getAll().size());

        storageService.getAll().forEach(item ->
                System.out.println(item.getId() + " — " + item.getName()));
    }
}
