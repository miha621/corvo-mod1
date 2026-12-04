package com.corvo.abilities.util;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class MorphHelper {

    public static boolean isPeacefulAnimal(EntityType<?> type) {
        if (type == null || type == EntityType.PLAYER) return false;
        MobCategory cat = type.getCategory();
        return cat == MobCategory.CREATURE
                || cat == MobCategory.AMBIENT
                || cat == MobCategory.WATER_CREATURE
                || cat == MobCategory.WATER_AMBIENT
                || cat == MobCategory.AXOLOTLS
                || cat == MobCategory.UNDERGROUND_WATER_CREATURE;
    }

    public static List<EntityType<?>> getAllPeacefulAnimals(Level level) {
        List<EntityType<?>> list = new ArrayList<>();
        for (EntityType<?> type : ForgeRegistries.ENTITY_TYPES.getValues()) {
            if (!isPeacefulAnimal(type)) continue;
            try {
                Entity test = type.create(level);
                if (test instanceof LivingEntity) {
                    list.add(type);
                }
            } catch (Exception ignored) {
                // Пропускаем сущности, которые не могут быть созданы напрямую
            }
        }
        list.sort(Comparator.comparing(t -> t.getDescription().getString(), String.CASE_INSENSITIVE_ORDER));
        return list;
    }

    public static boolean isValidMorphId(String id) {
        if (id == null || id.isEmpty()) return true; // Пустой ID = возврат в облик человека
        ResourceLocation rl = ResourceLocation.tryParse(id);
        if (rl == null) return false;
        EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(rl);
        return isPeacefulAnimal(type);
    }
}
