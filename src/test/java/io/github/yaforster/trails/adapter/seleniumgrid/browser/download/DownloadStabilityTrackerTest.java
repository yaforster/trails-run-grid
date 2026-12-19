package io.github.yaforster.trails.adapter.seleniumgrid.browser.download;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DownloadStabilityTrackerTest {

    @Test
    @DisplayName("Accept downloads when three consecutive observations are unchanged")
    void shouldAcceptDownloads_whenThreeConsecutiveObservationsAreUnchanged() {
        DownloadStabilityTracker tracker = new DownloadStabilityTracker();
        List<DownloadSnapshot> files = List.of(new DownloadSnapshot("invoice.pdf", 42, 100));
        tracker.observeSnapshots(files);
        tracker.observeSnapshots(files);

        assertThat(tracker.observeSnapshots(files)).contains(files);
    }

    @Test
    @DisplayName("Restart stability window when file size changes")
    void shouldRestartStabilityWindow_whenFileSizeChanges() {
        DownloadStabilityTracker tracker = new DownloadStabilityTracker();
        List<DownloadSnapshot> initial = List.of(new DownloadSnapshot("invoice.pdf", 42, 100));
        List<DownloadSnapshot> growing = List.of(new DownloadSnapshot("invoice.pdf", 84, 100));
        tracker.observeSnapshots(initial);
        tracker.observeSnapshots(initial);

        assertThat(tracker.observeSnapshots(growing)).isEmpty();
    }

    @Test
    @DisplayName("Restart stability window when downloads disappear")
    void shouldRestartStabilityWindow_whenDownloadsDisappear() {
        DownloadStabilityTracker tracker = new DownloadStabilityTracker();
        List<DownloadSnapshot> files = List.of(new DownloadSnapshot("invoice.pdf", 42, 100));
        tracker.observeSnapshots(files);
        tracker.observeSnapshots(files);
        tracker.observeSnapshots(List.of());

        assertThat(tracker.observeSnapshots(files)).isEmpty();
    }

    @Test
    @DisplayName("Accept an empty inventory on the third observation")
    void shouldAcceptAnEmptyInventoryOnTheThirdObservation() {
        DownloadStabilityTracker tracker = new DownloadStabilityTracker();
        tracker.observeSnapshots(List.of());
        tracker.observeSnapshots(List.of());

        assertThat(tracker.observeSnapshots(List.of())).contains(List.of());
    }

    @Test
    @DisplayName("Keep the first two empty observations pending")
    void shouldKeepEmptyInventoryPendingBeforeThirdObservation() {
        DownloadStabilityTracker tracker = new DownloadStabilityTracker();
        tracker.observeSnapshots(List.of());

        assertThat(tracker.observeSnapshots(List.of())).isEmpty();
    }

    @Test
    @DisplayName("Restart the empty window when a download appears")
    void shouldRestartEmptyInventoryWindowWhenDownloadAppears() {
        DownloadStabilityTracker tracker = new DownloadStabilityTracker();
        List<DownloadSnapshot> files = List.of(new DownloadSnapshot("invoice.pdf", 42, 100));
        tracker.observeSnapshots(List.of());
        tracker.observeSnapshots(List.of());

        assertThat(tracker.observeSnapshots(files)).isEmpty();
        assertThat(tracker.observeSnapshots(List.of())).isEmpty();
        assertThat(tracker.observeSnapshots(List.of())).isEmpty();

        assertThat(tracker.observeSnapshots(List.of())).contains(List.of());
    }
}
