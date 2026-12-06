package pepjebs.thirdpersonmaps.client.ui;

import me.shedaniel.autoconfig.AutoConfig;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.MapRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import pepjebs.thirdpersonmaps.config.ThirdPersonMapsConfig;

/**
 * Draws held filled maps as a HUD overlay while in third person.
 */
@Environment(EnvType.CLIENT)
public class ThirdPersonMapsHUD implements HudElement {

    private static final Identifier MAP_CHKRBRD =
            Identifier.fromNamespaceAndPath("third_person_maps", "textures/gui/hud/map_background.png");

    // Reused each frame
    private final MapRenderState mapRenderState = new MapRenderState();

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft client = Minecraft.getInstance();
        if (!shouldDraw(client)) return;
        boolean isPlayerLeftHanded = client.player.getMainArm() == HumanoidArm.LEFT;
        if (client.player.getMainHandItem().is(Items.FILLED_MAP)) {
            renderMapHUDFromItemStack(client, graphics, client.player.getMainHandItem(), isPlayerLeftHanded);
        }
        if (client.player.getOffhandItem().is(Items.FILLED_MAP)) {
            renderMapHUDFromItemStack(client, graphics, client.player.getOffhandItem(), !isPlayerLeftHanded);
        }
    }

    private boolean shouldDraw(Minecraft client) {
        if (client.player == null || client.level == null) return false;
        return !client.options.getCameraType().isFirstPerson()
                && !client.getDebugOverlay().showDebugScreen();
    }

    private void renderMapHUDFromItemStack(Minecraft client, GuiGraphicsExtractor graphics, ItemStack map, boolean isLeft) {
        var mapId = map.get(DataComponents.MAP_ID);
        if (mapId == null) return;
        var state = MapItem.getSavedData(mapId, client.level);
        if (state == null) return;
        ThirdPersonMapsConfig conf = AutoConfig.getConfigHolder(ThirdPersonMapsConfig.class).getConfig();

        // Position: top-left for the left hand, top-right for the right hand
        int mapScaling = (int) Math.floor(conf.forceMapScaling / 100.0 * graphics.guiHeight());
        int x = isLeft ? 0 : graphics.guiWidth() - mapScaling;
        int y = 0;
        if (isLeft) {
            x += conf.mapHorizontalOffsetLeftHand;
            y += conf.mapVerticalOffsetLeftHand;
        } else {
            x += conf.mapHorizontalOffsetRightHand;
            y += conf.mapVerticalOffsetRightHand;
            // Stay below the status-effect icons (top right)
            boolean hasBeneficial = client.player.getActiveEffects().stream()
                    .anyMatch(p -> p.getEffect().value().isBeneficial());
            boolean hasNegative = client.player.getActiveEffects().stream()
                    .anyMatch(p -> !p.getEffect().value().isBeneficial());
            if (hasNegative && y < 52) {
                y = 52;
            } else if (hasBeneficial && y < 26) {
                y = 26;
            }
        }

        // Draw map background
        graphics.blit(RenderPipelines.GUI_TEXTURED, MAP_CHKRBRD, x, y, 0, 0,
                mapScaling, mapScaling, mapScaling, mapScaling);

        // Draw map data
        x += (mapScaling / 16) - (mapScaling / 64);
        y += (mapScaling / 16) - (mapScaling / 64);
        client.getMapRenderer().extractRenderState(mapId, state, mapRenderState);
        // GUI map drawing renders like an item frame and skips decorations that aren't shown on frames,
        // which includes the player marker. This is a held map, so show everything (like the first-person map).
        for (var decoration : mapRenderState.decorations) {
            decoration.renderOnFrame = true;
        }
        var pose = graphics.pose();
        pose.pushMatrix();
        pose.translate(x, y);
        // Prepare yourself for some magic numbers
        pose.scale((float) mapScaling / 142, (float) mapScaling / 142);
        graphics.map(mapRenderState);
        pose.popMatrix();
    }
}
