package com.mahghuuuls.jassintegrations.integration.wings;

/**
 * What the server remembers about one player's Wings flight: whether the running flight was already
 * allowed for at least one tick, and whether the player is in a safe fall. Nothing here is saved.
 */
final class FlightState {

    enum Outcome {
        /** The flight goes on. */
        FLYING,
        /** Stamina ended a flight that was under way. */
        STOPPED,
        /** The flight never got an allowed tick: a start without stamina. */
        REFUSED
    }

    /**
     * A flight this short does not end a safe fall. A client that knew of no stamina yet takes its start
     * back a few ticks later ({@code WingsStartGuard}), and such a player never flew.
     */
    static final int TAKEN_BACK_WITHIN_TICKS = 20;

    /** Allowed ticks of the running flight; 0 when there is none. */
    private int allowedTicks;
    private boolean safeFall;

    /**
     * One server tick with Wings' flying flag on.
     *
     * @param allowed whether JASS let the flight go on for this tick (paid or free)
     * @param inAir   whether the player is off the ground
     */
    Outcome flyingTick(boolean allowed, boolean inAir) {
        if (allowed) {
            if (++allowedTicks > TAKEN_BACK_WITHIN_TICKS) {
                safeFall = false;
            }
            return Outcome.FLYING;
        }
        if (allowedTicks == 0) {
            // A refused start gives no safe fall and takes none away.
            return Outcome.REFUSED;
        }
        allowedTicks = 0;
        safeFall = inAir;
        return Outcome.STOPPED;
    }

    /** One server tick with Wings' flying flag off. */
    void notFlyingTick() {
        allowedTicks = 0;
    }

    boolean isSafeFall() {
        return safeFall;
    }

    void endSafeFall() {
        safeFall = false;
    }

    /** Nothing left to remember. */
    boolean isIdle() {
        return allowedTicks == 0 && !safeFall;
    }
}
