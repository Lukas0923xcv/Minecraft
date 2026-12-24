package io.github.lukas0923xcv.mobcrowd;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Async's threads only work while mobs tick. This lends them out for other work of the server thread that touches one
 * entity at a time. The server thread helps and waits until all of it is done.
 */
public final class Spread {
    /** Small enough that a thread that finishes early finds something left to do. */
    private static final int BATCH = 64;
    private static final MethodHandle FOR_EACH_PARALLEL = find();
    private static final MethodHandle TRACKER_OF = findTracker();

    /** {@code -Dmobcrowd.spread=false} leaves this work on the server thread. */
    public static final boolean ACTIVE = FOR_EACH_PARALLEL != null && TRACKER_OF != null && MobCrowd.ENABLED
        && !"false".equals(System.getProperty("mobcrowd.spread"));

    private Spread() {}

    private static MethodHandle find() {
        if (!FabricLoader.getInstance().isModLoaded("async")) {
            return null;
        }
        try {
            return MethodHandles.lookup().findStatic(Class.forName("com.axalotl.async.common.ParallelProcessor"),
                "forEachParallel", MethodType.methodType(void.class, List.class, Consumer.class));
        } catch (ReflectiveOperationException e) {
            MobCrowd.LOG.warn("Async has no forEachParallel any more, so tracking stays on the server thread", e);
            return null;
        }
    }

    /** A mixin accessor can't read this one, because the type of the field is private to ChunkMap. */
    private static MethodHandle findTracker() {
        if (!FabricLoader.getInstance().isModLoaded("vmp")) {
            return null;
        }
        try {
            Class<?> staged = Class.forName("com.ishland.vmp.common.playerwatching.NearbyEntityTracking$StagedTracker");
            Method tracker = staged.getDeclaredMethod("tracker");
            tracker.setAccessible(true);
            return MethodHandles.lookup().unreflect(tracker).asType(MethodType.methodType(Tracked.class, Object.class));
        } catch (ReflectiveOperationException e) {
            MobCrowd.LOG.warn("VMP tracks entities in another way now, so that stays on the server thread", e);
            return null;
        }
    }

    /** The tracker in an entry of VMP's list of young entities. */
    public static Tracked trackerOf(Object staged) {
        try {
            return (Tracked) TRACKER_OF.invokeExact(staged);
        } catch (RuntimeException | Error e) {
            throw e;
        } catch (Throwable e) {
            throw new IllegalStateException(e);
        }
    }

    /** Server thread only. Async logs what an action throws and carries on with the next batch. */
    public static <T> void forEach(List<T> items, Consumer<? super T> action) {
        if (!ACTIVE || items.size() <= BATCH) {
            items.forEach(action);
            return;
        }
        List<List<T>> batches = new ArrayList<>(items.size() / BATCH + 1);
        for (int from = 0; from < items.size(); from += BATCH) {
            batches.add(items.subList(from, Math.min(from + BATCH, items.size())));
        }
        Consumer<List<T>> run = batch -> batch.forEach(action);
        try {
            FOR_EACH_PARALLEL.invokeExact((List) batches, (Consumer) run);
        } catch (RuntimeException | Error e) {
            throw e;
        } catch (Throwable e) {
            throw new IllegalStateException(e);
        }
    }
}
