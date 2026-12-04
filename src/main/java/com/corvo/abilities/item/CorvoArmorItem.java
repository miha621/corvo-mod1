package com.corvo.abilities.item;

import com.corvo.abilities.CorvoAbilitiesMod;
import com.corvo.abilities.client.armor.CorvoArmorItemRenderer;
import com.corvo.abilities.client.armor.CorvoArmorModel;
import com.corvo.abilities.client.armor.CorvoArmorTexture;
import com.corvo.abilities.client.mask.ModModelLayers;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

public class CorvoArmorItem extends ArmorItem {

    public CorvoArmorItem(Type type) {
        super(ModArmorMaterials.CORVO_ARMOR, type, new Properties()
                .stacksTo(1)
                .fireResistant()
                .rarity(Rarity.EPIC));
    }

    @Override
    public boolean isDamageable(ItemStack stack) {
        return false;
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        return CorvoAbilitiesMod.MOD_ID + ":corvo_armor_dynamic";
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level,
                                List<Component> tooltip, TooltipFlag flag) {
        switch (this.getType()) {
            case CHESTPLATE -> tooltip.add(Component.literal("Тяжёлое дануоллское пальто с перевязью и флаконами Пьеро").withStyle(ChatFormatting.GRAY));
            case LEGGINGS -> tooltip.add(Component.literal("Укреплённые штаны с полами плаща и кобурой ассасина").withStyle(ChatFormatting.GRAY));
            case BOOTS -> tooltip.add(Component.literal("Бесшумные тактические сапоги со стальными щитками").withStyle(ChatFormatting.GRAY));
            default -> {}
        }
        tooltip.add(Component.literal("Полный сет Лорда-защитника: скорость, стойкость, неразрушимость").withStyle(ChatFormatting.DARK_AQUA));
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private CorvoArmorModel armorModel;
            private CorvoArmorItemRenderer itemRenderer;

            private ModelLayerLocation getLayerForType() {
                return switch (CorvoArmorItem.this.getType()) {
                    case CHESTPLATE -> ModModelLayers.CORVO_CHESTPLATE;
                    case LEGGINGS -> ModModelLayers.CORVO_LEGGINGS;
                    case BOOTS -> ModModelLayers.CORVO_BOOTS;
                    default -> ModModelLayers.CORVO_CHESTPLATE;
                };
            }

            @Override
            public @NotNull HumanoidModel<?> getHumanoidArmorModel(
                    LivingEntity livingEntity, ItemStack itemStack,
                    EquipmentSlot equipmentSlot, HumanoidModel<?> original) {
                CorvoArmorTexture.ensureRegistered();
                if (this.armorModel == null) {
                    this.armorModel = new CorvoArmorModel(
                            Minecraft.getInstance().getEntityModels().bakeLayer(getLayerForType())
                    );
                }
                return this.armorModel;
            }

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (this.itemRenderer == null) {
                    this.itemRenderer = new CorvoArmorItemRenderer(CorvoArmorItem.this.getType());
                }
                return this.itemRenderer;
            }
        });
    }
}
