package io.github.yaforster.trails.adapter.seleniumgrid;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.yaforster.trails.core.test.Browser;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.remote.CapabilityType;

class GridDriverProviderTest {

    @ParameterizedTest
    @EnumSource(Browser.class)
    void shouldUseEagerNavigationAndManagedDownloadsForEveryBrowser(Browser browser) {
        Capabilities capabilities = GridDriverProvider.browserCapabilities(browser);

        assertThat(capabilities.getCapability("se:downloadsEnabled")).isEqualTo(true);
        assertThat(capabilities.getCapability(CapabilityType.PAGE_LOAD_STRATEGY)).isEqualTo(
                PageLoadStrategy.EAGER.toString());
    }

    @ParameterizedTest
    @EnumSource(Browser.class)
    void shouldDeferNavigationUntilTheFirstConfiguredWait_whenRequested(Browser browser) {
        Capabilities capabilities = GridDriverProvider.browserCapabilities(browser, true);

        assertThat(capabilities.getCapability(CapabilityType.PAGE_LOAD_STRATEGY)).isEqualTo(
                PageLoadStrategy.NONE.toString());
    }

    @Test
    void shouldSavePdfWithoutPrompts_whenOpeningChrome() {
        Capabilities capabilities = GridDriverProvider.browserCapabilities(Browser.CHROME);
        Map<?, ?> chromeOptions = (Map<?, ?>) capabilities.getCapability("goog:chromeOptions");

        assertThat(chromeOptions.get("prefs")).isEqualTo(
                Map.of("download.default_directory", "/home/seluser/Downloads", "download.prompt_for_download", false,
                        "download.open_pdf_in_system_reader", false, "plugins.always_open_pdf_externally", true,
                        "credentials_enable_service", false, "profile.password_manager_enabled", false));
    }
}
