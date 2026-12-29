package net.quantumfusion.dashloader.util;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ThreadHelperTest {
    @Test
    void failedTaskIsReportedInsteadOfDropped() {
        RuntimeException failure = new RuntimeException("broken cache");
        CompletableFuture<Object> failed = new CompletableFuture<>();
        failed.completeExceptionally(failure);

        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> ThreadHelper.awaitAll(Arrays.asList(CompletableFuture.completedFuture(null), failed)));
        assertSame(failure, thrown.getCause());
    }
}
