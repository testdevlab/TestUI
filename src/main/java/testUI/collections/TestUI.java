package testUI.collections;

import com.codeborne.selenide.ElementsCollection;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.ios.IOSDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import testUI.Configuration;
import testUI.Utils.TestUIException;
import testUI.elements.Element;
import testUI.elements.UIElement;

import java.util.ArrayList;
import java.util.List;

import static com.codeborne.selenide.Selenide.$$;
import static testUI.TestUIDriver.*;
import static testUI.UIUtils.UIAssert;
import static testUI.Utils.AppiumHelps.*;
import static testUI.Utils.Logger.putLogDebug;
import static testUI.elements.TestUI.takeScreenshotsAllure;

public class TestUI implements UICollection {
    private int index;
    private By element;
    private By SelenideElement;
    private By iOSElement;
    private String accessibilityId;
    private String accessibilityIdiOS;
    private UIElement[] elementUI;
    private long lastCommandTime = 0;
    private long timeErrorBar = 0;

    public static UICollection EE(By element) {
        return new TestUI(
                element,
                element,
                element,
                null,
                0,
                "",
                ""
        );
    }

    public static UICollection EE(UIElement ...element) {
        return new TestUI(
                null,
                null,
                null,
                element,
                0,
                "",
                ""
        );
    }

    public static UICollection EE(String accessibilityId) {
        if (accessibilityId.contains(": ")) {
            return new TestUI(
                    null,
                    null,
                    null,
                    null,
                    0,
                    accessibilityId ,
                    accessibilityId
            );
        }
        return new TestUI(
                null,
                null,
                null,
                null,
                0,
                "accessibilityId: " + accessibilityId ,
                "accessibilityId: " + accessibilityId
        );
    }

    public static UICollection EEx(String xpath) {
        return new TestUI(
                By.xpath(xpath),
                By.xpath(xpath),
                By.xpath(xpath),
                null,
                0,
                "",
                ""
        );
    }

    protected TestUI(
            By element,
            By SelenideElement,
            By iOSElement,
            UIElement []elementUI,
            int index,
            String accessibilityId,
            String accessibilityIdiOS) {
        this.element = element;
        this.index = index;
        this.SelenideElement = SelenideElement;
        this.iOSElement = iOSElement;
        this.accessibilityId = accessibilityId;
        this.accessibilityIdiOS = accessibilityIdiOS;
        this.elementUI = elementUI;
    }

    public UICollection setSelenideCollection(By SelenideElement) {
        return new TestUI(
                element,
                SelenideElement,
                iOSElement,
                elementUI,
                index,
                accessibilityId,
                accessibilityIdiOS
        );
    }

    public UICollection setIOSCollection(By iOSElement) {
        return new TestUI(
                element,
                SelenideElement,
                iOSElement,
                elementUI,
                index,
                accessibilityId,
                accessibilityIdiOS
        );
    }

    public UICollection setIOSCollection(String accessibilityIdiOS) {
        if (accessibilityIdiOS.contains(": ")) {
            return new TestUI(
                    element,
                    SelenideElement,
                    null,
                    elementUI,
                    index,
                    accessibilityId,
                    accessibilityIdiOS);
        }
        return new TestUI(
                element,
                SelenideElement,
                null,
                elementUI,
                index,
                accessibilityId,
                "accessibilityId: " + accessibilityIdiOS
        );
    }

    public UICollection setAndroidCollection(By element) {
        return new TestUI(
                element,
                SelenideElement,
                iOSElement,
                elementUI,
                index,
                "",
                accessibilityIdiOS
        );
    }

    public UICollection setAndroidCollection(String accessibilityId) {
        if (accessibilityId.contains(": ")) {
            return new TestUI(
                    null,
                    SelenideElement,
                    iOSElement,
                    elementUI,
                    index,
                    accessibilityId,
                    accessibilityIdiOS
            );
        }
        return new TestUI(
                null,
                SelenideElement,
                iOSElement,
                elementUI,
                index,
                "accessibilityId: " + accessibilityId,
                accessibilityIdiOS
        );
    }

