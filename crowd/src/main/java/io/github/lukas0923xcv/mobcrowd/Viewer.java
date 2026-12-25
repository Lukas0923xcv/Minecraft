package io.github.lukas0923xcv.mobcrowd;

/** Every living entity: it can look at things from a {@link Room}. */
public interface Viewer {
    /** Null at all times except while a sensor looks around, because afterwards the mob or a block may have moved. */
    void mobcrowd$setRoom(Room room);
}
