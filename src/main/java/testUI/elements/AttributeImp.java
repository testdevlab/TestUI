package testUI.elements;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.WebElementCondition;
import org.openqa.selenium.By;
import testUI.Configuration;

import static testUI.Utils.WaitUntil.waitUntilHasAttribute;

public class AttributeImp extends TestUI implements testUI.elements.Attribute {
    private By AppiumElement;
    private By SelenideElement;
    private By iOSElement;
    private int time;
    private String Attribute;
    private boolean is;
    private String accessibilityId;
    private String accessibilityIdiOS;
    private int index;
    private boolean collection;

    protected AttributeImp(By AppiumElement,
                           By SelenideElement,
                           By iOSElement,
                           int index,
                           boolean collection,
                           String accessibilityId,
                           String accessibilityIdiOS,
                           String Attribute,
                           int time,
                           boolean is) {
        this.AppiumElement = AppiumElement;
        this.SelenideElement = SelenideElement;
        this.iOSElement = iOSElement;
        this.time = time;
        this.Attribute = Attribute;
        this.is = is;
        this.accessibilityId = accessibilityId;
        this.accessibilityIdiOS = accessibilityIdiOS;
        this.index = index;
        this.collection = collection;
    }

    private WebElementCondition condition(boolean hasCondition, WebElementCondition condition) {
        if (hasCondition)
            return condition;
        return Condition.not(condition);
    }

    public AttributeImp not() {
        return new AttributeImp(
                AppiumElement,
                SelenideElement,
                iOSElement,
                index,
                collection,
                accessibilityId,
                accessibilityIdiOS,
                Attribute,
                time,
                false
        );
    }

    public UIElement equalTo(String value) {
        if (!Configuration.automationType.equals(Configuration.DESKTOP_PLATFORM)) {
            if (collection) {
                waitUntilHasAttribute(
                        getAppiumElement(iOSElement, AppiumElement),
                        getAccesibilityId(accessibilityIdiOS, accessibilityId),
                        index,
                        time,
                        Attribute,
                        value,
                        is
                );
            } else {
                waitUntilHasAttribute(
                        getAppiumElement(iOSElement, AppiumElement),
                        getAccesibilityId(accessibilityIdiOS, accessibilityId),
                        time,
                        Attribute,
                        value,
                        is
                );
            }
        } else {
            selenideAssert(
                    condition(is, Condition.attribute(Attribute, value)),
                    time,
                    SelenideElement,
                    index,
                    collection
            );
        }
        return new Element(
                AppiumElement,
                SelenideElement,
                iOSElement,
                index,
                collection,
                accessibilityId,
                accessibilityIdiOS
        );
    }
}
