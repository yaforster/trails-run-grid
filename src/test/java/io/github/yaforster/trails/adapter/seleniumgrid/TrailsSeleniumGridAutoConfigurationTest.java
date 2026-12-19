package io.github.yaforster.trails.adapter.seleniumgrid;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.yaforster.trails.sdk.composition.TrailsBrowserRegistration;
import io.github.yaforster.trails.app.services.CapabilityContributor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

class TrailsSeleniumGridAutoConfigurationTest {

    @Test
    @DisplayName("Register one Grid browser")
    void shouldRegisterOneGridBrowser() {
        new ApplicationContextRunner().withConfiguration(
                AutoConfigurations.of(TrailsSeleniumGridAutoConfiguration.class))
                                      .withPropertyValues(
                                              "trails.adapter.selenium-grid.grid-url=http://selenium-hub:4444")
                                      .run(context -> {
                                          assertThat(context).hasSingleBean(TrailsBrowserRegistration.class);
                                      });
    }

    @Test
    @DisplayName("Identify the registered browser as Selenium Grid")
    void shouldIdentifyTheGridBrowser() {
        new ApplicationContextRunner().withConfiguration(
                AutoConfigurations.of(TrailsSeleniumGridAutoConfiguration.class))
                                      .withPropertyValues(
                                              "trails.adapter.selenium-grid.grid-url=http://selenium-hub:4444")
                                      .run(context -> {
                                          assertThat(context.getBean(TrailsBrowserRegistration.class)
                                                            .adapterId()
                                                            .value()).isEqualTo("selenium-grid");
                                      });
    }

    @Test
    @DisplayName("Register one capability contributor for Grid")
    void shouldRegisterOneGridCapabilityContributor() {
        new ApplicationContextRunner().withConfiguration(
                AutoConfigurations.of(TrailsSeleniumGridAutoConfiguration.class))
                                      .withPropertyValues(
                                              "trails.adapter.selenium-grid.grid-url=http://selenium-hub:4444")
                                      .run(context -> {
                                          assertThat(context).hasSingleBean(CapabilityContributor.class);
                                      });
    }

    @Test
    @DisplayName("Reject a missing Grid URL before readiness")
    void shouldRejectAMissingGridUrlBeforeReadiness() {
        new ApplicationContextRunner().withConfiguration(
                AutoConfigurations.of(TrailsSeleniumGridAutoConfiguration.class))
                                      .run(context -> {
                                          assertThat(context.getStartupFailure()).hasRootCauseMessage(
                                                  "trails.adapter.selenium-grid.grid-url must be configured as an absolute HTTP(S) URL");
                                      });
    }

    @Test
    @DisplayName("Grid defaults to one session creation attempt")
    void shouldDefaultToOneExplicitSessionAttempt() {
        new ApplicationContextRunner().withConfiguration(
                AutoConfigurations.of(TrailsSeleniumGridAutoConfiguration.class))
                                      .withPropertyValues(
                                              "trails.adapter.selenium-grid.grid-url=http://selenium-hub:4444")
                                      .run(context -> {
                                          GridProperties properties = context.getBean(GridProperties.class);
                                          assertThat(properties.sessionMaxAttempts()).isEqualTo(1);
                                      });
    }

    @Test
    @DisplayName("Grid defaults to a thirty-second download timeout")
    void shouldDefaultToThirtySecondDownloadTimeout() {
        new ApplicationContextRunner().withConfiguration(
                AutoConfigurations.of(TrailsSeleniumGridAutoConfiguration.class))
                                      .withPropertyValues(
                                              "trails.adapter.selenium-grid.grid-url=http://selenium-hub:4444")
                                      .run(context -> {
                                          GridProperties properties = context.getBean(GridProperties.class);
                                          assertThat(properties.fileDownloadTimeoutMillis()).isEqualTo(30_000);
                                      });
    }

}
