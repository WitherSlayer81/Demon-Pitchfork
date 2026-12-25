package com.demonpitchfork;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Unit;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.Weapon;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

public class DemonPitchfork implements ModInitializer {
    public static final ResourceKey<Item> KEY = ResourceKey.create(Registries.ITEM,
            Identifier.fromNamespaceAndPath("demonpitchfork", "demon_pitchfork"));

    @Override
    public void onInitialize() {
        Item pitchfork = Registry.register(BuiltInRegistries.ITEM, KEY, new PitchforkItem(new Item.Properties()
                .setId(KEY)
                .spear(ToolMaterial.NETHERITE, 1.15F, 1.2F, 0.4F, 2.5F, 9.0F, 5.5F, 5.1F, 8.75F, 4.6F)
                // 14 attack damage, sword speed
                .sword(ToolMaterial.NETHERITE, 9.0F, -2.4F)
                .component(DataComponents.WEAPON, new Weapon(1, 5.0F))
                .component(DataComponents.UNBREAKABLE, Unit.INSTANCE)
                .fireResistant()));

        CreativeModeTabEvents.modifyOutputEvent(ResourceKey.create(Registries.CREATIVE_MODE_TAB,
                Identifier.fromNamespaceAndPath("minecraft", "combat")))
                .register(output -> output.accept(pitchfork));

        DefaultItemComponentEvents.MODIFY.register(context -> context.modify(pitchfork, builder -> {
            builder.set(DataComponents.PIERCING_WEAPON, null);
            builder.set(DataComponents.ATTACK_ANIMATION, null);
            builder.set(DataComponents.ATTACK_RANGE, null);
            builder.set(DataComponents.MINIMUM_ATTACK_CHARGE, null);
            builder.set(DataComponents.ENCHANTABLE, null);
            builder.set(DataComponents.ENCHANTMENTS, null);
        }));

        // hit through cobwebs
        AttackBlockCallback.EVENT.register((player, level, hand, pos, direction) -> {
            if (level.isClientSide() || player.isSpectator()
                    || !player.getMainHandItem().is(pitchfork)
                    || !level.getBlockState(pos).is(Blocks.COBWEB)) {
                return InteractionResult.PASS;
            }
            Vec3 start = player.getEyePosition();
            Vec3 reach = start.add(player.getViewVector(1.0F).scale(3.0));
            // solid blocks still stop the hit
            Vec3 end = level.clip(new ClipContext(start, reach,
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getLocation();

            Entity closest = null;
            double best = Double.MAX_VALUE;
            for (Entity e : level.getEntities(player, player.getBoundingBox().inflate(4.0))) {
                if (!e.isAttackable() || !e.isPickable()) continue;
                Vec3 hit = e.getBoundingBox().contains(start) ? start
                        : e.getBoundingBox().clip(start, end).orElse(null);
                if (hit != null && start.distanceToSqr(hit) < best) {
                    best = start.distanceToSqr(hit);
                    closest = e;
                }
            }
            if (closest != null) player.attack(closest);
            return InteractionResult.PASS;
        });
    }
}
