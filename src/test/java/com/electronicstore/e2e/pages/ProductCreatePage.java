package com.electronicstore.e2e.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Page Object cho form Admin them moi san pham (Create).
 */
public class ProductCreatePage extends BasePage {

    private static final By FORM = By.id("productCreateForm");
    private static final By NAME = By.id("productName");
    private static final By CATEGORY = By.id("productCategory");
    private static final By BRAND = By.id("productBrand");
    private static final By PRICE = By.id("productPrice");
    private static final By ORIGINAL_PRICE = By.id("productOriginalPrice");
    private static final By IMAGE_URL = By.id("productImageUrl");
    private static final By SHORT_DESCRIPTION = By.id("productShortDescription");
    private static final By DESCRIPTION = By.id("productDescription");
    private static final By SPECS = By.id("productSpecs");
    private static final By IN_STOCK = By.id("productInStock");
    private static final By FEATURED = By.id("productFeatured");
    private static final By SUBMIT_BTN = By.id("createProductBtn");
    private static final By ERROR_ALERT = By.id("errorAlert");
    private static final By FIELD_ERRORS = By.cssSelector(".field-error");

    public ProductCreatePage(WebDriver driver, WebDriverWait wait, String baseUrl) {
        super(driver, wait, baseUrl);
    }

    public ProductCreatePage openCreate() {
        open("/admin/products/create");
        wait.until(ExpectedConditions.visibilityOfElementLocated(FORM));
        return this;
    }

    public ProductCreatePage fillForm(String name,
                                      String category,
                                      String brand,
                                      long price,
                                      long originalPrice,
                                      String shortDescription,
                                      String description) {
        type(NAME, name);
        new Select(visible(CATEGORY)).selectByVisibleText(category);
        type(BRAND, brand);
        type(PRICE, String.valueOf(price));
        type(ORIGINAL_PRICE, String.valueOf(originalPrice));
        type(SHORT_DESCRIPTION, shortDescription);
        type(DESCRIPTION, description);
        return this;
    }

    public ProductCreatePage fillSpecs(String specsText) {
        type(SPECS, specsText);
        return this;
    }

    public ProductCreatePage fillImageUrl(String imageUrl) {
        type(IMAGE_URL, imageUrl);
        return this;
    }

    public ProductCreatePage setInStock(boolean inStock) {
        WebElement checkbox = visible(IN_STOCK);
        if (checkbox.isSelected() != inStock) {
            checkbox.click();
        }
        return this;
    }

    public ProductCreatePage setFeatured(boolean featured) {
        WebElement checkbox = visible(FEATURED);
        if (checkbox.isSelected() != featured) {
            checkbox.click();
        }
        return this;
    }

    public void submit() {
        click(SUBMIT_BTN);
    }

    public void submitAndWaitForSuccess() {
        submit();
        wait.until(d -> d.getCurrentUrl().contains("/admin/products")
                && !d.getCurrentUrl().contains("/admin/products/create"));
    }

    public void waitForValidationErrors() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(ERROR_ALERT));
    }

    public int getFieldErrorCount() {
        return findAll(FIELD_ERRORS).size();
    }

    public boolean isFormVisible() {
        return isVisible(FORM);
    }

    public String getErrorAlertText() {
        return text(ERROR_ALERT);
    }
}
