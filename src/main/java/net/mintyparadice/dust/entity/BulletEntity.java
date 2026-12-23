package net.mintyparadice.dust.entity;

import com.mojang.math.Transformation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.mintyparadice.dust.item.ModItems;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.joml.Quaternionf;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;





public class BulletEntity extends ThrowableItemProjectile implements GeoEntity {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private static final float DAMAGE = 6.0F; // 3 hearts

    public BulletEntity(EntityType<? extends ThrowableItemProjectile> type, Level level) {
        super(type, level);
    }

    public BulletEntity(EntityType<? extends ThrowableItemProjectile> type, LivingEntity shooter, Level level) {
        super(type, shooter, level);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.BULLET.get();
    }

    @Override
    public void tick() {
        super.tick();

        // Visible tracer trail so targets can see and dodge the shot
        if (this.level().isClientSide) {
            this.level().addParticle(
                    ParticleTypes.CRIT,
                    this.getX(), this.getY(), this.getZ(),
                    0.0D, 0.0D, 0.0D
            );
        }

        // Despawn after 3 seconds (60 ticks)
        if (this.tickCount > 60) {
            this.discard();
        }
    }

@Override
public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
    // Leave empty if your bullet has no animations
}


    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache () {
        return this.cache;
    }



    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        Entity target = result.getEntity();
        Entity owner = this.getOwner();

        if (target == owner) return;

        target.hurt(this.damageSources().thrown(this, owner), DAMAGE);
        this.discard();
    }



    private void spawnBulletHoleDecal(ServerLevel level, Vec3 hitPos, Direction face) {
        Display.ItemDisplay decal = new Display.ItemDisplay(EntityType.ITEM_DISPLAY, level);

        // Offset slightly off the block face (0.015 blocks) so it doesn't Z-fight/flicker
        double offset = 0.015;
        double x = hitPos.x + face.getStepX() * offset;
        double y = hitPos.y + face.getStepY() * offset;
        double z = hitPos.z + face.getStepZ() * offset;

        // Rotate the flat decal to lie flush against the block face that was hit
        Quaternionf rotation = new Quaternionf();
        switch (face) {
            case UP -> rotation.rotateX((float) Math.toRadians(-90));
            case DOWN -> rotation.rotateX((float) Math.toRadians(90));
            case NORTH -> rotation.rotateY((float) Math.toRadians(180));
            case SOUTH -> {} // Default faces south
            case EAST -> rotation.rotateY((float) Math.toRadians(90));
            case WEST -> rotation.rotateY((float) Math.toRadians(-90));
        }

        // Build NBT data instead of calling the private setters
        CompoundTag tag = new CompoundTag();
        decal.saveWithoutId(tag);

        // 1. Set the item to display
        ItemStack holeStack = new ItemStack(ModItems.BULLET_HOLE.get());
        tag.put("item", holeStack.save(level.registryAccess()));
        tag.putString("item_display", "fixed");
        tag.putFloat("shadow_radius", 0.0f);

        // 2. Build transformation NBT (translation, left_rotation, scale, right_rotation)
        CompoundTag transformTag = new CompoundTag();
        transformTag.put("translation", floatList(0.0f, 0.0f, 0.0f));
        transformTag.put("left_rotation", floatList(rotation.x, rotation.y, rotation.z, rotation.w));
        transformTag.put("scale", floatList(0.25f, 0.25f, 0.01f));
        transformTag.put("right_rotation", floatList(0.0f, 0.0f, 0.0f, 1.0f));
        tag.put("transformation", transformTag);

        decal.load(tag);
        decal.setPos(x, y, z);
        decal.addTag("dust_bullet_hole");

        level.addFreshEntity(decal);
    }

    private ListTag floatList(float... values) {
        ListTag list = new ListTag();
        for (float v : values) {
            list.add(FloatTag.valueOf(v));
        }
        return list;
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        Level level = this.level();

        if (level instanceof ServerLevel serverLevel) {
            Vec3 hitPos = result.getLocation();
            Direction face = result.getDirection();
            BlockPos blockPos = result.getBlockPos();
            BlockState state = level.getBlockState(blockPos);

            // 1. Block chip / dust puff
            serverLevel.sendParticles(
                    new BlockParticleOption(ParticleTypes.BLOCK, state),
                    hitPos.x, hitPos.y, hitPos.z,
                    6, 0.05, 0.05, 0.05, 0.1
            );

            // 2. Tiny smoke wisp at the impact point
            serverLevel.sendParticles(
                    ParticleTypes.SMOKE,
                    hitPos.x + face.getStepX() * 0.02,
                    hitPos.y + face.getStepY() * 0.02,
                    hitPos.z + face.getStepZ() * 0.02,
                    2, 0.02, 0.02, 0.02, 0.01
            );



            // 3. Optional: Spawn a flat charcoal/black bullet hole decal that faces outward
            spawnBulletHoleDecal(serverLevel, hitPos, face);

            this.discard();
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!this.level().isClientSide) {
            this.discard();
        }
    }
}


