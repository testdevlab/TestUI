package testUI.Utils;

import org.openqa.selenium.Capabilities;
import testUI.Configuration;

import static testUI.Utils.Logger.putLogError;

public class TestUIException extends RuntimeException {
    public TestUIException(String errorMessage, Throwable err) {
        super(errorMessage, err);
    }

    public TestUIException(String errorMessage) {
        super(errorMessage);
        putLogError(errorMessage);
    }

    /**
     * Selenium repeats the requested capabilities in its error, so secret values are masked
     */
    public static TestUIException driverNotCreated(Throwable cause, Capabilities capabilities) {
        return withMaskedCause(
                "Could not create driver! Check that the devices are correctly connected and in debug mode",
                cause, capabilities);
    }

    /**
     * Keeps the cause unless a message in its chain contains a secret capability value;
     * then the masked chain is added to the message instead
     */
    public static TestUIException withMaskedCause(String message, Throwable cause, Capabilities capabilities) {
        StringBuilder maskedChain = new StringBuilder();
        boolean hasSecret = false;
        for (Throwable error = cause; error != null; error = error.getCause()) {
            String errorMessage = String.valueOf(error.getMessage());
            String maskedMessage = Logger.maskSecrets(errorMessage, capabilities);
            hasSecret |= !maskedMessage.equals(errorMessage);
            maskedChain.append("\n").append(error.getClass().getName()).append(": ").append(maskedMessage);
        }
        if (!hasSecret) {
            return new TestUIException(message, cause);
        }
        TestUIException exception = new TestUIException(message + maskedChain, null);
        exception.setStackTrace(cause.getStackTrace());
        return exception;
    }

    public static void handleError(String message) {
        if (Configuration.softAsserts) Logger.putSoftAssert(message);
        else throw new TestUIException(message);
    }
}
