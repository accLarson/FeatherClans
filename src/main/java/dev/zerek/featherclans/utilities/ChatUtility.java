package dev.zerek.featherclans.utilities;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

public class ChatUtility {

    public int getWidth(Component component) {
        String text = PlainTextComponentSerializer.plainText().serialize(component);
        return getWidth(text) + boldChars(component, false);
    }

    // bold is 1px wider per char
    private int boldChars(Component component, boolean parentBold) {
        TextDecoration.State state = component.decoration(TextDecoration.BOLD);
        boolean bold = parentBold;
        if (state != TextDecoration.State.NOT_SET) bold = state == TextDecoration.State.TRUE;
        int count = 0;
        if (bold && component instanceof TextComponent text) count = text.content().length();
        for (Component child : component.children()) count += boldChars(child, bold);
        return count;
    }

    public int getWidth(String string) {
        int stringWidth = 0;
        for (char c : string.toCharArray()) stringWidth += CharacterWidths.get(c);
        return stringWidth;
    }

    public String fit(String text, int pixels) {
        if (getWidth(text) <= pixels) return text;
        int end = text.length();
        while (end > 0 && getWidth(text.substring(0, end).stripTrailing() + "..") > pixels) end--;
        return text.substring(0, end).stripTrailing() + "..";
    }

    public Component addSpacing(Component component, int pixels) {
        return this.addSpacing(component, pixels, false);
    }

    public Component addSpacing(Component component, int pixels, boolean isRightAligned) {
        int difference = Math.max(0, pixels - getWidth(component));
        // 4px spaces for the bulk, then 0 to 3 bold zero-width characters at 1px each for the rest
        Component plainSpaces = Component.text(" ".repeat(difference / 4));
        Component pixelPad = Component.text("\u200c".repeat(difference % 4)).decorate(TextDecoration.BOLD);
        Component spaces = Component.textOfChildren(plainSpaces, pixelPad);

        if (isRightAligned) return Component.text("").append(spaces).append(component);
        else return Component.text("").append(component).append(spaces);
    }
}
