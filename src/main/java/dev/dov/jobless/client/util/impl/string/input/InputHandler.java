package dev.dov.jobless.client.util.impl.string.input;

import dev.dov.jobless.client.util.Globals;
import dev.dov.jobless.client.util.impl.useful.Pair;
import lombok.Getter;
import org.lwjgl.glfw.GLFW;

public class InputHandler implements Globals {

    @Getter
    private int cursor;
    private final Pair<Integer,Integer> selected = new Pair<>(0,0);
    private final StringBuilder sb = new StringBuilder();
    private final boolean symbols;

    public InputHandler(boolean symbols) {
        this.symbols = symbols;
    }

    public void update(int key, int modifiers) {
        boolean isShortcutKey = (modifiers & GLFW.GLFW_MOD_CONTROL) != 0
                || (modifiers & GLFW.GLFW_MOD_SUPER) != 0;
        boolean isShift = (modifiers & GLFW.GLFW_MOD_SHIFT) != 0;
        int originalLength = sb.length();

        if (isShortcutKey) {
            switch (key) {
                case GLFW.GLFW_KEY_BACKSPACE -> {
                    if (cursor > 0) {
                        int i = cursor - 1;
                        while (i >= 0 && sb.charAt(i) == ' ') i--;
                        while (i >= 0 && sb.charAt(i) != ' ') i--;
                        sb.delete(i + 1, cursor);
                    }
                }
                case GLFW.GLFW_KEY_V -> {
                    String cb = mc.keyboard.getClipboard();
                    if (cb != null) sb.insert(cursor, cb);
                }
                case GLFW.GLFW_KEY_C -> {
                    if (!selected.getFirst().equals(selected.getSecond())) {
                        mc.keyboard.setClipboard(sb.substring(selected.getFirst(), selected.getSecond()));
                    }
                }
                case GLFW.GLFW_KEY_A -> {
                    selected.setFirst(0);
                    selected.setSecond(sb.length());
                    cursor = sb.length();
                }
            }
        } else {
            switch (key) {
                case GLFW.GLFW_KEY_BACKSPACE -> { if (cursor > 0) sb.delete(cursor - 1, cursor); }
                case GLFW.GLFW_KEY_LEFT -> moveCursor(-1, isShift);
                case GLFW.GLFW_KEY_RIGHT -> moveCursor(1, isShift);
                default -> {
                    char c = getCharFromKey(key, modifiers);
                    if (c != 0) insertChar(c);
                }
            }
        }

        int finalLength = sb.length();
        cursor += finalLength - originalLength;
        if (cursor < 0) cursor = 0;
        if (cursor > sb.length()) cursor = sb.length();
    }

    private void insertChar(char c) {
        sb.insert(cursor, c);
        clearSelection();
    }

    private void moveCursor(int offset, boolean shift) {
        if (shift) {
            int oldCursor = cursor;
            cursor += offset;
            if (cursor < 0) cursor = 0;
            if (cursor > sb.length()) cursor = sb.length();

            if (selected.getFirst().equals(selected.getSecond())) {
                selected.setFirst(oldCursor);
                selected.setSecond(cursor);
            } else {
                selected.setSecond(cursor);
            }
        } else {
            cursor += offset;
            if (cursor < 0) cursor = 0;
            if (cursor > sb.length()) cursor = sb.length();
            clearSelection();
        }
    }

    private void clearSelection() {
        selected.setFirst(cursor);
        selected.setSecond(cursor);
    }

    private char getCharFromKey(int key, int modifiers) {
        boolean shift = (modifiers & GLFW.GLFW_MOD_SHIFT) != 0;
        if (key >= GLFW.GLFW_KEY_A && key <= GLFW.GLFW_KEY_Z) {
            char c = (char) ('a' + (key - GLFW.GLFW_KEY_A));
            return shift ? Character.toUpperCase(c) : c;
        }
        if (key >= GLFW.GLFW_KEY_0 && key <= GLFW.GLFW_KEY_9) {
            if (!symbols) return (char) ('0' + (key - GLFW.GLFW_KEY_0));
            switch (key) {
                case GLFW.GLFW_KEY_0 -> { return shift ? ')' : '0'; }
                case GLFW.GLFW_KEY_1 -> { return shift ? '!' : '1'; }
                case GLFW.GLFW_KEY_2 -> { return shift ? '@' : '2'; }
                case GLFW.GLFW_KEY_3 -> { return shift ? '#' : '3'; }
                case GLFW.GLFW_KEY_4 -> { return shift ? '$' : '4'; }
                case GLFW.GLFW_KEY_5 -> { return shift ? '%' : '5'; }
                case GLFW.GLFW_KEY_6 -> { return shift ? '^' : '6'; }
                case GLFW.GLFW_KEY_7 -> { return shift ? '&' : '7'; }
                case GLFW.GLFW_KEY_8 -> { return shift ? '*' : '8'; }
                case GLFW.GLFW_KEY_9 -> { return shift ? '(' : '9'; }
            }
        }
        if (key == GLFW.GLFW_KEY_SPACE) return ' ';
        if (!symbols) return 0;
        return switch (key) {
            case GLFW.GLFW_KEY_COMMA -> shift ? '<' : ',';
            case GLFW.GLFW_KEY_PERIOD -> shift ? '>' : '.';
            case GLFW.GLFW_KEY_MINUS -> shift ? '_' : '-';
            case GLFW.GLFW_KEY_EQUAL -> shift ? '+' : '=';
            case GLFW.GLFW_KEY_SEMICOLON -> shift ? ':' : ';';
            case GLFW.GLFW_KEY_APOSTROPHE -> shift ? '"' : '\'';
            case GLFW.GLFW_KEY_SLASH -> shift ? '?' : '/';
            case GLFW.GLFW_KEY_BACKSLASH -> shift ? '|' : '\\';
            case GLFW.GLFW_KEY_GRAVE_ACCENT -> shift ? '~' : '`';
            case GLFW.GLFW_KEY_LEFT_BRACKET -> shift ? '{' : '[';
            case GLFW.GLFW_KEY_RIGHT_BRACKET -> shift ? '}' : ']';
            default -> 0;
        };
    }

    public String getText() { return sb.toString(); }
}
