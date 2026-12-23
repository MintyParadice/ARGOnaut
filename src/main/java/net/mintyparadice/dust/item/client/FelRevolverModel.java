package net.mintyparadice.dust.item.client;

import net.minecraft.resources.ResourceLocation;
import net.mintyparadice.dust.DUST;
import net.mintyparadice.dust.item.FelRevolver;
import software.bernie.geckolib.model.GeoModel;

public class FelRevolverModel extends GeoModel<FelRevolver> {
    @Override
    public ResourceLocation getModelResource(FelRevolver animatable) {
        return ResourceLocation.fromNamespaceAndPath(DUST.MOD_ID, "geo/fel_revolver.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(FelRevolver animatable) {
        return ResourceLocation.fromNamespaceAndPath(DUST.MOD_ID, "textures/item/fel_revolver.png");
    }

    @Override
    public ResourceLocation getAnimationResource(FelRevolver animatable) {
        return ResourceLocation.fromNamespaceAndPath(DUST.MOD_ID, "animations/fel_revolver.animation.json");
    }
}