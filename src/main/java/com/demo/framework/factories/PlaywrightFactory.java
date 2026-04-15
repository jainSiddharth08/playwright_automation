package com.demo.framework.factories;

import com.demo.framework.enums.BrowserType;
import com.demo.framework.utils.ArtifactUtils;
import com.demo.framework.utils.ConfigLoader;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Tracing;

import java.nio.file.Path;

public final class PlaywrightFactory {

    private static final ThreadLocal<Playwright> PLAYWRIGHT = new ThreadLocal<>();
    private static final ThreadLocal<Browser> BROWSER = new ThreadLocal<>();
    private static final ThreadLocal<BrowserContext> CONTEXT = new ThreadLocal<>();
    private static final ThreadLocal<Page> PAGE = new ThreadLocal<>();

    private PlaywrightFactory() {
    }

    public static void initializeBrowser() {
        Playwright playwright = Playwright.create();
        Browser browser = launchBrowser(playwright, BrowserType.from(ConfigLoader.get("browser")));
        BrowserContext context = browser.newContext(createContextOptions());

        if (ConfigLoader.getBoolean("trace.enabled")) {
            context.tracing().start(new Tracing.StartOptions()
                    .setScreenshots(true)
                    .setSnapshots(true)
                    .setSources(true));
        }

        Page page = context.newPage();
        page.setDefaultTimeout(ConfigLoader.getInt("defaultTimeout"));
        page.setDefaultNavigationTimeout(ConfigLoader.getInt("navigationTimeout"));

        PLAYWRIGHT.set(playwright);
        BROWSER.set(browser);
        CONTEXT.set(context);
        PAGE.set(page);
    }

    private static Browser launchBrowser(Playwright playwright, BrowserType browserType) {
        BrowserType typeToLaunch = browserType == null ? BrowserType.CHROMIUM : browserType;
        return switch (typeToLaunch) {
            case FIREFOX -> playwright.firefox().launch(createLaunchOptions());
            case WEBKIT -> playwright.webkit().launch(createLaunchOptions());
            case CHROMIUM -> playwright.chromium().launch(createLaunchOptions());
        };
    }

    private static Browser.NewContextOptions createContextOptions() {
        return new Browser.NewContextOptions()
                .setViewportSize(ConfigLoader.getInt("viewportWidth"), ConfigLoader.getInt("viewportHeight"))
                .setIgnoreHTTPSErrors(true);
    }

    private static com.microsoft.playwright.BrowserType.LaunchOptions createLaunchOptions() {
        return new com.microsoft.playwright.BrowserType.LaunchOptions()
                .setHeadless(ConfigLoader.getBoolean("headless"))
                .setSlowMo(Double.parseDouble(ConfigLoader.get("slowMo")));
    }

    public static Path stopTracing(String testName, boolean persistArtifact) {
        if (!ConfigLoader.getBoolean("trace.enabled") || getContext() == null) {
            return null;
        }

        try {
            if (!persistArtifact) {
                getContext().tracing().stop();
                return null;
            }

            ArtifactUtils.ensureArtifactDirectoriesExist();
            Path tracePath = ArtifactUtils.buildArtifactPath(
                    com.demo.framework.constants.FrameworkConstants.TRACE_DIR,
                    testName,
                    ".zip"
            );
            getContext().tracing().stop(new Tracing.StopOptions().setPath(tracePath));
            return tracePath;
        } catch (RuntimeException exception) {
            return null;
        }
    }

    public static Page getPage() {
        return PAGE.get();
    }

    public static BrowserContext getContext() {
        return CONTEXT.get();
    }

    public static void closeBrowser() {
        closeQuietly(PAGE.get());
        closeQuietly(CONTEXT.get());
        closeQuietly(BROWSER.get());
        closeQuietly(PLAYWRIGHT.get());

        PAGE.remove();
        CONTEXT.remove();
        BROWSER.remove();
        PLAYWRIGHT.remove();
    }

    private static void closeQuietly(Page page) {
        if (page != null && !page.isClosed()) {
            page.close();
        }
    }

    private static void closeQuietly(BrowserContext context) {
        if (context != null) {
            context.close();
        }
    }

    private static void closeQuietly(Browser browser) {
        if (browser != null) {
            browser.close();
        }
    }

    private static void closeQuietly(Playwright playwright) {
        if (playwright != null) {
            playwright.close();
        }
    }
}
