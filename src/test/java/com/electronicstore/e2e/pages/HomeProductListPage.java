package com.electronicstore.e2e.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Page Object cho trang chu: danh sach san pham, tim kiem va loc danh muc.
 */
public class HomeProductListPage extends BasePage {

    private static final By SEARCH_INPUT = By.cssSelector(".nav-search input[name='keyword']");
    private static final By SEARCH_BUTTON = By.cssSelector(".nav-search button[type='submit']");
    private static final By PRODUCT_CARDS = By.cssSelector(".product-card");
    private static final By PRODUCT_TITLES = By.cssSelector(".product-card .product-title a");
    private static final By PRODUCT_CATEGORIES = By.cssSelector(".product-card .product-category-badge");
    private static final By EMPTY_STATE = By.cssSelector(".catalog-section .empty-state");
    private static final By SECTION_COUNT = By.cssSelector(".catalog-section .section-count");

    public HomeProductListPage(WebDriver driver, WebDriverWait wait, String baseUrl) {
        super(driver, wait, baseUrl);
    }

    public HomeProductListPage openHome() {
        open("/");
        waitForResultState();
        return this;
    }

    public HomeProductListPage openWithFilterAndKeyword(String category, String keyword) {
        String categoryParam = URLEncoder.encode(category, StandardCharsets.UTF_8);
        String keywordParam = URLEncoder.encode(keyword, StandardCharsets.UTF_8);
        open("/?category=" + categoryParam + "&keyword=" + keywordParam);
        waitForResultState();
        return this;
    }

    public HomeProductListPage search(String keyword) {
        WebElement marker = currentResultMarker();
        type(SEARCH_INPUT, keyword);
        click(SEARCH_BUTTON);
        waitForUrlContains("keyword=");
        waitForRefresh(marker);
        waitForResultState();
        return this;
    }

    public HomeProductListPage filterByCategory(String category) {
        WebElement marker = currentResultMarker();
        By categoryPill = By.xpath("//a[contains(@class,'category-pill') and normalize-space(.)='"
                + category + "']");
        click(categoryPill);
        waitForUrlContains("category=");
        waitForRefresh(marker);
        waitForResultState();
        return this;
    }

    public List<String> getProductNames() {
        waitForResultState();
        return findAll(PRODUCT_TITLES).stream()
                .map(WebElement::getText)
                .map(String::trim)
                .toList();
    }

    public List<String> getProductCategories() {
        return findAll(PRODUCT_CATEGORIES).stream()
                .map(WebElement::getText)
                .map(String::trim)
                .toList();
    }

    public int getProductCount() {
        return findAll(PRODUCT_CARDS).size();
    }

    public boolean isSearchEmpty() {
        return isVisible(EMPTY_STATE);
    }

    public String getSectionCountText() {
        return text(SECTION_COUNT);
    }

    public void openProductDetail(String productName) {
        By productLink = By.xpath("//h3[contains(@class,'product-title')]/a[normalize-space(.)='"
                + productName + "']");
        click(productLink);
        waitForUrlContains("/products/");
    }

    private void waitForResultState() {
        wait.until(ExpectedConditions.or(
                ExpectedConditions.presenceOfElementLocated(PRODUCT_CARDS),
                ExpectedConditions.presenceOfElementLocated(EMPTY_STATE)
        ));
    }

    private WebElement currentResultMarker() {
        List<WebElement> cards = driver.findElements(PRODUCT_CARDS);
        if (!cards.isEmpty()) {
            return cards.get(0);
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
