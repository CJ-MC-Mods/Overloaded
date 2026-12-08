package com.cjm721.overloaded.item.functional.armor;

import com.cjm721.overloaded.item.ModItems;
import com.cjm721.overloaded.util.IModRegistrable;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.Nullable;

import javax.annotation.Nonnull;
import java.text.NumberFormat;
import java.util.EnumMap;
import java.util.List;

import static com.cjm721.overloaded.Overloaded.MODID;

@EventBusSubscriber(modid = MODID, bus = EventBusSubscriber.Bus.GAME)
public abstract class AbstractMultiArmor extends ArmorItem implements IModRegistrable, IMultiArmor {

    public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, MODID);

    private static final ResourceLocation[] ARMOR_HEALTH_MODIFIERS =
            new ResourceLocation[]{
                    ResourceLocation.fromNamespaceAndPath(MODID, "armor_health_boots"),
                    ResourceLocation.fromNamespaceAndPath(MODID, "armor_health_leggings"),
                    ResourceLocation.fromNamespaceAndPath(MODID, "armor_health_chestplate"),
                    ResourceLocation.fromNamespaceAndPath(MODID, "armor_health_helmet")
            };
    public static final Holder<ArmorMaterial> pureMatter =
            ARMOR_MATERIALS.register("multi_armor", () -> new ArmorMaterial(
                    Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
                        map.put(ArmorItem.Type.BOOTS, 100);
                        map.put(ArmorItem.Type.LEGGINGS, 100);
                        map.put(ArmorItem.Type.CHESTPLATE, 100);
                        map.put(ArmorItem.Type.HELMET, 100);
                        map.put(ArmorItem.Type.BODY, 100);
                    }), 100,
                    SoundEvents.ARMOR_EQUIP_GENERIC,
                    () -> Ingredient.of(),
                    List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(MODID, "pure_matter"))),
                    100,
                    100));

    AbstractMultiArmor(ArmorItem.Type equipmentSlot, Properties properties) {
        super(
                pureMatter,
                equipmentSlot,
                properties
                        .durability(-1)
                        .stacksTo(1)
                        .rarity(Rarity.EPIC)
                        .fireResistant());

        net.minecraft.world.level.block.DispenserBlock.registerBehavior(this, ArmorItem.DISPENSE_ITEM_BEHAVIOR);
        ModItems.addToSecondaryInit(this);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        @Nullable IEnergyStorage energy = stack
                .getCapability(Capabilities.EnergyStorage.ITEM);
        if (energy != null) {
            tooltipComponents.add(
                    Component.literal(
                            "Energy Stored: "
                                    + NumberFormat.getInstance().format(energy.getEnergyStored())));
        }
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    }

    @Override
    public int getEnchantmentValue() {
        return 15;
    }

    @Override
    public boolean isEnchantable(@Nonnull ItemStack stack) {
        return stack.getMaxStackSize() == 1;
    }

    @Override
    public boolean isBarVisible(@Nonnull ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(@Nonnull ItemStack stack) {
        IEnergyStorage storage = stack.getCapability(Capabilities.EnergyStorage.ITEM);
        if (storage == null || storage.getMaxEnergyStored() <= 0) {
            return 0;
        }
        return Math.round(13.0F * storage.getEnergyStored() / (float) storage.getMaxEnergyStored());
    }

    @Override
    public int getBarColor(@Nonnull ItemStack stack) {
        IEnergyStorage storage = stack.getCapability(Capabilities.EnergyStorage.ITEM);
        float f = storage == null || storage.getMaxEnergyStored() <= 0
                ? 0.0F
                : Math.max(0.0F, (float) storage.getEnergyStored() / (float) storage.getMaxEnergyStored());
        return Mth.hsvToRgb(f / 3.0F, 1.0F, 1.0F);
    }

    @SubscribeEvent
    public static void onItemAttributeModifiers(ItemAttributeModifierEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.getItem() instanceof AbstractMultiArmor armor) {
            int slotIndex = armor.getEquipmentSlot().getIndex();
            if (slotIndex >= 0 && slotIndex < ARMOR_HEALTH_MODIFIERS.length && hasPower(stack)) {
                event.addModifier(
                        Attributes.MAX_HEALTH,
                        new AttributeModifier(
                                ARMOR_HEALTH_MODIFIERS[slotIndex],
                                armor.getDefense() / 2.0,
                                AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.bySlot(armor.getEquipmentSlot()));
            }
        }
    }

    private static boolean hasPower(ItemStack stack) {
        IEnergyStorage storage = stack.getCapability(Capabilities.EnergyStorage.ITEM);
        return storage != null && storage.getEnergyStored() > 0;
    }

    @Override
    @Nonnull
    public Component getName(@Nonnull ItemStack stack) {
        return super.getName(stack).copy().withStyle(ChatFormatting.GOLD);
    }

    @Override
    public boolean isFoil(@Nonnull ItemStack stack) {
        return false;
    }
}
