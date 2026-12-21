package net.mintyparadice.dust.movement;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.mintyparadice.dust.registry.ModAttributes;

/**
 * Reconciles walking and sprint speed modifiers from current player input state.
 */
public final class MovementSpeedModifierService {

    private static final ResourceLocation WALKING = ResourceLocation.fromNamespaceAndPath("dust", "walking");
    private static final ResourceLocation SPRINTING = ResourceLocation.withDefaultNamespace("sprinting");


    private MovementSpeedModifierService() {
    }


    public static void reconcile(Player player) {
        AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) {
            return;
        }
        MovementSpeedRules.Action action = MovementSpeedRules.action(player.isSprinting(), player.isShiftKeyDown());
        update(speed, WALKING, action == MovementSpeedRules.Action.WALKING ? MovementSpeedRules.modifierAmount(player.getAttributeValue(ModAttributes.WALKING_SPEED)) : 0);
        update(speed, SPRINTING, action == MovementSpeedRules.Action.SPRINTING ? MovementSpeedRules.modifierAmount(player.getAttributeValue(ModAttributes.SPRINTING_SPEED)) : 0);
    }


    private static void update(AttributeInstance instance, ResourceLocation id, double amount) {
        AttributeModifier old = instance.getModifier(id);
        if (amount == 0) {
            if (old != null) {
                instance.removeModifier(id);
            }
            return;
        }
        if (old != null && old.operation() == AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL && old.amount() == amount) {
            return;
        }
        if (old != null) {
            instance.removeModifier(id);
        }
        instance.addTransientModifier(new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }

}
