package io.github.yaforster.trails.adapter.seleniumgrid.browser;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.github.yaforster.trails.core.test.action.element.Locator;
import io.github.yaforster.trails.core.test.action.element.LocatorType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

class SeleniumElementInteractionsTest {

    @Test
    @DisplayName("Click returns the control tag")
    void shouldReturnTheControlTagWhenClicking() {
        WebElement element = mock();
        WebDriver driver = mock();
        when(element.isDisplayed()).thenReturn(true);
        when(element.isEnabled()).thenReturn(true);
        when(element.getTagName()).thenReturn("button");
        when(driver.findElement(By.cssSelector("#submit"))).thenReturn(element);
        SeleniumElementInteractions interactions = new SeleniumElementInteractions(driver);
        Locator locator = new Locator(LocatorType.CSS, "#submit");

        String elementDescription = interactions.click(locator);

        assertThat(elementDescription).isEqualTo("button");
    }

    @Test
    @DisplayName("Click reads the control tag only once")
    void shouldReadTheControlTagOnlyOnceWhenClicking() {
        WebElement element = mock();
        WebDriver driver = mock();
        when(element.isDisplayed()).thenReturn(true);
        when(element.isEnabled()).thenReturn(true);
        when(element.getTagName()).thenReturn("button");
        when(driver.findElement(By.cssSelector("#submit"))).thenReturn(element);
        SeleniumElementInteractions interactions = new SeleniumElementInteractions(driver);
        Locator locator = new Locator(LocatorType.CSS, "#submit");

        interactions.click(locator);

        verify(element, times(1)).getTagName();
    }
}
