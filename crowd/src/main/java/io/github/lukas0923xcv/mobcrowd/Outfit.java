package io.github.lukas0923xcv.mobcrowd;

/** The equipment of a mob or an armor stand, but not that of a player, which looks into the inventory. */
public interface Outfit {
    /** Whether nothing in it makes the wearer harder to see, like a mob head does. False if that isn't sure. */
    boolean mobcrowd$isPlain();
}
