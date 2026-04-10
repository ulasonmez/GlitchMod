package co.blumeplugins.glitchmod.item.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import org.joml.Vector3f;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class ErrorItem extends Item {
    public ErrorItem(Properties pProperties) {
        super(pProperties.rarity(Rarity.UNCOMMON));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level pLevel, Player pPlayer, InteractionHand pHand) {
        ItemStack itemstack = pPlayer.getItemInHand(pHand);

        if (!pLevel.isClientSide) {
            // Increased distance raytrace (e.g., 100 blocks)
            double distance = 200.0D;
            Vec3 startPos = pPlayer.getEyePosition(1.0F);
            Vec3 lookVec = pPlayer.getViewVector(1.0F);
            Vec3 endPos = startPos.add(lookVec.x * distance, lookVec.y * distance, lookVec.z * distance);

            BlockHitResult blockHitResult = pLevel.clip(new ClipContext(
                    startPos, endPos, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, pPlayer));

            if (blockHitResult.getType() == HitResult.Type.BLOCK) {
                BlockPos pos = blockHitResult.getBlockPos();
                Direction direction = blockHitResult.getDirection();

                // Calculate teleport position based on the face we hit
                double x = pos.getX() + 0.5 + direction.getStepX();
                double y = pos.getY() + direction.getStepY();
                double z = pos.getZ() + 0.5 + direction.getStepZ();

                // Teleport the player
                pPlayer.teleportTo(x, y, z);

                // Spawn purple dust particles around the player
                if (pLevel instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(new DustParticleOptions(new Vector3f(0.6f, 0.0f, 0.9f), 1.0f), x, y + 1.0, z, 100, 0.5, 1.0, 0.5, 0.1);
                }

                // Sound effect (Enderman teleport sound)
                pLevel.playSound(null, pPlayer.getX(), pPlayer.getY(), pPlayer.getZ(),
                        SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.0F);

                // Consume item
                if (!pPlayer.getAbilities().instabuild) {
                    itemstack.shrink(1);
                }
            }
        }
        return InteractionResultHolder.success(itemstack);
    }
}
