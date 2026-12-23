package ru.berdinskiybear.armorhud;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;
import net.minecraft.resources.Identifier;

@Mod(value = ArmorHud.ID, dist = Dist.CLIENT)
public final class ArmorHud {
    public static final String ID = "slotted_armor_hud";
    /** HUD layers never nest, so one flag is enough. */
    private boolean pushed;

    public ArmorHud(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, Config.SPEC);
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);

        modBus.addListener((RegisterGuiLayersEvent event) -> event.registerBelow(
                VanillaGuiLayers.HOTBAR,
                Identifier.fromNamespaceAndPath(ID, "armor"),
                (graphics, delta) -> ArmorRenderer.render(graphics)));

        // LOWEST: runs only if no other mod cancelled the layer, so every push gets its Post.
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, (RenderGuiLayerEvent.Pre event) -> {
            int dy = ArmorRenderer.shiftFor(event.getName());
            if (dy == 0) return;
            event.getGuiGraphics().pose().pushMatrix();
            event.getGuiGraphics().pose().translate(0, dy);
            pushed = true;
        });
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, (RenderGuiLayerEvent.Post event) -> {
            if (!pushed) return;
            event.getGuiGraphics().pose().popMatrix();
            pushed = false;
        });
    }
}
