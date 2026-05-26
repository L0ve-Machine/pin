package com.bruteforce;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import java.time.Duration;
import java.util.concurrent.Callable;
import java.util.logging.Logger;

/**
 * 各スレッドで動作するブラウザワーカー
 * JavaScript注入とインクリメンタル入力で高速化
 */
public class BrowserWorker implements Callable<String> {

    private static final Logger logger = Logger.getLogger(BrowserWorker.class.getName());
    private final int threadId;
    private final PatternGenerator generator;
    private WebDriver driver;
    private JavascriptExecutor jsExecutor;
    private WebElement inputElement;
    private WebElement buttonElement;
    private String lastPattern = "";
    private int consecutiveErrors = 0;
    private static final int MAX_ERRORS = 5;

    public BrowserWorker(int threadId, PatternGenerator generator) {
        this.threadId = threadId;
        this.generator = generator;
    }

    @Override
    public String call() {
        try {
            initializeDriver();
            logger.info("Thread " + threadId + " started");

            return runBruteForce();

        } catch (Exception e) {
            logger.severe("Thread " + threadId + " error: " + e.getMessage());
            return null;
        } finally {
            if (driver != null) {
                driver.quit();
            }
        }
    }

    private void initializeDriver() throws Exception {
        ChromeOptions options = new ChromeOptions();
        options.addArguments(
            "--headless",
            "--disable-gpu",
            "--no-sandbox",
            "--disable-dev-shm-usage",
            "--disable-web-security",
            "--disable-features=VizDisplayCompositor",
            "--disable-extensions",
            "--disable-images" // 画像を無効化して高速化
        );

        // パフォーマンス設定
        options.setPageLoadStrategy(PageLoadStrategy.EAGER);

        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(2));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(10));

        jsExecutor = (JavascriptExecutor) driver;

        // ページ読み込み
        driver.get(BruteForceTester.getTargetUrl());

        // 要素を取得
        inputElement = driver.findElement(By.cssSelector(BruteForceTester.getInputSelector()));
        buttonElement = driver.findElement(By.cssSelector(BruteForceTester.getButtonSelector()));

        logger.info("Thread " + threadId + " initialized");
    }

    private String runBruteForce() {
        String[] batch;

        while (!BruteForceTester.getFoundMatch().get() && !Thread.currentThread().isInterrupted()) {
            batch = generator.getNextBatch(100); // 100パターンずつ処理

            if (batch.length == 0) {
                logger.info("Thread " + threadId + " completed all patterns");
                return null;
            }

            for (String pattern : batch) {
                if (BruteForceTester.getFoundMatch().get() || Thread.currentThread().isInterrupted()) {
                    return null; // 他のスレッドが見つけた or 停止要求
                }

                try {
                    if (testPattern(pattern)) {
                        return pattern; // 成功！
                    }

                    BruteForceTester.getTotalAttempts().incrementAndGet();
                    consecutiveErrors = 0; // エラーカウンターリセット

                } catch (Exception e) {
                    consecutiveErrors++;
                    if (consecutiveErrors >= MAX_ERRORS) {
                        logger.warning("Thread " + threadId + " too many errors, reinitializing");
                        try {
                            reinitializeDriver();
                        } catch (Exception re) {
                            logger.severe("Thread " + threadId + " failed to reinitialize");
                            return null;
                        }
                    }
                }
            }
        }

        return null;
    }

    /**
     * パターンをテストして色の変化をチェック
     */
    private boolean testPattern(String pattern) throws Exception {
        // 高速JavaScript注入方式
        if (useJavaScriptInjection(pattern)) {
            return checkColorChange();
        }

        // フォールバック: インクリメンタル入力
        return useIncrementalInput(pattern) && checkColorChange();
    }

    /**
     * JavaScript注入で値を直接設定
     */
    private boolean useJavaScriptInjection(String pattern) {
        try {
            // 値を直接設定
            jsExecutor.executeScript(
                "arguments[0].value = arguments[1]; " +
                "arguments[0].dispatchEvent(new Event('input', { bubbles: true })); " +
                "arguments[0].dispatchEvent(new Event('change', { bubbles: true }));",
                inputElement, pattern
            );

            // submitイベントをトリガー（必要に応じて）
            // jsExecutor.executeScript("arguments[0].click();", buttonElement);

            lastPattern = pattern;
            return true;

        } catch (Exception e) {
            logger.warning("JS injection failed for thread " + threadId);
            return false;
        }
    }

    /**
     * インクリメンタル入力方式（フォールバック）
     */
    private boolean useIncrementalInput(String pattern) {
        try {
            int[] diff = PatternGenerator.calculateDifference(lastPattern, pattern);

            if (diff[0] == 0 && diff[1] == PatternGenerator.PATTERN_LENGTH) {
                // 全入力が必要
                inputElement.clear();
                inputElement.sendKeys(pattern);
            } else {
                // 差分のみ更新
                inputElement.sendKeys(Keys.END);

                // 削除
                for (int i = lastPattern.length(); i > diff[0]; i--) {
                    inputElement.sendKeys(Keys.BACK_SPACE);
                }

                // 新しい文字を追加
                inputElement.sendKeys(pattern.substring(diff[0]));
            }

            lastPattern = pattern;
            return true;

        } catch (Exception e) {
            logger.warning("Incremental input failed for thread " + threadId);
            return false;
        }
    }

    /**
     * ボタンの色が蛍光緑（#21ba45 / rgba(33, 186, 69)）に近いかチェック
     */
    private boolean checkColorChange() {
        try {
            // JavaScript で高速にRGB値を取得
            String currentColor = (String) jsExecutor.executeScript(
                "return window.getComputedStyle(arguments[0]).backgroundColor;",
                buttonElement
            );

            if (isTargetGreen(currentColor)) {
                logger.info("Thread " + threadId + " detected green! Color: " + currentColor + " Pattern: " + lastPattern);
                return true;
            }

            return false;

        } catch (Exception e) {
            try {
                String currentColor = buttonElement.getCssValue("background-color");
                return isTargetGreen(currentColor);
            } catch (Exception e2) {
                return false;
            }
        }
    }

    /**
     * rgba文字列が蛍光緑（#21ba45 = rgb(33, 186, 69)）に近いか判定
     * tolerance以内の差なら一致とみなす
     */
    private static boolean isTargetGreen(String rgbaString) {
        if (rgbaString == null) return false;
        try {
            // "rgba(33, 186, 69, 1)" or "rgb(33, 186, 69)" からRGB値を抽出
            String nums = rgbaString.replaceAll("[^0-9,.]", "");
            String[] parts = nums.split(",");
            if (parts.length < 3) return false;

            int r = Integer.parseInt(parts[0].trim());
            int g = Integer.parseInt(parts[1].trim());
            int b = Integer.parseInt(parts[2].trim());

            // 目標色: rgb(33, 186, 69)
            int tolerance = 30;
            return Math.abs(r - 33) <= tolerance
                && Math.abs(g - 186) <= tolerance
                && Math.abs(b - 69) <= tolerance;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * ドライバーの再初期化
     */
    private void reinitializeDriver() throws Exception {
        if (driver != null) {
            try {
                driver.quit();
            } catch (Exception ignored) {}
        }

        Thread.sleep(1000); // 少し待機
        initializeDriver();
    }

    /**
     * バッチ処理で複数パターンを一度にテスト（実験的機能）
     */
    private String testBatchWithJavaScript(String[] patterns) {
        try {
            // JavaScriptで複数パターンを高速テスト
            String script =
                "let originalColor = arguments[0];" +
                "let patterns = arguments[1];" +
                "let inputEl = document.querySelector('" + BruteForceTester.getInputSelector() + "');" +
                "let buttonEl = document.querySelector('" + BruteForceTester.getButtonSelector() + "');" +
                "for(let pattern of patterns) {" +
                "  inputEl.value = pattern;" +
                "  inputEl.dispatchEvent(new Event('input'));" +
                "  let color = window.getComputedStyle(buttonEl).backgroundColor;" +
                "  if(color !== originalColor) return pattern;" +
                "}" +
                "return null;";

            String result = (String) jsExecutor.executeScript(
                script,
                BruteForceTester.getOriginalButtonColor(),
                patterns
            );

            if (result != null) {
                logger.info("Batch test found match: " + result);
            }

            return result;

        } catch (Exception e) {
            logger.warning("Batch test failed for thread " + threadId);
            return null;
        }
    }
}