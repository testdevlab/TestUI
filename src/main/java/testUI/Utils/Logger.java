package testUI.Utils;

import io.netty.handler.logging.LogLevel;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.MutableCapabilities;
import testUI.Configuration;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.MissingFormatArgumentException;

import static testUI.Configuration.testUILogLevel;

public class Logger {
    public static final String ANSI_RESET = "\u001B[0m";
    public static final String ANSI_RED = "\u001B[31m";
    public static final String ANSI_YELLOW = "\u001B[33m";
    public static final String ANSI_PURPLE = "\u001B[35m";
    private static final String[] SECRET_NAMES =
            {"token", "accesskey", "access_key", "access-key", "password", "secret", "apikey", "api_key", "api-key"};
    private static final String MASK = "*****";
    // Shorter values, such as a debug keystore password, are too common to replace in free text
    private static final int MIN_SECRET_LENGTH = 8;

    /**
     * @return the capabilities as text, with secret values (tokens, access keys, passwords) masked,
     * also inside vendor options such as bstack:options
     */
    public static String maskSecrets(Capabilities capabilities) {
        MutableCapabilities masked = new MutableCapabilities();
        capabilities.asMap().forEach((name, value) -> masked.setCapability(name, mask(name, value)));
        return masked.toString();
    }

    private static Object mask(String name, Object value) {
        if (isSecret(name)) {
            return MASK;
        }
        if (value instanceof Map) {
            Map<Object, Object> masked = new LinkedHashMap<>();
            ((Map<?, ?>) value).forEach((key, nested) -> masked.put(key, mask(String.valueOf(key), nested)));
            return masked;
        }
        return value;
    }

    /**
     * Masks the values of secret capabilities wherever they appear in the text,
     * e.g. in a driver error, which repeats the requested capabilities
     */
    public static String maskSecrets(String text, Capabilities capabilities) {
        if (text == null || capabilities == null) {
            return text;
        }
        for (String secret : secretValues(capabilities.asMap())) {
            text = text.replace(secret, MASK);
            // Selenium shortens values over 30 characters to their first 27 when printing capabilities
            if (secret.length() > 30) {
                text = text.replace(secret.substring(0, 27), MASK);
            }
        }
        return text;
    }

    private static List<String> secretValues(Map<?, ?> capabilities) {
        List<String> secrets = new ArrayList<>();
        capabilities.forEach((name, value) -> {
            if (value instanceof Map) {
                secrets.addAll(secretValues((Map<?, ?>) value));
            } else if (isSecret(String.valueOf(name)) && value instanceof String
                    && ((String) value).length() >= MIN_SECRET_LENGTH) {
                secrets.add((String) value);
            }
        });
        return secrets;
    }

    private static boolean isSecret(String capabilityName) {
        String name = capabilityName.toLowerCase();
        for (String secretName : SECRET_NAMES) {
            if (name.contains(secretName)) {
                return true;
            }
        }
        return name.endsWith(".key"); // e.g. browserstack.key
    }

    public static void putLogInfo(String log, Object... arg) {
        if (testUILogLevel != LogLevel.INFO && testUILogLevel != LogLevel.DEBUG)
            return;

        String sf1 = formatString(log, arg);
        log(LogLevel.INFO, sf1);
    }

    public static void putLogDebug(String log, Object ...arg) {
        if (testUILogLevel == LogLevel.DEBUG) {
            String sf1 = formatString(log, arg);
            log(LogLevel.DEBUG, sf1);
        }
    }

    public static void putLogError(String log, Object ...arg) {
        String sf1 = formatString(log, arg);
        log(LogLevel.ERROR, sf1);
    }

    public static void putSoftAssert(String log, Object ...arg) {
        String sf1 = formatString(log, arg);
        log(LogLevel.ERROR, sf1);
        Configuration.testUIErrors.add(sf1);
    }

    public static void putLogWarn(String log, Object ...arg) {
        String sf1 = formatString(log, arg);
        log(LogLevel.WARN, sf1);
    }

    private static void log(LogLevel logLevel, String message) {
        Date date = new Date();
        SimpleDateFormat jdf = new SimpleDateFormat("yyyy.MM.dd HH:mm:ss.SSS");

        String color;
        switch (logLevel) {
            case ERROR:
                color = ANSI_RED;
                break;
            case WARN:
                color = ANSI_YELLOW;
                break;
            default:
                color = ANSI_PURPLE;
                break;
        }

        System.out.printf(
                color + "[%s] %s: %s %s\n",
                logLevel, jdf.format(date), message, ANSI_RESET
        );
    }

    private static String formatString(String log, Object... arg) {
        try {
            if (arg.length != 0) return String.format(log, arg);
            else return log;
        } catch (MissingFormatArgumentException e) {
            return log + "\n There was an error while formatting the previous message:\n" + e.getMessage();
        }
    }
}