    public ElementsCollection getSelenideCollection() {
        return $$(SelenideElement);
    }

    private By getAppiumElement() {
        if (Configuration.automationType.equals(Configuration.IOS_PLATFORM))
            return iOSElement;
        return element;
    }

    private String getAccessibilityId() {
        if (Configuration.automationType.equals(Configuration.IOS_PLATFORM))
            return accessibilityIdiOS;
        return accessibilityId;
    }

    private List getElementList() {
        if (!getAccessibilityId().isEmpty()
                && !getAccessibilityId().split(": ")[0].isEmpty()) {
            switch (getAccessibilityId().split(": ")[0]) {
                case "accessibilityId":
                    return getDriver().
                            findElements(AppiumBy.accessibilityId(
                                    getAccessibilityId().split(": ", 2)[1]));
                case "className":
                    return getDriver().
                            findElements(By.className(getAccessibilityId().split(": ", 2)[1]));
                case "androidUIAutomator":
                    return getAndroidTestUIDriver().
                            findElements(AppiumBy.androidUIAutomator(
                                    getAccessibilityId().split(": ", 2)[1]));
                case "predicate":
                    return getIOSTestUIDriver().
                            findElements(AppiumBy.iOSNsPredicateString(getAccessibilityId().split(": ", 2)[1]));
                case "classChain":
                    return getIOSTestUIDriver().
                            findElements(AppiumBy.iOSClassChain(getAccessibilityId().split(": ", 2)[1]));
                case "name":
                    return getDriver().
                            findElements(By.name(getAccessibilityId().split(": ", 2)[1]));
                case "xpath":
                    return getDriver()
                            .findElements(By.xpath(getAccessibilityId().split(": ", 2)[1]));
                case "id":
                    return getDriver().findElements(By.id(getAccessibilityId().split(": ", 2)[1]));
                case "css":
                    return getDriver()
                            .findElements(By.cssSelector(getAccessibilityId().split(": ", 2)[1]));
                default:
                    UIAssert("The type of locator is not valid! " +
                            getAccessibilityId().split(": ")[0],
                            false
                    );
                    return new ArrayList();
            }
        }
        return getDriver().findElements(getAppiumElement());
    }

    public String asString() {
        try {
            if (!Configuration.automationType.equals(Configuration.DESKTOP_PLATFORM)) {
                if (elementUI != null)
                    return elementUI[index].toString();
                return getElementList().get(index).toString();
            } else {
                return $$(SelenideElement).get(index).toString();
            }
        } catch (Throwable e) {
            takeScreenshotsAllure();
            throw new TestUIException(e.getMessage());
        }
    }

    public UIElement get(int i) {
        if (elementUI != null)
            return elementUI[i];
        return new Element(
                element,
                SelenideElement,
                iOSElement,
                i,
                true,
                accessibilityId,
                accessibilityIdiOS
        );
    }

    public UIElement first() {
        if (elementUI != null)
            return elementUI[0];
        return new Element(
                element,
                SelenideElement,
                iOSElement,
                0,
                true,
                accessibilityId,
                accessibilityIdiOS
        );
    }

    public int size() {
        if (!Configuration.automationType.equals(Configuration.DESKTOP_PLATFORM)) {
            try {
                if (elementUI != null)
                    return elementUI.length;
                return getElementList().size();
            } catch (Exception e) {
                return 0;
            }
        } else {
            try {
                return $$(SelenideElement).size();
            } catch (Throwable e) {
                takeScreenshotsAllure();
                throw new TestUIException(e.getMessage());
            }
        }
    }

    public Dimension getSize() {
        if (!Configuration.automationType.equals(Configuration.DESKTOP_PLATFORM)) {
            try {
                return ((WebElement) getElementList().get(index)).getSize();
            } catch (Exception e) {
                return new Dimension(0,0);
            }
        } else {
            try {
                return $$(SelenideElement).get(index).getSize();
            } catch (Throwable e) {
                takeScreenshotsAllure();
                throw new TestUIException(e.getMessage());
            }
        }
    }

