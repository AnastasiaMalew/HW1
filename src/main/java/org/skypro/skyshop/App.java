package org.skypro.skyshop;

import org.skypro.skyshop.Article;
import org.skypro.skyshop.SearchEngine;
import org.skypro.skyshop.Searchable;
import org.skypro.skyshop.basket.ProductBasket;
import org.skypro.skyshop.product.DiscountedProduct;
import org.skypro.skyshop.product.FixPriceProduct;
import org.skypro.skyshop.product.Product;
import org.skypro.skyshop.product.SimpleProduct;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public class App {
    public static void main(String[] args) {
        ProductBasket basket = new ProductBasket();

        basket.add(new SimpleProduct(UUID.randomUUID(), "Растительное молоко", 130));
        basket.add(new SimpleProduct(UUID.randomUUID(), "Шоколад", 340));
        basket.add(new DiscountedProduct(UUID.randomUUID(), "Зеленый чай", 129, 25));
        basket.add(new FixPriceProduct(UUID.randomUUID(), "Гречка"));

        System.out.println("Содержимое корзины до удаления:");
        basket.printBasketContents();
        System.out.println();

        System.out.println("Общая стоимость корзины: " + basket.getTotalCost());
        System.out.println();

        System.out.println("Удаление существующего продукта:");
        List<Product> removedExisting = basket.removeProductByName("Шоколад");

        System.out.println("Удаленные продукты: ");
        if (removedExisting.isEmpty()) {
            System.out.println("Список пуст");
        } else {
            for (Product p : removedExisting) {
                System.out.println(p);
            }
        }

        System.out.println("\nСодержимое корзины после удаления Шоколада:");
        basket.printBasketContents();
        System.out.println();

        System.out.println("Удаление несуществующего продукта: ");
        List<Product> removedNonExisting = basket.removeProductByName("Рыба");

        System.out.println("Удаленные продукты");
        if (removedNonExisting.isEmpty()) {
            System.out.println("Список пуст");
        } else {
            for (Product p : removedNonExisting) {
                System.out.println(p);
            }
        }

        System.out.println("\nСодержимое корзины после попытки удаления Рыбы");
        basket.printBasketContents();
        System.out.println();

        System.out.println("Есть ли в корзине Зеленый чай? " + basket.containsProductByName("Зеленый чай"));
        System.out.println("Есть ли в корзине Молоко? " + basket.containsProductByName("Молоко"));

        System.out.println("Очистка корзины");
        basket.clearBasket();

        System.out.println("Содержимое корзины:");
        basket.printBasketContents();

        System.out.println("Стоимость пустой корзины: " + basket.getTotalCost());
        System.out.println("Есть ли растительное молоко в пустой корзине? " +
                basket.containsProductByName("Растительное молоко"));

        System.out.println("Тестирование работы SearchEngine");

        SearchEngine engine = new SearchEngine();

        engine.addItem(new SimpleProduct(UUID.randomUUID(), "Растительное молоко", 130));
        engine.addItem(new SimpleProduct(UUID.randomUUID(), "Шоколад", 340));
        engine.addItem(new DiscountedProduct(UUID.randomUUID(), "Зеленый чай", 129, 25));
        engine.addItem(new FixPriceProduct(UUID.randomUUID(), "Гречка"));
        engine.addItem(new SimpleProduct(UUID.randomUUID(), "Бананы", 150));
        engine.addItem(new SimpleProduct(UUID.randomUUID(), "Какао", 250));
        engine.addItem(new Article(UUID.randomUUID(),
                "Как выбрать растительное молоко: обзор видов и цен",
                "Сравним овсяное, миндальное, кокосовое и соевое молоко: вкус, цена и польза."));


        testSearch(engine, "молоко");
        testSearch(engine, "чай");
        testSearch(engine, "гречка");
        testSearch(engine, "шоколад");
        testSearch(engine, "рыба");

        System.out.println();

        System.out.println("Проверка ошибок:");

        try {
            basket.add(new SimpleProduct(UUID.randomUUID(), "Странное молоко", 0));
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка! Не удается добавить товар! " + e.getMessage());
        }

        try {
            basket.add(new SimpleProduct(UUID.randomUUID(), "Странный шоколад", -35));
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка! Не удается добавить товар! " + e.getMessage());
        }

        try {
            basket.add(new SimpleProduct(UUID.randomUUID(), "", 89));
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка! Не удается добавить товар! " + e.getMessage());
        }

        try {
            basket.add(new SimpleProduct(UUID.randomUUID(), "    ", 100));
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка! Не удается добавить товар! " + e.getMessage());
        }

        try {
            basket.add(new DiscountedProduct(UUID.randomUUID(), "Странный корм для кошек", 0, 40));
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка! Не удается добавить товар! " + e.getMessage());
        }

        try {
            basket.add(new DiscountedProduct(UUID.randomUUID(), "Странное какао", 245, 135));
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка! Не удается добавить товар! " + e.getMessage());
        }
    }

    private static void testSearch(SearchEngine engine, String query) {
        System.out.println("Поиск по запросу: \"" + query + "\"");

        Set<Searchable> results = engine.search(query);

        System.out.println("Найдено: " + results.size() + " шт.");

        for (Searchable item : results) {
            String name = item.getName();
            System.out.println(name + " (длина: " + name.length() + ")");
        }

        System.out.println();
    }
}
