package pepjebs.thirdpersonmaps.client;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.JanksonConfigSerializer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.resources.Identifier;
import pepjebs.thirdpersonmaps.client.ui.ThirdPersonMapsHUD;
import pepjebs.thirdpersonmaps.config.ThirdPersonMapsConfig;

public class ThirdPersonMapsClient implements ClientModInitializer {

    public static final String MOD_ID = "third_person_maps";

    @Override
    public void onInitializeClient() {
        AutoConfig.register(ThirdPersonMapsConfig.class, JanksonConfigSerializer::new);
        // Drawn right after the status-effect icons (which it avoids when anchored top-right)
        HudElementRegistry.attachElementAfter(
                VanillaHudElements.MOB_EFFECTS,
                Identifier.fromNamespaceAndPath(MOD_ID, "held_map"),
                new ThirdPersonMapsHUD());
    }
}