    public UIElement findByVisible() {
        if (!Configuration.automationType.equals(Configuration.DESKTOP_PLATFORM)) {
            long t= System.currentTimeMillis();
            long end = t+(Configuration.timeout * 1000);
            while(System.currentTimeMillis() < end) {
                if (elementUI != null) {
                    for (UIElement uiElement : elementUI) {
                        if (uiElement.isVisible()) {
                            return uiElement;
                        }
                    }
                } else {
                    for (int i = 0; i < size(); i++) {
                        if (visible(getAppiumElement(), getAccessibilityId(), i)) {
                            return new Element(
                                    element,
                                    SelenideElement,
                                    iOSElement,
                                    i,
                                    true,
                                    accessibilityId,
                                    accessibilityIdiOS
                            );
                        }
                    }
                }
            }
        } else {
            long t= System.currentTimeMillis();
            long end = t+(Configuration.timeout * 1000);
            while(System.currentTimeMillis() < end) {
                for (int i = 0; i < size(); i++) {
                    if ($$(SelenideElement).get(i)
                            .is(com.codeborne.selenide.Condition.visible)) {
                        return new Element(
                                element,
                                SelenideElement,
                                iOSElement,
                                i,
                                true,
                                accessibilityId,
                                accessibilityIdiOS
                        );
                    }
                }
            }
        }
        takeScreenshotsAllure();
        throw new TestUIException(
                "No visible element with this selector: " +
                        element.toString()
        );
    }

    public UICollection waitUntilAllVisible(int seconds) {
        long t = System.currentTimeMillis();
        List<Thread> threads = new ArrayList<>();
        for (UIElement uiElement : elementUI) {
            Thread thread;
            if (Configuration.automationType.equals(Configuration.DESKTOP_PLATFORM)) {
                WebDriver driver = getSelenideDriver();
                thread = new Thread(() -> waitUntilVisible(driver, uiElement, seconds));
                threads.add(thread);
            } else if (Configuration.automationType.equals(Configuration.IOS_PLATFORM)) {
                IOSDriver driver = getIOSTestUIDriver();
                thread = new Thread(() -> waitUntilVisible(driver, uiElement, seconds));
                threads.add(thread);
            } else {
                AndroidDriver driver = getAndroidTestUIDriver();
                thread = new Thread(() -> waitUntilVisible(driver, uiElement, seconds));
                threads.add(thread);
            }
            thread.start();
        }
        for (Thread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                throw new TestUIException(e.getMessage());
            }
        }
        lastCommandTime = System.currentTimeMillis() - t;
        if (lastCommandTime > seconds * 1000L)
            throw new TestUIException("Collection took more than " + seconds + "s to get found");
        timeErrorBar = elementUI[0].waitFor(5).untilIsVisible().getLastCommandTime();
        lastCommandTime = lastCommandTime - timeErrorBar;
        putLogDebug("Collection of elements visible after %d ± %d ms", lastCommandTime, timeErrorBar);

