package com.ddapa.craft.client;

import com.ddapa.craft.CraftMod;
import com.ddapa.craft.rarity.WeaponRarity;
import com.mojang.math.Vector3f;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.concurrent.ThreadLocalRandom;

@Mod.EventBusSubscriber(modid = CraftMod.MOD_ID, value = Dist.CLIENT,
        bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class WeaponAuraClient {
    private static final DustParticleOptions BLUE =
            new DustParticleOptions(new Vector3f(0.20F, 0.72F, 1.00F), 0.85F);
    private static final DustParticleOptions PURPLE =
            new DustParticleOptions(new Vector3f(0.72F, 0.25F, 1.00F), 1.00F);

    private WeaponAuraClient() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null) {
            return;
        }

        // A soft particle aura around rare weapons held in either hand.
        spawnHeldAura(minecraft.player.getMainHandItem(), minecraft.player.getEyePosition(),
                minecraft.player.getLookAngle());
        spawnHeldAura(minecraft.player.getOffhandItem(), minecraft.player.getEyePosition(),
                minecraft.player.getLookAngle());

        // Dropped rare weapons emit particles while the player is nearby.
        for (ItemEntity itemEntity : minecraft.level.getEntitiesOfClass(
                ItemEntity.class, minecraft.player.getBoundingBox().inflate(14.0D))) {
            ItemStack stack = itemEntity.getItem();
            int stars = WeaponRarity.getStars(stack);
            if (stars < 2 || !WeaponRarity.isSupportedWeapon(stack)) {
                continue;
            }

            if (ThreadLocalRandom.current().nextFloat() < 0.22F) {
                DustParticleOptions particle = stars == 2 ? BLUE : PURPLE;
                double x = itemEntity.getX() + randomOffset(0.28D);
                double y = itemEntity.getY() + 0.25D + ThreadLocalRandom.current().nextDouble() * 0.55D;
                double z = itemEntity.getZ() + randomOffset(0.28D);
                minecraft.level.addParticle(particle, x, y, z, 0.0D, 0.012D, 0.0D);
            }
        }
    }

    private static void spawnHeldAura(ItemStack stack, Vec3 eyePosition, Vec3 look) {
        int stars = WeaponRarity.getStars(stack);
        if (stars < 2 || !WeaponRarity.isSupportedWeapon(stack)) {
            return;
        }

        if (ThreadLocalRandom.current().nextFloat() > 0.48F) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        DustParticleOptions particle = stars == 2 ? BLUE : PURPLE;
        Vec3 center = eyePosition.add(look.scale(0.62D));
        double x = center.x + randomOffset(0.24D);
        double y = center.y - 0.18D + randomOffset(0.22D);
        double z = center.z + randomOffset(0.24D);

        minecraft.level.addParticle(particle, x, y, z, 0.0D, 0.018D, 0.0D);
    }

    private static double randomOffset(double radius) {
        return (ThreadLocalRandom.current().nextDouble() - 0.5D) * radius * 2.0D;
    }
}
