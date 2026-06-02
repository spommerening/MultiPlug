package de.wumato.multiplug.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

public final class MessageUtil {

    private static final LegacyComponentSerializer AMPERSAND = LegacyComponentSerializer.legacyAmpersand();

    private MessageUtil() {}

    public static Component colorComponent(String message) {
        return AMPERSAND.deserialize(message);
    }
}
