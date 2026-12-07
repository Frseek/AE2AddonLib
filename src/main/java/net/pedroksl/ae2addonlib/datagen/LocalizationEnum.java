package net.pedroksl.ae2addonlib.datagen;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/**
 * Minimal replacement for GuideME's localization enum interface, which is not available for 1.20.4.
 */
public interface LocalizationEnum {
    /**
     * Gets the translation key.
     * @return The translation key.
     */
    String getTranslationKey();

    /**
     * Gets the English text.
     * @return The English text.
     */
    String getEnglishText();

    /**
     * Builds the translatable text.
     * @return The text component.
     */
    default MutableComponent text() {
        return Component.translatable(getTranslationKey());
    }

    /**
     * Builds the translatable text with arguments.
     * @param args The formatting arguments.
     * @return The text component.
     */
    default MutableComponent text(Object... args) {
        return Component.translatable(getTranslationKey(), args);
    }
}
