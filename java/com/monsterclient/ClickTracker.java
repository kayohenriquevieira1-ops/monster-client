package com.monsterclient;

import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Conta cliques por segundo (esquerdo e direito). */
public class ClickTracker {

    private static final int SIZE = 64;
    private static final long[] LEFT = new long[SIZE];
    private static final long[] RIGHT = new long[SIZE];
    private static int leftIdx;
    private static int rightIdx;

    @SubscribeEvent
    public void onMouse(MouseEvent event) {
        if (!event.buttonstate) return;
        long now = System.currentTimeMillis();
        if (event.button == 0) {
            LEFT[leftIdx++ % SIZE] = now;
        } else if (event.button == 1) {
            RIGHT[rightIdx++ % SIZE] = now;
        }
    }

    public static int leftCps() { return count(LEFT); }

    public static int rightCps() { return count(RIGHT); }

    private static int count(long[] arr) {
        long limit = System.currentTimeMillis() - 1000L;
        int c = 0;
        for (long t : arr) {
            if (t > limit) c++;
        }
        return c;
    }
}
