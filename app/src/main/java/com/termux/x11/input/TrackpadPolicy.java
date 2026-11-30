package com.termux.x11.input;

import java.util.Objects;
import java.util.TreeSet;

/**
 * Pure policy for touchscreen trackpad mode: mode normalisation, live toggle,
 * cursor-wake gating, speed clamping, relative delta scaling, and floating
 * toggle button state. Zero Android dependencies so JVM tests can exercise it
 * directly.
 */
public final class TrackpadPolicy {
    public static final int MODE_TRACKPAD = 1;
    public static final int MODE_SIMULATED_TOUCH = 2;
    public static final int MODE_TOUCH = 3;

    public static final int MIN_SPEED_PERCENT = 25;
    public static final int MAX_SPEED_PERCENT = 300;
    public static final int DEFAULT_SPEED_PERCENT = 100;

    private TrackpadPolicy() {}

    public static int normaliseMode(String raw) {
        if (raw == null)
            return MODE_TOUCH;
        String trimmed = raw.trim();
        if ("1".equals(trimmed) || "trackpad".equalsIgnoreCase(trimmed))
            return MODE_TRACKPAD;
        if ("2".equals(trimmed))
            return MODE_SIMULATED_TOUCH;
        if ("3".equals(trimmed))
            return MODE_TOUCH;
        return MODE_TOUCH;
    }

    public static int toggleTrackpad(int currentMode) {
        return currentMode == MODE_TRACKPAD ? MODE_TOUCH : MODE_TRACKPAD;
    }

    public static boolean isTrackpad(int mode) {
        return mode == MODE_TRACKPAD;
    }

    public static boolean shouldWakeCursor(int previousMode, int nextMode, boolean connected) {
        return connected && previousMode != MODE_TRACKPAD && nextMode == MODE_TRACKPAD;
    }

    public static int clampSpeedPercent(int speedPercent) {
        if (speedPercent < MIN_SPEED_PERCENT)
            return MIN_SPEED_PERCENT;
        if (speedPercent > MAX_SPEED_PERCENT)
            return MAX_SPEED_PERCENT;
        return speedPercent;
    }

    public static float clampSpeedFactor(int speedPercent) {
        return clampSpeedPercent(speedPercent) / 100.0f;
    }

    public static float scaleDelta(float delta, boolean scaleTouchpad, float renderScale, float speedFactor) {
        return delta * (scaleTouchpad ? renderScale : 1.0f) * speedFactor;
    }

    public static boolean allowSurfaceClicks(boolean tapToClickEnabled, boolean hardwareTouchpad) {
        return hardwareTouchpad || tapToClickEnabled;
    }

    public static boolean allowSurfaceDoubleTapDrag(
            boolean tapToClickEnabled, boolean tapToMoveEnabled, boolean hardwareTouchpad) {
        return allowSurfaceClicks(tapToClickEnabled, hardwareTouchpad) && tapToMoveEnabled;
    }

    public static final class ButtonState {
        public final boolean visible;
        public final boolean active;
        public final int translationY;

        public ButtonState(boolean visible, boolean active, int translationY) {
            this.visible = visible;
            this.active = active;
            this.translationY = translationY;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof ButtonState))
                return false;
            ButtonState that = (ButtonState) o;
            return visible == that.visible
                    && active == that.active
                    && translationY == that.translationY;
        }

        @Override
        public int hashCode() {
            return Objects.hash(visible, active, translationY);
        }

        @Override
        public String toString() {
            return "ButtonState{visible=" + visible
                    + ", active=" + active
                    + ", translationY=" + translationY + '}';
        }
    }

    public static ButtonState buttonState(boolean connected, boolean inPip, int mode, int toolbarHeightPx) {
        boolean visible = connected && !inPip;
        boolean active = isTrackpad(mode);
        int translationY = toolbarHeightPx > 0 ? -toolbarHeightPx : 0;
        return new ButtonState(visible, active, translationY);
    }

    public static final class ClickBarState {
        public final boolean visible;
        public final int translationY;

        public ClickBarState(boolean visible, int translationY) {
            this.visible = visible;
            this.translationY = translationY;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof ClickBarState))
                return false;
            ClickBarState that = (ClickBarState) o;
            return visible == that.visible && translationY == that.translationY;
        }

        @Override
        public int hashCode() {
            return Objects.hash(visible, translationY);
        }

        @Override
        public String toString() {
            return "ClickBarState{visible=" + visible
                    + ", translationY=" + translationY + '}';
        }
    }

    public static ClickBarState clickBarState(boolean connected, boolean inPip, int mode, int toolbarHeightPx) {
        boolean visible = connected && !inPip && isTrackpad(mode);
        int translationY = toolbarHeightPx > 0 ? -toolbarHeightPx : 0;
        return new ClickBarState(visible, translationY);
    }

    public static final class HeldButtonTracker {
        private final TreeSet<Integer> held = new TreeSet<>();

        public synchronized boolean onDown(int button) {
            return held.add(button);
        }

        public synchronized boolean onUpOrCancel(int button) {
            return held.remove(button);
        }

        public synchronized int[] releaseAll() {
            if (held.isEmpty())
                return new int[0];
            int[] released = new int[held.size()];
            int idx = 0;
            for (Integer button : held) {
                released[idx++] = button;
            }
            held.clear();
            return released;
        }

        public synchronized boolean isHeld(int button) {
            return held.contains(button);
        }

        public synchronized boolean hasHeldButtons() {
            return !held.isEmpty();
        }
    }
}
