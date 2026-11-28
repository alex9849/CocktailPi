package net.alex9849.cocktailpi.service.pumps;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PumpLockServiceTest {
    private final PumpLockService locks = new PumpLockService();
    private final Object cocktailFactory = new Object();
    private final Object maintenance = new Object();

    @Test
    void pumpLockIsExclusivePerOwner() {
        locks.acquirePumpLock(1, cocktailFactory);

        assertThat(locks.isPumpLocked(1)).isTrue();
        assertThat(locks.isPumpLocked(2)).isFalse();
        assertThat(locks.testAndAcquirePumpLock(1, maintenance)).isFalse();
        assertThat(locks.testAndAcquirePumpLock(2, maintenance)).isTrue();
        assertThatThrownBy(() -> locks.acquirePumpLock(1, maintenance)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> locks.releasePumpLock(1, maintenance)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void pumpLockIsReentrantAndReleasedAfterTheLastRelease() {
        locks.acquirePumpLock(1, cocktailFactory);
        locks.acquirePumpLock(1, cocktailFactory);

        locks.releasePumpLock(1, cocktailFactory);
        assertThat(locks.canAcquirePumpLock(1, maintenance)).isFalse();

        locks.releasePumpLock(1, cocktailFactory);
        assertThat(locks.isPumpLocked(1)).isFalse();
        assertThat(locks.canAcquirePumpLock(1, maintenance)).isTrue();
    }

    @Test
    void globalLockBlocksAllPumpsForOtherOwners() {
        locks.acquireGlobal(maintenance);

        assertThat(locks.isPumpLocked(42)).isTrue();
        assertThat(locks.testAndAcquirePumpLock(42, cocktailFactory)).isFalse();
        assertThat(locks.testAndAcquirePumpLock(42, maintenance)).isTrue();
        assertThat(locks.testAndAcquireGlobal(cocktailFactory)).isFalse();
    }

    @Test
    void globalLockCanOnlyBeAcquiredIfNoOtherOwnerHoldsAPump() {
        locks.acquirePumpLock(1, cocktailFactory);

        assertThat(locks.testAndAcquireGlobal(maintenance)).isFalse();
        assertThat(locks.testAndAcquireGlobal(cocktailFactory)).isTrue();
    }

    @Test
    void globalLockIsReentrant() {
        locks.acquireGlobal(maintenance);
        locks.acquireGlobal(maintenance);

        locks.releaseGlobal(maintenance);
        assertThat(locks.canAcquireGlobal(cocktailFactory)).isFalse();

        locks.releaseGlobal(maintenance);
        assertThat(locks.canAcquireGlobal(cocktailFactory)).isTrue();
        assertThat(locks.isPumpLocked(1)).isFalse();
    }
}
