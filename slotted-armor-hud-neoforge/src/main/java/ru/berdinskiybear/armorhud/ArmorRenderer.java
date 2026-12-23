package ru.berdinskiybear.armorhud;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

final class ArmorRenderer {
    private static final EquipmentSlot[] ARMOR = {
            EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};
    private static final String[] EMPTY = {"boots", "leggings", "chestplate", "helmet"};
    private static final Identifier HOTBAR = Identifier.withDefaultNamespace("hud/hotbar");
    private static final Identifier OFFHAND = Identifier.withDefaultNamespace("hud/hotbar_offhand_left");

    /** Slots to display, boots first. Empty list means draw nothing. */
    private static List<Integer> shownSlots(Player player) {
        Config.SlotsShown mode = Config.SLOTS_SHOWN.get();
        List<Integer> all = List.of(0, 1, 2, 3);
        if (mode == Config.SlotsShown.Always_Show) return all;
        List<Integer> equipped = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            if (!player.getItemBySlot(ARMOR[i]).isEmpty()) equipped.add(i);
        }
        if (mode == Config.SlotsShown.Show_All && !equipped.isEmpty()) return all;
        return equipped;
    }

    static void render(GuiGraphicsExtractor g) {
        Minecraft mc = Minecraft.getInstance();
        if (!Config.ENABLED.get() || !(mc.getCameraEntity() instanceof Player player)) return;
        if (mc.gameMode == null || mc.gameMode.getPlayerMode() == GameType.SPECTATOR) return;
        List<Integer> slots = shownSlots(player);
        int n = slots.size();
        if (n == 0) return;

        Config.Anchor anchor = Config.ANCHOR.get();
        Config.Side side = Config.SIDE.get();
        boolean vertical = Config.ORIENTATION.get() == Config.Orientation.Vertical;
        boolean hotbar = anchor == Config.Anchor.Hotbar;
        boolean bottom = hotbar || anchor == Config.Anchor.Bottom;
        boolean mirrored = hotbar ? side == Config.Side.Left : side == Config.Side.Right;
        int xSign = mirrored ? -1 : 1;
        int sideMult = mirrored ? -1 : 0;

        int length = 22 + (n - 1) * 20;
        int w = vertical ? 22 : length;
        int h = vertical ? length : 22;
        int gap = 98 + offhandSpace(mc, player, side);
        int x = switch (anchor) {
            case Top_Center -> g.guiWidth() / 2 - w / 2;
            case Top, Bottom -> (w - g.guiWidth()) * sideMult;
            case Hotbar -> g.guiWidth() / 2 + gap * xSign + w * sideMult;
        };
        int y = bottom ? g.guiHeight() - h : 0;
        if (anchor != Config.Anchor.Top_Center) x += Config.OFFSET_X.get() * xSign;
        y += Config.OFFSET_Y.get() * (bottom ? -1 : 1);

        drawFrame(g, x, y, n, vertical);

        boolean icons = Config.EMPTY_ICONS.get() && Config.SLOTS_SHOWN.get() != Config.SlotsShown.Show_Equipped;
        for (int i = 0; i < n; i++) {
            int slot = slots.get(i);
            int step = 20 * (Config.REVERSED.get() ? i : n - i - 1);
            int ix = x + 3 + (vertical ? 0 : step);
            int iy = y + 3 + (vertical ? step : 0);
            ItemStack stack = player.getItemBySlot(ARMOR[slot]);
            if (!stack.isEmpty()) {
                g.item(player, stack, ix, iy, slot + 1);
                g.itemDecorations(mc.font, stack, ix, iy);
            } else if (icons) {
                g.blitSprite(RenderPipelines.GUI_TEXTURED,
                        Identifier.withDefaultNamespace("container/slot/" + EMPTY[slot]), ix, iy, 16, 16);
            }
        }
    }

    private static int offhandSpace(Minecraft mc, Player player, Config.Side side) {
        return switch (Config.OFFHAND.get()) {
            case Leave_Space -> 29;
            case Ignore -> 0;
            case Adhere -> {
                // True when the armor HUD is on the same side as the off-hand slot.
                boolean offhandSide = (player.getMainArm() == HumanoidArm.RIGHT) == (side == Config.Side.Left);
                if (offhandSide) yield player.getOffhandItem().isEmpty() ? 0 : 29;
                yield mc.options.attackIndicator().get() == AttackIndicatorStatus.HOTBAR ? 23 : 0;
            }
        };
    }

    /** Region (u, v, w, h) of the 182x22 hotbar sprite, drawn at (x, y). */
    private static void bar(GuiGraphicsExtractor g, int x, int y, int u, int v, int w, int h) {
        g.blitSprite(RenderPipelines.GUI_TEXTURED, HOTBAR, 182, 22, u, v, x, y, w, h);
    }

    /** Region of the 29x24 off-hand sprite, used for rounded end caps. */
    private static void cap(GuiGraphicsExtractor g, int x, int y, int u, int v, int w, int h) {
        g.blitSprite(RenderPipelines.GUI_TEXTURED, OFFHAND, 29, 24, u, v, x, y, w, h);
    }

    /** U coordinate of the hotbar slot chosen for position i. */
    private static int slotU(int i) {
        return 1 + 20 * (Config.SLOT_TEXTURES[i].get() - 1);
    }

    private static void drawFrame(GuiGraphicsExtractor g, int x, int y, int n, boolean vertical) {
        int b = Config.BORDER.get();
        boolean match = Config.MATCH_BORDER.get();
        int trim = b > 0 ? b - 1 : 0;
        int inner = 20 - 2 * trim;
        int end = 20 - trim;

        // Slot backgrounds
        if (n == 1) {
            bar(g, x + 1 + trim, y + 1 + trim, slotU(0) + trim, 1 + trim, inner, inner);
        } else {
            for (int i = 0; i < n; i++) {
                boolean first = i == 0, last = i == n - 1;
                int along = first ? 1 + trim : 1 + 20 * i;
                int len = first || last ? end : 20;
                int u = slotU(i), v = first ? 1 + trim : 1;
                if (vertical) bar(g, x + 1 + trim, y + along, u + trim, v, inner, len);
                else bar(g, x + along, y + 1 + trim, first ? u + trim : u, 1 + trim, len, inner);
            }
        }
        if (b <= 0) return;

        // Border
        int uMid = b;
        int uRight = 161 + inner + b - 1;
        int far = 22 - b;
        int endLen = 21 - b;
        int total = 2 + 20 * n - b;
        boolean rounded = Config.STYLE.get() == Config.Style.Rounded;

        if (vertical) {
            if (match) uMid = slotU(0) + b - 1;
            if (n == 1) {
                bar(g, x, y + b, 0, b, b, inner);
                bar(g, x + far, y + b, uRight, b, b, inner);
            } else {
                for (int i = 0; i < n; i++) {
                    int along = i == 0 ? b : 1 + 20 * i;
                    int v = i == 0 ? b : 1;
                    int len = i == 0 || i == n - 1 ? endLen : 20;
                    bar(g, x, y + along, 0, v, b, len);
                    bar(g, x + far, y + along, uRight, v, b, len);
                }
            }
            if (rounded) {
                cap(g, x, y, 0, 1, 22, b);
                cap(g, x, y + total, 0, 23 - b, 22, b);
            } else {
                bar(g, x, y, 0, 0, b, b);
                bar(g, x + b, y, uMid, 0, inner, b);
                bar(g, x + far, y, uRight, 0, b, b);
                bar(g, x, y + total, 0, far, b, b);
                bar(g, x + b, y + total, uMid, far, inner, b);
                bar(g, x + far, y + total, uRight, far, b, b);
            }
        } else {
            if (n == 1) {
                bar(g, x + b, y, uMid, 0, inner, b);
                bar(g, x + b, y + far, uMid, far, inner, b);
            } else {
                int matched = 1;
                for (int i = 0; i < n; i++) {
                    if (i > 0 && match) matched = slotU(i);
                    int along = i == 0 ? b : 1 + 20 * i;
                    int u = i == 0 ? uMid : matched;
                    int len = i == 0 || i == n - 1 ? endLen : 20;
                    bar(g, x + along, y, u, 0, len, b);
                    bar(g, x + along, y + far, u, far, len, b);
                }
            }
            if (rounded) {
                cap(g, x, y, 0, 1, b, 22);
                cap(g, x + total, y, 22 - b, 1, b, 22);
            } else {
                bar(g, x, y, 0, 0, b, b);
                bar(g, x, y + b, 0, b, b, inner);
                bar(g, x, y + far, 0, far, b, b);
                bar(g, x + total, y, uRight, 0, b, b);
                bar(g, x + total, y + b, uRight, b, b, inner);
                bar(g, x + total, y + far, uRight, far, b, b);
            }
        }
    }

    /** Vertical shift in pixels for a vanilla HUD layer (negative = up). */
    static int shiftFor(Identifier layer) {
        boolean boss = layer.equals(VanillaGuiLayers.BOSS_OVERLAY);
        boolean chat = layer.equals(VanillaGuiLayers.CHAT);
        boolean effects = layer.equals(VanillaGuiLayers.EFFECTS);
        boolean subtitles = layer.equals(VanillaGuiLayers.SUBTITLE_OVERLAY);
        if (!(boss || chat || effects || subtitles) || !Config.ENABLED.get()) return 0;
        if (!(Minecraft.getInstance().getCameraEntity() instanceof Player player)) return 0;

        int n = shownSlots(player).size();
        if (n == 0) return 0;
        Config.Anchor anchor = Config.ANCHOR.get();
        Config.Side side = Config.SIDE.get();
        boolean vertical = Config.ORIENTATION.get() == Config.Orientation.Vertical;
        int stack = vertical ? 20 * (n - 1) : 0;
        int offsetY = Config.OFFSET_Y.get();

        if (boss && Config.PUSH_BOSSBARS.get() && anchor == Config.Anchor.Top_Center) {
            return Math.max(0, 22 + offsetY + Config.BOSSBAR_SPACING.get() + stack);
        }
        if (effects && Config.PUSH_EFFECTS.get() && anchor == Config.Anchor.Top && side == Config.Side.Right) {
            return Math.max(0, 22 + offsetY + Config.EFFECT_SPACING.get() + stack);
        }
        if (chat && Config.PUSH_CHAT.get() && anchor == Config.Anchor.Bottom
                && side == Config.Side.Left && vertical) {
            return -Math.max(0, Math.max(0, offsetY - Config.MIN_CHAT.get()) + stack);
        }
        if (subtitles && Config.PUSH_SUBTITLES.get() && anchor == Config.Anchor.Bottom && side == Config.Side.Right) {
            return -Math.max(0, Math.max(0, offsetY - Config.MIN_SUBTITLES.get()) + stack);
        }
        return 0;
    }
}
