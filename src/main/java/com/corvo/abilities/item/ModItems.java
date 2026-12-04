package com.corvo.abilities.item;

import com.corvo.abilities.CorvoAbilitiesMod;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, CorvoAbilitiesMod.MOD_ID);

    public static final RegistryObject<Item> CORVO_MASK =
            ITEMS.register("corvo_mask", CorvoMaskItem::new);

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
