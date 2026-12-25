package com.misanthropy.splattered.item;

import com.misanthropy.splattered.GoreNetwork;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

public class WetRagItem extends Item {

    public static final float RADIUS = 2.5F;

    public WetRagItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        Vec3 at = context.getClickLocation();
        level.playSound(player, context.getClickedPos(), SoundEvents.BRUSH_GENERIC, SoundSource.PLAYERS, 0.8F, 0.7F + level.random.nextFloat() * 0.2F);
        level.playSound(player, context.getClickedPos(), SoundEvents.GENERIC_SPLASH, SoundSource.PLAYERS, 0.18F, 1.5F);
        if (level instanceof ServerLevel serverLevel) {
            PacketDistributor.sendToPlayersTrackingChunk(serverLevel, new net.minecraft.world.level.ChunkPos(context.getClickedPos()),
                    new GoreNetwork.S2CWipe(at.x, at.y, at.z, RADIUS));
            if (player != null) {
                context.getItemInHand().hurtAndBreak(1, player, net.minecraft.world.entity.LivingEntity.getSlotForHand(context.getHand()));
                player.getCooldowns().addCooldown(this, 6);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
