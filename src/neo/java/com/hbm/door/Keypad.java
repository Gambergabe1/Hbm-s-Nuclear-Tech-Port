package com.hbm.door;

import net.minecraft.nbt.CompoundTag;

import java.util.Arrays;

/** Twelve buttons and a code of up to six digits. The first code that is entered becomes the one that opens. */
public final class Keypad {
    public static final int BUTTONS = 12;
    public static final int COLUMNS = 3;
    private static final int ROWS = 4;
    public static final int RESET = 9;
    private static final int ZERO = 10;
    public static final int ENTER = 11;

    private static final int LENGTH = 6;
    private static final int PRESS_TIME = 20;
    private static final int ANSWER_TIME = 20;

    /** Left edge of the first column as its viewer sees it, and the distance to the next one, in pad units. */
    private static final double COLUMN_START = 0.3125D;
    private static final double COLUMN_STEP = 0.234375D;
    private static final double ROW_START = 0.042969D;
    private static final double ROW_STEP = 0.175781D;
    private static final double BUTTON_WIDTH = 0.15625D;
    private static final double BUTTON_HEIGHT = 0.117187D;

    private final int[] pressed = new int[BUTTONS];
    private String code = "";
    private String entry = "";
    private boolean setting = true;
    private boolean locks;
    private int answerTicks;
    private boolean granted;

    /** What pressing a button led to. */
    public enum Result {
        /** The button was still down. */
        NOTHING,
        PRESSED,
        OPENS
    }

    public void tick() {
        for (int i = 0; i < BUTTONS; i++) {
            pressed[i] = Math.max(pressed[i] - 1, 0);
        }
        answerTicks = Math.max(answerTicks - 1, 0);
    }

    /** @return the button at the given place, or -1; x goes to the left of the viewer and is 0 in the middle */
    public static int buttonAt(double x, double y) {
        for (int i = 0; i < BUTTONS; i++) {
            double right = COLUMN_START - COLUMN_STEP * (i % COLUMNS);
            double bottom = ROW_START + ROW_STEP * (ROWS - 1 - i / COLUMNS);
            if (x <= right && x >= right - BUTTON_WIDTH && y >= bottom && y <= bottom + BUTTON_HEIGHT) {
                return i;
            }
        }
        return -1;
    }

    public Result press(int button) {
        if (pressed[button] > 0) {
            return Result.NOTHING;
        }
        pressed[button] = PRESS_TIME;
        Result result = Result.PRESSED;
        if (button == RESET) {
            setting |= locks && entry.equals(code);
            entry = "";
        } else if (button == ENTER) {
            granted = setting || entry.equals(code);
            answerTicks = ANSWER_TIME;
            if (setting) {
                code = entry;
                setting = false;
                locks = true;
            } else if (granted) {
                result = Result.OPENS;
            }
            entry = "";
        } else if (entry.length() < LENGTH) {
            answerTicks = 0;
            entry += button == ZERO ? 0 : button + 1;
        }
        return result;
    }

    /** Whether there is a code, without which the door does not move. */
    public boolean locks() {
        return locks;
    }

    public boolean isSetting() {
        return setting;
    }

    public boolean isPressed(int button) {
        return pressed[button] > 0;
    }

    public String entry() {
        return entry;
    }

    public boolean isAnswering() {
        return answerTicks > 0;
    }

    public boolean isGranted() {
        return granted;
    }

    /** What players may see, which is not the code. */
    public CompoundTag saveVisible() {
        CompoundTag tag = new CompoundTag();
        tag.putIntArray("pressed", pressed);
        tag.putString("entry", entry);
        tag.putBoolean("setting", setting);
        tag.putBoolean("locks", locks);
        tag.putInt("answer", answerTicks);
        tag.putBoolean("granted", granted);
        return tag;
    }

    public CompoundTag save() {
        CompoundTag tag = saveVisible();
        tag.putString("code", code);
        return tag;
    }

    public void load(CompoundTag tag) {
        int[] saved = tag.getIntArray("pressed");
        System.arraycopy(Arrays.copyOf(saved, BUTTONS), 0, pressed, 0, BUTTONS);
        entry = tag.getString("entry");
        code = tag.getString("code");
        setting = tag.getBoolean("setting");
        locks = tag.getBoolean("locks");
        answerTicks = tag.getInt("answer");
        granted = tag.getBoolean("granted");
    }
}
