package com.example.orbital.item;

import com.example.orbital.OrbitalMod;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class OrbitalRemoteItem extends Item {
    public OrbitalRemoteItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (world.isClient()) {
            return ActionResult.SUCCESS;
        }

        HitResult hit = user.raycast(128.0, 0.0f, false);
        BlockPos target = (hit instanceof BlockHitResult bhr)
            ? bhr.getBlockPos()
            : user.getBlockPos();

        OrbitalMod.STRIKES.scheduleStrike((ServerWorld) world, target, user.getUuid());
        user.getItemCooldownManager().set(stack, 60);
        return ActionResult.CONSUME;
    }
}
