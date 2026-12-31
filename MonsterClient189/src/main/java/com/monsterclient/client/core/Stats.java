package com.monsterclient.client.core;

/** Counters of this game session, shown by the HUD. Nothing here is saved or sent. */
public final class Stats {
    private Stats() {}
    public static final long SESSION_START = System.currentTimeMillis();
    public static int attacks, hits, jumps, bestCombo;
    public static long lastHitTime, hitInterval = -1;
    public static float lastDamage = -1;
    public static long lastDamageTime;
    public static net.minecraft.entity.EntityLivingBase target;
    public static long targetTime;

    private static long stopwatchStart, stopwatchTotal;
    private static boolean stopwatchRunning;

    /** One key: start, then pause, then back to zero. */
    public static void stopwatchKey() {
        if (stopwatchRunning) {
            stopwatchTotal += System.currentTimeMillis() - stopwatchStart;
            stopwatchRunning = false;
        } else if (stopwatchTotal > 0) {
            stopwatchTotal = 0;
        } else {
            stopwatchStart = System.currentTimeMillis();
            stopwatchRunning = true;
        }
    }

    public static long stopwatchMillis() {
        return stopwatchTotal + (stopwatchRunning ? System.currentTimeMillis() - stopwatchStart : 0);
    }

    public static String time(long millis) {
        long s = millis / 1000, h = s / 3600, m = s / 60 % 60;
        s %= 60;
        return (h > 0 ? h + ":" + (m < 10 ? "0" : "") : "") + m + ":" + (s < 10 ? "0" : "") + s;
    }
}
