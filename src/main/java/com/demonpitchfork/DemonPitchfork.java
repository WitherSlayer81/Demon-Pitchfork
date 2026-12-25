package com.demonpitchfork;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Unit;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.Weapon;

public class DemonPitchfork implements ModInitializer {
    public static final ResourceKey<Item> KEY = ResourceKey.create(Registries.ITEM,
            Identifier.fromNamespaceAndPath("demonpitchfork", "demon_pitchfork"));

    @Override
    public void onInitialize() {
        Item pitchfork = Registry.register(BuiltInRegistries.ITEM, KEY, new PitchforkItem(new Item.Properties()
                .setId(KEY)
                .spear(ToolMaterial.NETHERITE, 1.15F, 1.2F, 0.4F, 2.5F, 9.0F, 5.5F, 5.1F, 8.75F, 4.6F)
                // 19 attack damage, sword speed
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
    }
}
