package ru.berdinskiybear.armorhud;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Same options and defaults as the Fabric version 1.2.5. */
public final class Config {
    public enum Anchor { Hotbar, Bottom, Top, Top_Center }
    public enum Side { Left, Right }
    public enum Orientation { Horizontal, Vertical }
    public enum OffhandSlot { Leave_Space, Adhere, Ignore }
    public enum Style { Squared, Rounded }
    public enum SlotsShown { Show_Equipped, Show_All, Always_Show }

    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();

    static final ModConfigSpec.BooleanValue ENABLED = bool("enable", true);
    static final ModConfigSpec.EnumValue<Anchor> ANCHOR = choice("anchor", Anchor.Bottom);
    static final ModConfigSpec.EnumValue<Side> SIDE = choice("side", Side.Left);
    static final ModConfigSpec.EnumValue<Orientation> ORIENTATION = choice("orientation", Orientation.Horizontal);
    static final ModConfigSpec.EnumValue<OffhandSlot> OFFHAND = choice("offhandSlot", OffhandSlot.Leave_Space);
    static final ModConfigSpec.IntValue OFFSET_X = number("offsetX", 0, -4096, 4096);
    static final ModConfigSpec.IntValue OFFSET_Y = number("offsetY", 0, -4096, 4096);
    static final ModConfigSpec.EnumValue<Style> STYLE = choice("style", Style.Squared);
    static final ModConfigSpec.EnumValue<SlotsShown> SLOTS_SHOWN = choice("slotsShown", SlotsShown.Show_Equipped);
    static final ModConfigSpec.BooleanValue EMPTY_ICONS = bool("emptyIconsShown", true);
    static final ModConfigSpec.BooleanValue REVERSED = bool("reversed", false);
    static final ModConfigSpec.BooleanValue PUSH_BOSSBARS = bool("pushBossbars", true);
    static final ModConfigSpec.BooleanValue PUSH_CHAT = bool("pushChatBox", true);
    static final ModConfigSpec.BooleanValue PUSH_EFFECTS = bool("pushStatusEffectIcons", true);
    static final ModConfigSpec.BooleanValue PUSH_SUBTITLES = bool("pushSubtitles", true);
    static final ModConfigSpec.IntValue[] SLOT_TEXTURES = {
            number("slotTexture1", 1, 1, 9), number("slotTexture2", 2, 1, 9),
            number("slotTexture3", 3, 1, 9), number("slotTexture4", 4, 1, 9)};
    static final ModConfigSpec.IntValue BORDER = number("borderLength", 3, 0, 10);
    static final ModConfigSpec.BooleanValue MATCH_BORDER = bool("matchBorderAndSlotTextures", true);
    static final ModConfigSpec.IntValue BOSSBAR_SPACING = number("bossbarSpacing", 0, -4096, 4096);
    static final ModConfigSpec.IntValue EFFECT_SPACING = number("statusEffectIconSpacing", 0, -4096, 4096);
    static final ModConfigSpec.IntValue MIN_CHAT = number("minOffsetBeforePushingChatBox", 0, -4096, 4096);
    static final ModConfigSpec.IntValue MIN_SUBTITLES = number("minOffsetBeforePushingSubtitles", 0, -4096, 4096);

    static final ModConfigSpec SPEC = B.build();

    private static ModConfigSpec.Builder entry(String name) {
        return B.translation("armorHud.configScreen.setting." + name + ".name");
    }
    private static ModConfigSpec.BooleanValue bool(String name, boolean def) {
        return entry(name).define(name, def);
    }
    private static <E extends Enum<E>> ModConfigSpec.EnumValue<E> choice(String name, E def) {
        return entry(name).defineEnum(name, def);
    }
    private static ModConfigSpec.IntValue number(String name, int def, int min, int max) {
        return entry(name).defineInRange(name, def, min, max);
    }
}
