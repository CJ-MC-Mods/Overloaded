package com.cjm721.overloaded;

import com.cjm721.overloaded.block.ModBlocks;
import com.cjm721.overloaded.config.OverloadedConfig;
import com.cjm721.overloaded.item.ModItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

import static com.cjm721.overloaded.Overloaded.MODID;

public class OverloadedItemGroups {

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final Supplier<CreativeModeTab> TECH = CREATIVE_MODE_TABS.register("tech", () -> CreativeModeTab.builder()
            //Set the title of the tab. Don't forget to add a translation!
            .title(Component.translatable("itemGroup." + MODID + ".tech"))
            //Set the icon of the tab.
            .icon(() -> new ItemStack(ModBlocks.creativeGenerator.get()))
            //Add your items to the tab.
            .displayItems((params, output) -> {
                boolean showWip = OverloadedConfig.INSTANCE.developmentConfig.wipStuff;
                ModItems.ITEMS.getEntries().forEach(entry -> {
                    Item item = entry.get();
                    if (showWip || !isWipItem(item)) {
                        output.accept(item);
                    }
                });
            })
            .build()
    );

    public static boolean isWipItem(Item item) {
        return item == ModItems.energyShield.get()
                || item == ModItems.amountSelector.get()
                || item == ModBlocks.matterPurifier.asItem()
                || item == ModBlocks.teamLoader.asItem()
                || item == ModBlocks.itemManipulator.asItem()
                || item == ModBlocks.energyInjectorChest.asItem();
    }
}