        return this;
    }



    private void waitUntilVisible(WebDriver driver, UIElement element, int seconds) {
        setDriver(driver);
        element.waitFor(seconds).untilIsVisible();
    }

    private void waitUntilVisible(AndroidDriver driver, UIElement element, int seconds) {
        setDriver(driver);
        element.waitFor(seconds).untilIsVisible();
    }

    private void waitUntilVisible(IOSDriver driver, UIElement element, int seconds) {
        setDriver(driver);
        element.waitFor(seconds).untilIsVisible();
    }

    public int getLastCommandTime() {
        return (int) lastCommandTime;
    }

    public int getTimeErrorBar() {
        return (int) lastCommandTime;
    }

    public UIElement findByText(String text) {
        if (!Configuration.automationType.equals(Configuration.DESKTOP_PLATFORM)) {
            long t= System.currentTimeMillis();
            long end = t+(Configuration.timeout * 1000L);
            while(System.currentTimeMillis() < end) {
                if (elementUI != null) {
                    for (UIElement uiElement : elementUI) {
                        if (uiElement.isVisible() && uiElement.getText().contains(text)) {
                            return uiElement;
                        }
                    }
                } else {
                    for (int i = 0; i < size(); i++) {
                        if (containsText(getAppiumElement(), getAccessibilityId(), i, text)) {
                            return new Element(
                                    element,
                                    SelenideElement,
                                    iOSElement,
                                    i,
                                    true,
                                    accessibilityId,
                                    accessibilityIdiOS
                            );
                        }
                    }
                }
            }
        } else {
            long t= System.currentTimeMillis();
            long end = t+(Configuration.timeout * 1000L);
            while(System.currentTimeMillis() < end) {
                for (int i = 0; i < size(); i++) {
                    if ($$(SelenideElement).get(i)
                            .is(com.codeborne.selenide.Condition.text(text))) {
                        return new Element(
                                element,
                                SelenideElement,
                                iOSElement,
                                i,
                                true,
                                accessibilityId,
                                accessibilityIdiOS
                        );
                    }
                }
            }
        }
        takeScreenshotsAllure();
        throw new TestUIException(
                "No visible element with that text '" +
                        text +
                        "' and this selector: " +
                        element.toString()
        );
    }

    public UIElement findByValue(String value) {
        if (!Configuration.automationType.equals(Configuration.DESKTOP_PLATFORM)) {
            long t= System.currentTimeMillis();
            long end = t+(Configuration.timeout * 1000L);
            while(System.currentTimeMillis() < end) {
                if (elementUI != null) {
                    for (UIElement uiElement : elementUI) {
                        if (uiElement.isVisible() && uiElement.getValue().contains(value)) {
                            return uiElement;
                        }
                    }
                } else {
                    for (int i = 0; i < size(); i++) {
                        if (containsAttribute(getAppiumElement(), getAccessibilityId(), i,
                                "value", value)) {
                            return new Element(
                                    element,
                                    SelenideElement,
                                    iOSElement,
                                    i,
                                    true,
                                    accessibilityId,
                                    accessibilityIdiOS
                            );
                        }
                    }
                }
            }
        } else {
            long t= System.currentTimeMillis();
            long end = t+(Configuration.timeout * 1000L);
            while(System.currentTimeMillis() < end) {
                for (int i = 0; i < size(); i++) {
                    if ($$(SelenideElement).get(i)
                            .is(com.codeborne.selenide.Condition.value(value))) {
                        return new Element(
                                element,
                                SelenideElement,
                                iOSElement,
                                i,
                                true,
                                accessibilityId,
                                accessibilityIdiOS
                        );
                    }
                }
            }
        }
        takeScreenshotsAllure();
        throw new TestUIException(
                "No visible element with that value '" +
                        value +
                        "' and this selector: " +
                        element.toString()
        );
    }

    public UIElement findByEnabled() {
        if (!Configuration.automationType.equals(Configuration.DESKTOP_PLATFORM)) {
            long t= System.currentTimeMillis();
            long end = t+(Configuration.timeout * 1000L);
            while(System.currentTimeMillis() < end) {
                if (elementUI != null) {
                    for (UIElement uiElement : elementUI) {
                        if (uiElement.isEnabled()) {
                            return uiElement;
                        }
                    }
                } else {
                    for (int i = 0; i < size(); i++) {
                        if (enable(getAppiumElement(), getAccessibilityId(), i)) {
                            return new Element(
                                    element,
                                    SelenideElement,
                                    iOSElement,
                                    i,
                                    true,
                                    accessibilityId,
                                    accessibilityIdiOS
                            );
                        }
                    }
                }
            }
        } else {
            long t= System.currentTimeMillis();
            long end = t+(Configuration.timeout * 1000L);
            while(System.currentTimeMillis() < end) {
                for (int i = 0; i < size(); i++) {
                    if ($$(SelenideElement).get(i).
                            is(com.codeborne.selenide.Condition.enabled)) {
                        return new Element(
                                element,
                                SelenideElement,
                                iOSElement,
                                i,
                                true,
                                accessibilityId,
                                accessibilityIdiOS
                        );
                    }
                }
            }
        }
        takeScreenshotsAllure();
        throw new TestUIException(
                "No enabled element with this selector: " +
                        element.toString()
        );
    }
}
