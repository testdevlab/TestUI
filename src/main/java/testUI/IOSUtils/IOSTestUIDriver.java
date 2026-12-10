package testUI.IOSUtils;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.ios.IOSDriver;
import org.openqa.selenium.remote.DesiredCapabilities;
import testUI.Configuration;
import testUI.TestUIDriver;
import testUI.Utils.TestUIException;

import java.net.MalformedURLException;
import java.net.URL;

import static testUI.Utils.Logger.maskSecrets;
import static testUI.Configuration.getUsePort;
import static testUI.IOSUtils.IOCapabilities.setIOSCapabilities;
import static testUI.TestUIDriver.*;
import static testUI.TestUIDriver.getDriver;
import static testUI.UIUtils.putLog;
import static testUI.Utils.AppiumHelps.sleep;
import static testUI.Utils.Logger.putLogError;
import static testUI.Utils.Logger.putLogInfo;

public class IOSTestUIDriver {
    protected static void startFirstIOSDriver() {
        String url = Configuration.appiumUrl.isEmpty() ?
                "http://127.0.0.1:" + getUsePort().get(0) + "/wd/hub" : Configuration.appiumUrl;
        for (int i = 0; true; i++) {
            DesiredCapabilities cap = setIOSCapabilities(false);
            try {
                putLog("Starting Appium driver...");
                putLog("Caps: " + maskSecrets(cap));
                if (getDrivers().size() == 0) {
                    TestUIDriver.setDriver(new IOSDriver(
                                    new URL(url), cap) {});
                } else {
                    TestUIDriver.setDriver(new IOSDriver(
                                    new URL(url), cap) {}, 0);
                }
                Configuration.driver = 1;
                attachShutDownHookStopDriver(getDriver());
                return;
            } catch (Exception e) {
                putLogError("Could not create driver! retrying...\n" + maskSecrets(e.getMessage(), cap));
                sleep(500);
                if (i == 1) {
                    throw TestUIException.driverNotCreated(e, cap);
                }
            }
        }
    }

    protected static void startFirstIOSBrowserDriver(String urlOrRelativeUrl) {
        String url = Configuration.appiumUrl.isEmpty() ?
                "http://127.0.0.1:" + getUsePort().get(0) + "/wd/hub" : Configuration.appiumUrl;
        for (int i = 0; true; i++) {
            DesiredCapabilities cap = setIOSCapabilities(true);
            try {
                putLog("Starting Appium driver...");
                putLog("Caps: " + maskSecrets(cap));
                if (getDrivers().size() == 0) {
                    TestUIDriver.setDriver(new IOSDriver(new URL(url), cap) {});
                } else {
                    TestUIDriver.setDriver(new IOSDriver(new URL(url), cap) {}, 0);
                }
                Configuration.driver = 1;
                getDriver().get(urlOrRelativeUrl);
                attachShutDownHookStopDriver(getDriver());
                return;
            } catch (MalformedURLException e) {
                throw new TestUIException("Invalid Appium URL: " + url, e);
            } catch (Exception e) {
                putLogError("Could not create driver! retrying...");
                sleep(500);
                if (i == 0) {
                    throw TestUIException.withMaskedCause("Could not start the browser session", e, cap);
                }
            }
        }
    }

    protected static void startBrowserIOSDriver(
            DesiredCapabilities desiredCapabilities, String urlOrRelativeUrl) {
        String url = Configuration.appiumUrl.isEmpty() ?
                "http://127.0.0.1:" + getUsePort().get(getUsePort().size() - 1) + "/wd/hub" :
                Configuration.appiumUrl;
        for (int i = 0; i < 2; i++) {
            try {
                TestUIDriver.setDriver(new IOSDriver(
                        new URL(url), desiredCapabilities) {});
                Configuration.driver = getDrivers().size();
                getDriver().get(urlOrRelativeUrl);
                break;
            } catch (MalformedURLException e) {
                throw new TestUIException("Invalid Appium URL: " + url, e);
            } catch (Exception e) {
                putLogError("Could not create driver! retrying...");
                sleep(500);
                if (i == 1) {
                    throw TestUIException.withMaskedCause("Could not start the browser session", e, desiredCapabilities);
                }
            }
        }
    }

    private static void attachShutDownHookStopDriver(AppiumDriver driver) {
        Runtime.getRuntime().addShutdownHook(
                new Thread(() -> quitDriver(driver))
        );
    }

    private static void quitDriver(AppiumDriver driver) {
        try {
            driver.quit();
        } catch (Exception e) {
            putLogInfo("Driver already stopped");
        }
    }
}
