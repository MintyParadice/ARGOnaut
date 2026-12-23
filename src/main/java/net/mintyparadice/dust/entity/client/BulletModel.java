package net.mintyparadice.dust.entity.client;

import net.minecraft.resources.ResourceLocation;
import net.mintyparadice.dust.entity.BulletEntity;
import software.bernie.geckolib.model.GeoModel;

public class BulletModel extends GeoModel<BulletEntity> {
    @Override
    public ResourceLocation getModelResource(BulletEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath("dust", "geo/bullet.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(BulletEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath("dust", "textures/entity/bullet/bullet.png");
    }

    @Override
    public ResourceLocation getAnimationResource(BulletEntity animatable) {
        return ResourceLocation.fromNamespaceAndPath("dust", "animations/bullet.animation.json");
    }
}
