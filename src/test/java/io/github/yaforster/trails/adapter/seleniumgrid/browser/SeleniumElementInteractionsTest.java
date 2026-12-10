package io.github.yaforster.trails.adapter.seleniumgrid.browser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import io.github.yaforster.trails.core.test.action.element.Locator;
import io.github.yaforster.trails.core.test.action.element.LocatorType;
import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

class SeleniumElementInteractionsTest {

    @Test
    void clickReadsControlTagOnlyOnce() {
        AtomicInteger tagReads = new AtomicInteger();
        WebElement element = fakeButton(tagReads);
        WebDriver driver = fakeDriver(element);
        SeleniumElementInteractions interactions = new SeleniumElementInteractions(driver);

        String elementDescription = interactions.click(cssLocator());

        assertEquals("button", elementDescription);
        assertEquals(1, tagReads.get());
    }

    private WebElement fakeButton(AtomicInteger tagReads) {
        return proxy(WebElement.class, (method, arguments) -> switch (method) {
            case "isDisplayed", "isEnabled" -> true;
            case "getTagName" -> {
                tagReads.incrementAndGet();
                yield "button";
            }
            default -> null;
        });
    }

    private WebDriver fakeDriver(WebElement element) {
        return proxy(WebDriver.class, (method, arguments) -> method.equals("findElement") ? element : null);
    }

    @SuppressWarnings("unchecked")
    private <T> T proxy(Class<T> type, FakeMethod method) {
        return (T) Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type},
                (_, invokedMethod, arguments) -> method.invoke(invokedMethod.getName(), arguments));
    }

    private Locator cssLocator() {
        return new Locator(LocatorType.CSS, "#submit");
    }

    @FunctionalInterface
    private interface FakeMethod {
        Object invoke(String method, Object[] arguments);
    }
}
