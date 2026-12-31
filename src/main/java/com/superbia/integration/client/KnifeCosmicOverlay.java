package com.superbia.integration.client;

import com.superbia.client.model.CosmicBakedModel;
import com.superbia.integration.SuperbiaIntegration;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;

/** Wraps the Blade of Reality Collapse model in the core cosmic overlay, masked to the blade only. */
@EventBusSubscriber(modid = SuperbiaIntegration.MODID, value = Dist.CLIENT)
public final class KnifeCosmicOverlay {
    private static final ResourceLocation MODEL_ID =
            ResourceLocation.fromNamespaceAndPath(SuperbiaIntegration.MODID, "superbia_knife");
    private static final ResourceLocation BLADE_MASK =
            ResourceLocation.fromNamespaceAndPath(SuperbiaIntegration.MODID, "mask/superbia_knife_blade_mask");

    private KnifeCosmicOverlay() {
    }

    @SubscribeEvent
    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        ModelResourceLocation key = new ModelResourceLocation(MODEL_ID, "inventory");
        BakedModel baked = event.getModels().get(key);
        if (baked != null && !(baked instanceof CosmicBakedModel)) {
            event.getModels().put(key, new CosmicBakedModel(baked, BLADE_MASK));
        }
    }
}
