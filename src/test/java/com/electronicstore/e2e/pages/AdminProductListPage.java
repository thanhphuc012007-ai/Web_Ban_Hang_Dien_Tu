package com.electronicstore.e2e.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.List;

/**
 * Page Object cho man hinh quan tri san pham (Read/Search/Filter).
 */
public class AdminProductListPage extends BasePage {

    private static final By ROWS = By.cssSelector("tr.admin-product-row");
    private static final By EMPTY_STATE = By.id("adminEmptyState");
    private static final By CREATE_LINK = By.id("createProductLink");
    private static final By KEYWORD_INPUT = By.id("adminKeyword");
    private static final By CATEGORY_SELECT = By.id("adminCategory");
    private static final By SEARCH_BTN = By.id("adminSearchBtn");
    private static final By SUCCESS_ALERT = By.id("successAlert");

    public AdminProductListPage(WebDriver driver, WebDriverWait wait, String baseUrl) {
        super(driver, wait, baseUrl);
    }

    public AdminProductListPage openList() {
        open("/admin/products");
        waitLoaded();
        return this;
    }

    public AdminProductListPage search(String keyword) {
        WebElement marker = currentResultMarker();
        type(KEYWORD_INPUT, keyword);
        click(SEARCH_BTN);
        waitForUrlContains("keyword=");
        waitForRefresh(marker);
        waitLoaded();
        return this;
    }

    public AdminProductListPage filterByCategory(String category) {
        WebElement marker = currentResultMarker();
        Select select = new Select(visible(CATEGORY_SELECT));
        select.selectByVisibleText(category);
        click(SEARCH_BTN);
        waitForUrlContains("category=");
        waitForRefresh(marker);
        waitLoaded();
        return this;
    }

    public void clickCreate() {
        click(CREATE_LINK);
        waitForUrlContains("/admin/products/create");
    }

    public List<String> getProductNames() {
        waitLoaded();
        return findAll(ROWS).stream()
                .map(row -> row.getAttribute("data-product-name"))
                .map(String::trim)
                .toList();
    }

    public int getRowCount() {
        return findAll(ROWS).size();
    }

    public boolean isProductPresent(String productName) {
        return getProductNames().stream().anyMatch(name -> name.equals(productName));
    }

    public boolean isEmptyStateVisible() {
        return isVisible(EMPTY_STATE);
    }

    public String waitForSuccessMessage() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(SUCCESS_ALERT));
        return text(SUCCESS_ALERT);
    }

    public List<WebElement> getRows() {
        return findAll(ROWS);
    }

    private void waitLoaded() {
        wait.until(ExpectedConditions.or(
                ExpectedConditions.presenceOfElementLocated(ROWS),
                ExpectedConditions.presenceOfElementLocated(EMPTY_STATE)
        ));
    }

    private WebElement currentResultMarker() {
        List<WebElement> rows = driver.findElements(ROWS);
        if (!rows.isEmpty()) {
            return rows.get(0);
        }
        List<WebElement> emptyStates = driver.findElements(EMPTY_STATE);
        return emptyStates.isEmpty() ? null : emptyStates.get(0);
    }

    private void waitForRefresh(WebElement marker) {
        if (marker != null) {
            wait.until(ExpectedConditions.stalenessOf(marker));
        }
    }
}
