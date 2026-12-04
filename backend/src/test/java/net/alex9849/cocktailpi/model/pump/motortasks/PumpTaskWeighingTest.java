package net.alex9849.cocktailpi.model.pump.motortasks;

import net.alex9849.cocktailpi.model.pump.JobMetrics;
import net.alex9849.cocktailpi.model.pump.LoadCellReader;
import net.alex9849.cocktailpi.model.pump.StepperPump;
import net.alex9849.cocktailpi.service.pumps.PumpTaskExecutor;
import net.alex9849.motorlib.motor.Direction;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;

import static net.alex9849.cocktailpi.testsupport.TestData.automated;
import static net.alex9849.cocktailpi.testsupport.TestData.stepperPump;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

class PumpTaskWeighingTest {

    private static JobMetrics runToEnd(PumpTask task) {
        PumpTaskExecutor.getInstance().submit(task);
        await().atMost(Duration.ofSeconds(10)).until(task::isFinished);
        return task.getJobMetrics();
    }

    @Test
    void weighsWhatArrivedInTheGlassOnceItStoppedDripping() {
        StepperPump pump = stepperPump(automated("Gin"), 1000, 1000, 20000, 100000);
        LoadCellReader scale = Mockito.mock(LoadCellReader.class);
        Mockito.when(scale.readFromNow(7)).thenReturn(CompletableFuture.completedFuture(10L), CompletableFuture.completedFuture(52L));
        StepperMotorTask task = new StepperMotorTask(null, pump, Direction.FORWARD, false, 2000);
        task.weighWith(scale, false);

        assertThat(runToEnd(task).getMlMeasured()).isEqualTo(42);
    }

    @Test
    void runsUnweighedIfTheLoadCellDoesNotAnswer() {
        StepperPump pump = stepperPump(automated("Gin"), 1000, 1000, 20000, 100000);
        LoadCellReader scale = Mockito.mock(LoadCellReader.class);
        Mockito.when(scale.readFromNow(7)).thenReturn(new CompletableFuture<>());
        StepperMotorTask task = new StepperMotorTask(null, pump, Direction.FORWARD, false, 2000);
        task.weighWith(scale, false);

        JobMetrics metrics = runToEnd(task);

        assertThat(metrics.getMlMeasured()).isNull();
        assertThat(metrics.getStepsMade()).isEqualTo(2000);
    }

    @Test
    void stopsFillingAnEmptyTubeOnceLiquidArrivesInTheGlass() {
        StepperPump pump = stepperPump(automated("Gin"), 1000, 1000, 2000, 100000);
        pump.setPumpedUp(false);
        LoadCellReader scale = Mockito.mock(LoadCellReader.class);
        Mockito.when(scale.readFromNow(7)).thenReturn(CompletableFuture.completedFuture(10L));
        long start = System.currentTimeMillis();
        // a short touch, then the liquid arrives after a second
        Mockito.when(scale.readCurrent(5)).thenAnswer(x -> {
            long t = System.currentTimeMillis() - start;
            return CompletableFuture.completedFuture(t < 300 ? 10L : t < 400 ? 80L : t < 1000 ? 10L : 16L);
        });
        StepperMotorTask task = new StepperMotorTask(null, pump, Direction.FORWARD, false, 100_000);
        task.weighWith(scale, true);

        JobMetrics metrics = runToEnd(task);

        assertThat(metrics.getMlMeasured()).isEqualTo(6);
        assertThat(metrics.getStepsMade()).isBetween(2000L, 5000L);
        assertThat(pump.isPumpedUp()).isTrue();
    }
}
