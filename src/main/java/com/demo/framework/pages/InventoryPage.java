package com.demo.framework.pages;

public class InventoryPage extends BasePage {

    private static final String PAGE_TITLE = ".title";
    private static final String INVENTORY_LIST = ".inventory_list";

    public boolean isLoaded() {
        return page().url().contains("inventory.html")
                && isVisible(PAGE_TITLE)
                && isVisible(INVENTORY_LIST);
    }

    public String getTitleText() {
        return text(PAGE_TITLE);
    }
}
