package net.alex9849.cocktailpi.model.pump;

import net.alex9849.motorlib.pin.IInputPin;
import net.alex9849.motorlib.pin.IOutputPin;
import net.alex9849.motorlib.sensor.HX711;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LoadCellReaderTest {
    private static final int DATA_POINTS = 7;
    private LoadCellReader reader;

    /** Returns 0, 1, 2, ... and blocks forever after {@code stopAfter} samples (if set). */
    private static class FakeHX711 extends HX711 {
        final AtomicLong next = new AtomicLong();
        final CountDownLatch samplesTaken;
        final long stopAfter;

        FakeHX711(long stopAfter) {
            super(Mockito.mock(IInputPin.class), Mockito.mock(IOutputPin.class), 128);
            this.stopAfter = stopAfter;
            this.samplesTaken = new CountDownLatch((int) Math.max(0, stopAfter));
        }

        @Override
        public long read_once() throws InterruptedException {
            if (stopAfter > 0 && next.get() >= stopAfter) {
                Thread.sleep(Long.MAX_VALUE);
            }
            samplesTaken.countDown();
            return next.getAndIncrement();
        }
    }

    @AfterEach
    void tearDown() throws InterruptedException {
        if (reader != null) {
            reader.shutdown();
            reader.interrupt();
            reader.join(2000);
        }
    }

    /** 10 samples (0..9) were taken, then the sensor stalls -> the ring buffer holds 3..9. */
    private LoadCellReader readerWithTenSamples() throws InterruptedException {
        FakeHX711 hx711 = new FakeHX711(10);
        reader = new LoadCellReader(hx711, DATA_POINTS);
        assertThat(hx711.samplesTaken.await(5, TimeUnit.SECONDS)).isTrue();
        Thread.sleep(50); // let the reader store the last sample
        return reader;
    }

    @Test
    void readCurrentReturnsTheMedianOfTheWholeBuffer() throws Exception {
        LoadCellReader reader = readerWithTenSamples();

        assertThat(reader.readCurrent().get(1, TimeUnit.SECONDS)).isEqualTo(6); // median of 3..9
    }

    /** Regression: readCurrent(n) used the oldest instead of the newest samples (stale weight -> valve overshoot). */
    @Test
    void readCurrentWithFewRoundsUsesTheNewestSamples() throws Exception {
        LoadCellReader reader = readerWithTenSamples();

        assertThat(reader.readCurrent(1).get(1, TimeUnit.SECONDS)).isEqualTo(9);
        assertThat(reader.readCurrent(3).get(1, TimeUnit.SECONDS)).isEqualTo(8);  // median of 7, 8, 9
        assertThat(reader.readCurrent(2).get(1, TimeUnit.SECONDS)).isEqualTo(8);  // (8 + 9) / 2, truncated
    }

    @Test
    void readFromNowWaitsForNewSamples() throws Exception {
        FakeHX711 hx711 = new FakeHX711(0);
        reader = new LoadCellReader(hx711, DATA_POINTS);
        Thread.sleep(150); // buffer filled
        long before = hx711.next.get();

        long value = reader.readFromNow(3).get(2, TimeUnit.SECONDS);

        assertThat(value).isGreaterThanOrEqualTo(before);
    }

    @Test
    void readCurrentBeforeTheBufferIsFilledCompletesOnceItIs() throws Exception {
        FakeHX711 hx711 = new FakeHX711(0);
        reader = new LoadCellReader(hx711, DATA_POINTS);

        long value = reader.readCurrent().get(2, TimeUnit.SECONDS);

        assertThat(value).isGreaterThanOrEqualTo(3); // median of the first full buffer (0..6)
    }

    @Test
    void readFromNowRejectsMoreRoundsThanDataPoints() throws Exception {
        LoadCellReader reader = readerWithTenSamples();

        assertThatThrownBy(() -> reader.readFromNow(DATA_POINTS + 1)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void readingAfterShutdownFails() throws Exception {
        LoadCellReader reader = readerWithTenSamples();
        reader.shutdown();

        assertThatThrownBy(reader::readCurrent).hasMessageContaining("shut down");
    }
}
