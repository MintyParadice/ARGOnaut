package net.mintyparadice.dust.item.client;

import net.mintyparadice.dust.item.FelRevolver;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class FelRevolverRenderer extends GeoItemRenderer<FelRevolver> {
    public FelRevolverRenderer() {
        super(new FelRevolverModel());
    }
}