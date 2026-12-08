package org.skypro.skyshop.product;

import java.util.UUID;

public class FixPriceProduct extends Product {
    private static final double FIXED_PRICE = 99;

    public FixPriceProduct(UUID id, String name) {
        super(id, name);
    }

    @Override
    public double getPrice() {
        return FIXED_PRICE;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public String toString() {
        return getName() + ": Фиксированная цена " + FIXED_PRICE;
    }
}
