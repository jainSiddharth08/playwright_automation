package com.demo.framework.pages;

import com.demo.framework.factories.PlaywrightFactory;
import com.demo.framework.utils.ConfigLoader;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.LoadState;
import com.microsoft.playwright.options.SelectOption;
import com.microsoft.playwright.options.WaitForSelectorState;

import java.util.ArrayList;
import java.util.List;

public abstract class BasePage {

    protected Page page() {
        return PlaywrightFactory.getPage();
    }

    protected Locator locator(String selector) {
        return page().locator(selector);
    }

    protected Locator waitForVisible(String selector) {
        return waitForVisible(locator(selector));
    }

    protected Locator waitForVisible(Locator target) {
        target.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
        return target;
    }

    protected Locator waitForHidden(String selector) {
        return waitForHidden(locator(selector));
    }

    protected Locator waitForHidden(Locator target) {
        target.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN));
        return target;
    }

    protected Locator waitForAttached(String selector) {
        return waitForAttached(locator(selector));
    }

    protected Locator waitForAttached(Locator target) {
        target.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.ATTACHED));
        return target;
    }

    protected void waitForPageLoad() {
        page().waitForLoadState(LoadState.LOAD);
    }

    protected void waitForDomReady() {
        page().waitForLoadState(LoadState.DOMCONTENTLOADED);
    }

    protected void waitForNetworkIdle() {
        page().waitForLoadState(LoadState.NETWORKIDLE);
    }

    protected void waitForUrlContains(String partialUrl) {
        page().waitForURL(url -> url.contains(partialUrl));
    }

    protected void waitForText(String selector, String expectedText) {
        waitForVisible(selector);
        page().waitForCondition(() -> {
            String currentText = locator(selector).textContent();
            return currentText != null && currentText.contains(expectedText);
        });
    }

    protected void type(String selector, String value) {
        waitForVisible(selector).fill(value == null ? "" : value);
    }

    protected void appendText(String selector, String value) {
        waitForVisible(selector).pressSequentially(value == null ? "" : value);
    }

    protected void click(String selector) {
        waitForVisible(selector).click();
    }

    protected void doubleClick(String selector) {
        waitForVisible(selector).dblclick();
    }

    protected void hover(String selector) {
        waitForVisible(selector).hover();
    }

    protected void press(String selector, String key) {
        waitForVisible(selector).press(key);
    }

    protected void check(String selector) {
        waitForVisible(selector).check();
    }

    protected void uncheck(String selector) {
        waitForVisible(selector).uncheck();
    }

    protected void selectByValue(String selector, String value) {
        waitForVisible(selector).selectOption(value);
    }

    protected void selectByLabel(String selector, String label) {
        waitForVisible(selector).selectOption(new SelectOption().setLabel(label));
    }

    protected void selectByIndex(String selector, int index) {
        waitForVisible(selector).selectOption(new SelectOption().setIndex(index));
    }

    protected String text(String selector) {
        String value = waitForVisible(selector).textContent();
        return value == null ? "" : value.trim();
    }

    protected List<String> texts(String selector) {
        Locator elements = waitForAttached(selector);
        List<String> values = new ArrayList<>();
        int count = elements.count();
        for (int index = 0; index < count; index++) {
            String value = elements.nth(index).textContent();
            values.add(value == null ? "" : value.trim());
        }
        return values;
    }

    protected boolean isVisible(String selector) {
        return locator(selector).isVisible();
    }

    protected boolean isHidden(String selector) {
        return locator(selector).isHidden();
    }

    protected boolean isEnabled(String selector) {
        return waitForAttached(selector).isEnabled();
    }

    protected boolean isDisabled(String selector) {
        return waitForAttached(selector).isDisabled();
    }

    protected String inputValue(String selector) {
        return waitForVisible(selector).inputValue();
    }

    protected int count(String selector) {
        return locator(selector).count();
    }

    protected List<String> getTableHeaders(String tableSelector) {
        Locator headers = locator(tableSelector).locator("thead tr th");
        List<String> values = new ArrayList<>();
        int count = headers.count();
        for (int index = 0; index < count; index++) {
            String value = headers.nth(index).textContent();
            values.add(value == null ? "" : value.trim());
        }
        return values;
    }

    protected List<String> getColumnValues(String tableSelector, int zeroBasedColumnIndex) {
        Locator rows = waitForAttached(tableSelector).locator("tbody tr");
        List<String> values = new ArrayList<>();

        int rowCount = rows.count();
        for (int rowIndex = 0; rowIndex < rowCount; rowIndex++) {
            Locator cells = rows.nth(rowIndex).locator("th, td");
            if (zeroBasedColumnIndex >= cells.count()) {
                throw new IllegalArgumentException(
                        "Column index %d is out of bounds for table %s".formatted(zeroBasedColumnIndex, tableSelector)
                );
            }

            String value = cells.nth(zeroBasedColumnIndex).textContent();
            values.add(value == null ? "" : value.trim());
        }
        return values;
    }

    protected List<String> getColumnValues(String tableSelector, String columnHeader) {
        List<String> headers = getTableHeaders(tableSelector);
        for (int index = 0; index < headers.size(); index++) {
            if (headers.get(index).equalsIgnoreCase(columnHeader.trim())) {
                return getColumnValues(tableSelector, index);
            }
        }

        throw new IllegalArgumentException(
                "Column header '%s' was not found in table %s".formatted(columnHeader, tableSelector)
        );
    }

    protected void navigateTo(String path) {
        page().navigate(buildUrl(path));
        waitForDomReady();
    }

    private String buildUrl(String path) {
        String baseUrl = ConfigLoader.get("baseUrl");
        if (path == null || path.isBlank() || "/".equals(path)) {
            return baseUrl;
        }

        if (baseUrl.endsWith("/") && path.startsWith("/")) {
            return baseUrl.substring(0, baseUrl.length() - 1) + path;
        }

        if (!baseUrl.endsWith("/") && !path.startsWith("/")) {
            return baseUrl + "/" + path;
        }

        return baseUrl + path;
    }
}
