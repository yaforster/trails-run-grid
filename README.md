# Trails Selenium Grid Adapter

`io.github.yaforster:trails-run-grid` supplies the one complete remote browser capability for Trails. Its
Spring Boot autoconfiguration registers exactly one `TrailsBrowserRegistration` with adapter ID `selenium-grid`; it
does not expose a partial browser registration.

The adapter runs Chrome, Edge, and Firefox through Selenium Grid, enables managed downloads, converts downloaded PDFs
to Trails document results, and contributes the configured download timeout to `/api/capabilities`. Remote session
creation has explicit, bounded retry and per-browser admission limits. Failed session initialization closes any
partially created driver and makes that browser unavailable for the current test set.
Grid removes managed downloads when a WebDriver session ends, so cleanup needs no separate delete request. Sessions
use eager page loading; when a path starts with an explicit wait, navigation can overlap that wait and parsing is
confirmed before its screenshot. Empty download inventories are accepted after three 100 ms polls; listed files must
still have stable metadata before transfer. Add explicit waits when actions depend on late-loading page resources.

## Customer wrapper

Import `trails-bom`, then add `trails-sdk`, exactly one persistence adapter, and this adapter.

```xml
<dependency>
    <groupId>io.github.yaforster</groupId>
    <artifactId>trails-run-grid</artifactId>
</dependency>
```

```yaml
trails:
  adapter:
    selenium-grid:
      grid-url: http://selenium-hub:4444  # Required Grid endpoint
      # browser-base-url: http://trails-wrapper:8080  # Replaces loopback stage hosts
      file-download-timeout: 30s        # Maximum wait for downloads
      session-max-attempts: 1           # Session creation attempts
      maximum-concurrent-sessions: 10   # In-flight creation calls per browser
```

`grid-url` is required and must be an absolute HTTP(S) URI. `browser-base-url`, when set, replaces only a persisted
stage URL whose host is `localhost`, `127.0.0.1`, or `::1`; non-loopback stage URLs remain unchanged. All timeouts and
limits must be positive. `session-max-attempts` defaults to one, so no browser action is retried implicitly.

## Download diagnostics

Suppressed download storage, transfer/read, and cleanup exceptions are logged at WARN with their causes. Collection
timeouts are logged at DEBUG because a session may legitimately have no downloads. Listed files require three stable
metadata observations before transfer. Enable DEBUG for the collector to diagnose these timeouts.
Expected missing elements and stale-element retries remain quiet.

```yaml
logging:
  level:
    io.github.yaforster.trails.adapter.seleniumgrid.browser.download.SeleniumDownloadCollector: DEBUG
```

## Execution timing

The SDK's `io.github.yaforster.trails.core.timing.ExecutionTiming` logger includes Grid session shutdown.
Set it to DEBUG for individual operations as shown in the SDK README.
Grid adapter logs emitted during execution inherit the SDK's MDC fields. Configure the wrapper's log pattern as shown
in the SDK README to display them. Grid server logs remain separate.
