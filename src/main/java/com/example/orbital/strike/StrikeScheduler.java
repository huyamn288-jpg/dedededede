package com.example.orbital.strike;

import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

public class StrikeScheduler {
    private static final class ActiveStrike {
        final ServerWorld world;
        final BlockPos center;
        final UUID owner;
        int age = 0;

        ActiveStrike(ServerWorld world, BlockPos center, UUID owner) {
            this.world = world;
            this.center = center;
            this.owner = owner;
        }
    }

    private final List<ActiveStrike> strikes = new ArrayList<>();

    public void scheduleStrike(ServerWorld world, BlockPos center, UUID owner) {
        strikes.add(new ActiveStrike(world, center, owner));
    }

    public void tick(MinecraftServer server) {
        Iterator<ActiveStrike> it = strikes.iterator();
        while (it.hasNext()) {
            ActiveStrike s = it.next();
            s.age++;

            if (s.age == 1) {
                s.world.playSound(null, s.center, SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER,
                    SoundCategory.HOSTILE, 4.0f, 0.7f);
            }

            if (s.age <= 20) {
                for (int y = 0; y < 40; y += 2) {
                    s.world.spawnParticles(ParticleTypes.END_ROD,
                        s.center.getX() + 0.5, s.center.getY() + y, s.center.getZ() + 0.5,
                        3, 0.35, 0.35, 0.35, 0.02);
                }
            }

            int radius = 8;
            int depth = 16;
            int layer = s.age - 15;
            if (layer >= 0 && layer < depth) {
                int y = s.center.getY() - layer;
                for (int dx = -radius; dx <= radius; dx++) {
                    for (int dz = -radius; dz <= radius; dz++) {
                        if (dx * dx + dz * dz <= radius * radius) {
                            BlockPos pos = new BlockPos(s.center.getX() + dx, y, s.center.getZ() + dz);
                            if (!s.world.getBlockState(pos).isOf(Blocks.BEDROCK)) {
                                s.world.setBlockState(pos, Blocks.AIR.getDefaultState(), 3);
                            }
                        }
                    }
                }

                Box box = new Box(s.center).expand(radius + 2, 6, radius + 2);
                for (Entity e : s.world.getOtherEntities(null, box)) {
                    if (!e.getUuid().equals(s.owner) && e instanceof LivingEntity living) {
                        living.kill(s.world);
                    }
                }
            }

            if (s.age >= 15 + depth + 10) {
                it.remove();
            }
        }
    }
}
