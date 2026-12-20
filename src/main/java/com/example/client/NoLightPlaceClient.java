package com.example.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.HashSet;
import java.util.Set;

public class NoLightPlaceClient implements ClientModInitializer {

    private static final Set<Item> BLOCKED_LIGHT_ITEMS = new HashSet<>();

    static {
        BLOCKED_LIGHT_ITEMS.add(Items.TORCH);
        BLOCKED_LIGHT_ITEMS.add(Items.SOUL_TORCH);
        BLOCKED_LIGHT_ITEMS.add(Items.REDSTONE_TORCH);
        BLOCKED_LIGHT_ITEMS.add(Items.LANTERN);
        BLOCKED_LIGHT_ITEMS.add(Items.SOUL_LANTERN);
        BLOCKED_LIGHT_ITEMS.add(Items.REDSTONE_LAMP);
        BLOCKED_LIGHT_ITEMS.add(Items.GLOWSTONE);
        BLOCKED_LIGHT_ITEMS.add(Items.SEA_LANTERN);
        BLOCKED_LIGHT_ITEMS.add(Items.JACK_O_LANTERN);
        BLOCKED_LIGHT_ITEMS.add(Items.SHROOMLIGHT);
        BLOCKED_LIGHT_ITEMS.add(Items.OCHRE_FROGLIGHT);
        BLOCKED_LIGHT_ITEMS.add(Items.VERDANT_FROGLIGHT);
        BLOCKED_LIGHT_ITEMS.add(Items.PEARLESCENT_FROGLIGHT);
        BLOCKED_LIGHT_ITEMS.add(BuiltInRegistries.ITEM.getValue(
                Identifier.fromNamespaceAndPath("minecraft", "copper_bulb")));
    }

    private static KeyMapping lockKey;
    private static boolean isLocked = false;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("nolightplace", "general"));

        lockKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.nolightplace.lock",
                InputConstants.getKey("key.keyboard.left.alt").getValue(),
                category
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (lockKey.consumeClick()) {
                isLocked = !isLocked;
                if (client.player != null) {
                    Component msg = isLocked
                            ? Component.translatable("message.nolightplace.on").withStyle(ChatFormatting.RED)
                            : Component.translatable("message.nolightplace.off").withStyle(ChatFormatting.GREEN);
                    client.player.sendOverlayMessage(msg);
                }
            }
        });

        UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> {
            if (shouldBlockPlacement(player, hand)) {
                return InteractionResult.FAIL;
            }
            return InteractionResult.PASS;
        });

        UseItemCallback.EVENT.register((player, level, hand) -> {
            if (shouldBlockPlacement(player, hand)) {
                return InteractionResult.FAIL;
            }
            return InteractionResult.PASS;
        });
    }

    private static boolean shouldBlockPlacement(Player player, InteractionHand hand) {
        if (hand != InteractionHand.OFF_HAND) return false;
        if (!isLocked) return false;
        ItemStack offhand = player.getOffhandItem();
        Item item = offhand.getItem();
        return BLOCKED_LIGHT_ITEMS.contains(item);
    }
}