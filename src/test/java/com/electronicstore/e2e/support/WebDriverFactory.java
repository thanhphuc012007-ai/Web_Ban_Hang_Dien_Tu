package com.electronicstore.e2e.support;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.Comparator;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Tao Chrome WebDriver cho cac bai test Selenium E2E.
 * Uu tien chromedriver da cache trong ~/.cache/selenium/chromedriver.
 */
public final class WebDriverFactory {

    private static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(10);

    private WebDriverFactory() {
    }

    public static WebDriver createChromeDriver() {
        configureCachedChromeDriverIfAvailable();

        ChromeOptions options = new ChromeOptions();
        boolean headless = Boolean.parseBoolean(System.getProperty("selenium.headless", "true"));
        if (headless) {
            options.addArguments("--headless=new");
        }
        options.addArguments(
                "--window-size=1440,1320",
                "--no-sandbox",
                "--disable-dev-shm-usage",
                "--disable-gpu",
                "--lang=vi"
        );
        return new ChromeDriver(options);
    }

    public static WebDriverWait createWait(WebDriver driver) {
        return new WebDriverWait(driver, DEFAULT_TIMEOUT);
    }

    private static void configureCachedChromeDriverIfAvailable() {
        String configuredDriver = System.getProperty("webdriver.chrome.driver");
        if (configuredDriver != null && !configuredDriver.isBlank()) {
            return;
        }
        Path cacheRoot = Paths.get(System.getProperty("user.home"), ".cache", "selenium", "chromedriver");
        if (!Files.isDirectory(cacheRoot)) {
            return;
        }
        try (Stream<Path> paths = Files.walk(cacheRoot, 4)) {
            Optional<Path> cachedExe = paths
                    .filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().equalsIgnoreCase("chromedriver.exe"))
                    .max(Comparator.comparing(Path::toString));
            cachedExe.ifPresent(path -> System.setProperty("webdriver.chrome.driver", path.toString()));
        } catch (IOException ignored) {
            // De Selenium Manager tu dong tai driver neu cache khong doc duoc.
        }
    }
}
