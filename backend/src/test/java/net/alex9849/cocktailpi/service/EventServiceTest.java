package net.alex9849.cocktailpi.service;

import net.alex9849.cocktailpi.model.eventaction.EventAction;
import net.alex9849.cocktailpi.model.eventaction.EventActionInformation;
import net.alex9849.cocktailpi.model.eventaction.RunningAction;
import net.alex9849.cocktailpi.repository.EventActionRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

class EventServiceTest {
    private EventService eventService;
    private final List<BlockingAction> actions = new ArrayList<>();

    /** An action that runs until it is released or interrupted. */
    private static class BlockingAction extends EventAction {
        final CountDownLatch started = new CountDownLatch(1);
        final CountDownLatch release = new CountDownLatch(1);
        volatile boolean interrupted;

        BlockingAction(long id, String... executionGroups) {
            setId(id);
            setExecutionGroups(new HashSet<>(Arrays.asList(executionGroups)));
        }

        @Override
        public void trigger(RunningAction runningAction) {
            started.countDown();
            try {
                release.await();
            } catch (InterruptedException e) {
                interrupted = true;
            }
        }

        @Override
        public String getDescription() {
            return "blocking";
        }
    }

    @BeforeEach
    void setUp() {
        eventService = new EventService();
        ReflectionTestUtils.setField(eventService, "webSocketService", Mockito.mock(WebSocketService.class));
        ReflectionTestUtils.setField(eventService, "eventActionRepository", Mockito.mock(EventActionRepository.class));
    }

    @AfterEach
    void tearDown() {
        actions.forEach(a -> a.release.countDown());
    }

    private BlockingAction start(long id, String... groups) throws InterruptedException {
        BlockingAction action = new BlockingAction(id, groups);
        actions.add(action);
        eventService.startActionAndBroadcastStatus(action);
        assertThat(action.started.await(2, TimeUnit.SECONDS)).isTrue();
        return action;
    }

    private Map<Long, EventActionInformation.Status> statusByActionId() {
        Map<Long, EventActionInformation.Status> result = new HashMap<>();
        for (EventActionInformation info : eventService.getRunningActionsInformation()) {
            result.put(info.getEventActionId(), info.getStatus());
        }
        return result;
    }

    private void awaitStatus(long actionId, EventActionInformation.Status status) {
        await().atMost(3, TimeUnit.SECONDS).until(() -> statusByActionId().get(actionId) == status);
    }

    @Test
    void actionsWithoutExecutionGroupsRunInParallel() throws Exception {
        start(1);
        start(2);

        assertThat(statusByActionId()).containsEntry(1L, EventActionInformation.Status.RUNNING)
                .containsEntry(2L, EventActionInformation.Status.RUNNING);
    }

    @Test
    void restartingAnActionCancelsTheRunningInstance() throws Exception {
        BlockingAction first = start(1);
        start(1);

        await().atMost(3, TimeUnit.SECONDS).until(() -> first.interrupted);
        assertThat(statusByActionId()).containsEntry(1L, EventActionInformation.Status.RUNNING);
    }

    @Test
    void actionWithExecutionGroupCancelsActionsOfOtherGroups() throws Exception {
        BlockingAction other = start(1, "music");
        BlockingAction same = start(2, "light");
        BlockingAction noGroup = start(3);

        start(4, "light");

        await().atMost(3, TimeUnit.SECONDS).until(() -> other.interrupted);
        assertThat(same.interrupted).isFalse();
        assertThat(noGroup.interrupted).isFalse();
        assertThat(statusByActionId())
                .containsEntry(1L, EventActionInformation.Status.STOPPED)
                .containsEntry(2L, EventActionInformation.Status.RUNNING)
                .containsEntry(3L, EventActionInformation.Status.RUNNING);
    }

    @Test
    void cancelledActionIsStopped() throws Exception {
        BlockingAction action = start(1);
        long runId = eventService.getRunningActionsInformation().get(0).getRunId();

        assertThat(eventService.cancelRunningAction(runId)).isTrue();

        await().atMost(3, TimeUnit.SECONDS).until(() -> action.interrupted);
        assertThat(statusByActionId()).containsEntry(1L, EventActionInformation.Status.STOPPED);
        assertThat(eventService.cancelRunningAction(runId)).isFalse();
    }

    /**
     * Regression: cancelling an action waited (while holding the service lock) until all OTHER running actions
     * had finished. The cancel request hung, and when the other action then finished, it deadlocked the event system.
     */
    @Test
    @Timeout(10)
    void cancellingAnActionDoesNotWaitForOtherActions() throws Exception {
        BlockingAction longRunning = start(1);
        BlockingAction toCancel = start(2);
        long runId = eventService.getRunningActionsInformation().stream()
                .filter(i -> i.getEventActionId() == 2).findFirst().orElseThrow().getRunId();

        Thread canceller = new Thread(() -> eventService.cancelRunningAction(runId));
        canceller.start();
        canceller.join(2000);

        assertThat(canceller.isAlive()).as("cancel request still blocked").isFalse();
        await().atMost(3, TimeUnit.SECONDS).until(() -> toCancel.interrupted);
        assertThat(statusByActionId()).containsEntry(1L, EventActionInformation.Status.RUNNING);

        longRunning.release.countDown();
        awaitStatus(1, EventActionInformation.Status.STOPPED);
    }


    @Test
    @Timeout(10)
    void actionsCanFinishIndependentlyOfEachOther() throws Exception {
        BlockingAction longRunning = start(1);
        BlockingAction shortRunning = start(2);

        shortRunning.release.countDown();
        awaitStatus(2, EventActionInformation.Status.STOPPED);
        assertThat(statusByActionId()).containsEntry(1L, EventActionInformation.Status.RUNNING);

        longRunning.release.countDown();
        awaitStatus(1, EventActionInformation.Status.STOPPED);
    }
}
