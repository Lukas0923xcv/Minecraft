package io.github.lukas0923xcv.dropindex;

/**
 * A mob either drops what it has because it dies, or takes it along because it turns into another mob or goes to
 * another dimension. With Async both can happen at once. Implemented by every mob, guarded by the monitor of the mob.
 */
public interface Fated {
    /** The mob is about to drop its loot. False if it has already gone with everything it had. */
    boolean dropindex$dies();

    /** The mob is about to go. False if it has dropped its loot, or if another thread is already moving it. */
    boolean dropindex$leaves();

    /** Nothing came of it. */
    void dropindex$stays();

    /** Whatever the mob gets from now on is lost. */
    boolean dropindex$hasDropped();
}
