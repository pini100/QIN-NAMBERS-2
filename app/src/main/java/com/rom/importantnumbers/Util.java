package com.rom.importantnumbers;

import android.view.KeyEvent;

final class Util {

    /** Keeps phone numbers (digits, *, -) in the right order inside Hebrew (RTL) text. */
    static String ltr(String s) {
        return "\u202A" + s + "\u202C";
    }

    /** "1. name" for the first nine rows, matching the 1-9 shortcut keys. */
    static String numbered(int index, String text) {
        return index < 9 ? (index + 1) + ". " + text : text;
    }

    /** KEYCODE_1..KEYCODE_9 -> 0..8, anything else -> -1. */
    static int digitIndex(int keyCode) {
        if (keyCode >= KeyEvent.KEYCODE_1 && keyCode <= KeyEvent.KEYCODE_9) {
            return keyCode - KeyEvent.KEYCODE_1;
        }
        return -1;
    }

    private Util() {}
}
