package com.ddapa.craft.rarity;

import com.ddapa.craft.CraftMod;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TridentItem;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Mod.EventBusSubscriber(modid = CraftMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class WeaponRarity {
    public static final String NBT_KEY = "craft_weapon_stars";

    private static final UUID TWO_STAR_SPEED =
            UUID.fromString("c2a43d51-17ad-4b54-93f2-100000000002");
    private static final UUID THREE_STAR_SPEED =
            UUID.fromString("c2a43d51-17ad-4b54-93f2-100000000003");
    private static final UUID THREE_STAR_DAMAGE =
            UUID.fromString("c2a43d51-17ad-4b54-93f2-100000000004");

    private WeaponRarity() {
    }

    public static boolean isSupportedWeapon(ItemStack stack) {
        return stack.getItem() instanceof SwordItem
                || stack.getItem() instanceof AxeItem
                || stack.getItem() instanceof BowItem
                || stack.getItem() instanceof CrossbowItem
                || stack.getItem() instanceof TridentItem;
    }

    public static int getStars(ItemStack stack) {
        if (!stack.hasTag()) {
            return 0;
        }
        return stack.getTag().getInt(NBT_KEY);
    }

    public static void setStars(ItemStack stack, int stars) {
        stack.getOrCreateTag().putInt(NBT_KEY, Math.max(1, Math.min(3, stars)));
    }

    @SubscribeEvent
    public static void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
        ItemStack result = event.getCrafting();
        if (result.isEmpty() || !isSupportedWeapon(result)) {
            return;
        }

        // Do not reroll a stack that already carries rarity data.
        if (getStars(result) > 0) {
            return;
        }

        int roll = ThreadLocalRandom.current().nextInt(100);
        int stars = roll < 60 ? 1 : (roll < 90 ? 2 : 3);
        setStars(result, stars);
    }

    @SubscribeEvent
    public static void onAttributeModifiers(ItemAttributeModifierEvent event) {
        ItemStack stack = event.getItemStack();
        int stars = getStars(stack);

        if (stars == 2) {
            addMultiplier(event, Attributes.ATTACK_SPEED,
                    "Craft two-star attack speed", 0.15D, TWO_STAR_SPEED);
        } else if (stars >= 3) {
            addMultiplier(event, Attributes.ATTACK_SPEED,
                    "Craft three-star attack speed", 0.30D, THREE_STAR_SPEED);
            addMultiplier(event, Attributes.ATTACK_DAMAGE,
                    "Craft three-star attack damage", 0.10D, THREE_STAR_DAMAGE);
        }
    }

    private static void addMultiplier(ItemAttributeModifierEvent event,
                                      Attribute attribute,
                                      String name,
                                      double amount,
                                      UUID id) {
        event.getModifiers().put(attribute,
                new AttributeModifier(id, name, amount, AttributeModifier.Operation.MULTIPLY_TOTAL));
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        int stars = getStars(stack);
        if (stars < 1 || !isSupportedWeapon(stack)) {
            return;
        }

        ChatFormatting color = stars == 1
                ? ChatFormatting.GRAY
                : (stars == 2 ? ChatFormatting.AQUA : ChatFormatting.LIGHT_PURPLE);

        String starText = stars == 1 ? "★" : (stars == 2 ? "★★" : "★★★");
        String quality = stars == 1 ? "Обычное качество"
                : (stars == 2 ? "Редкое качество" : "Эпическое качество");

        event.getToolTip().add(new TextComponent(starText).withStyle(color));
        event.getToolTip().add(new TextComponent(quality).withStyle(color));

        if (stars == 2) {
            event.getToolTip().add(new TextComponent("+15% к скорости атаки")
                    .withStyle(ChatFormatting.DARK_AQUA));
        } else if (stars == 3) {
            event.getToolTip().add(new TextComponent("+30% к скорости атаки")
                    .withStyle(ChatFormatting.LIGHT_PURPLE));
            event.getToolTip().add(new TextComponent("+10% к урону")
                    .withStyle(ChatFormatting.LIGHT_PURPLE));
        }
    }
}
