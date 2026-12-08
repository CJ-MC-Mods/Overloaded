package com.cjm721.overloaded.block;

import com.cjm721.overloaded.block.basic.*;
import com.cjm721.overloaded.block.basic.container.*;
import com.cjm721.overloaded.block.basic.hyperTransfer.*;
import com.cjm721.overloaded.item.ModItems;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Function;
import java.util.function.Supplier;

import static com.cjm721.overloaded.Overloaded.*;
import static com.cjm721.overloaded.block.ModBlock.getDefaultProperties;

public final class ModBlocks {

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);

    public final static DeferredBlock<BlockCreativeGenerator> creativeGenerator = registerBlock("creative_generator", BlockCreativeGenerator::new, BlockBehaviour.Properties::of);
    public final static DeferredBlock<BlockAlmostInfiniteBarrel> almostInfiniteBarrel = registerBlock("almost_infinite_barrel",BlockAlmostInfiniteBarrel::new, ModBlock::getDefaultProperties);
    public final static DeferredBlock<BlockTrueInfiniteBarrel> trueInfiniteBarrel = registerBlock("true_infinite_barrel",BlockTrueInfiniteBarrel::new, ModBlock::getDefaultProperties);
    public final static DeferredBlock<BlockAlmostInfiniteTank> almostInfiniteTank = registerBlock("almost_infinite_tank",BlockAlmostInfiniteTank::new, ModBlock::getDefaultProperties);
    public final static DeferredBlock<BlockTrueInfiniteTank> trueInfiniteTank = registerBlock("true_infinite_tank",BlockTrueInfiniteTank::new, ModBlock::getDefaultProperties);
    public final static DeferredBlock<BlockAlmostInfiniteCapacitor> almostInfiniteCapacitor = registerBlock("almost_infinite_capacitor",BlockAlmostInfiniteCapacitor::new, ModBlock::getDefaultProperties);
    public final static DeferredBlock<BlockTrueInfiniteCapacitor> trueInfiniteCapacitor = registerBlock("true_infinite_capacitor",BlockTrueInfiniteCapacitor::new, ModBlock::getDefaultProperties);
    public final static DeferredBlock<BlockHyperItemReceiver> hyperItemReceiver = registerBlock("hyper_item_receiver",BlockHyperItemReceiver::new, ModBlock::getDefaultProperties);
    public final static DeferredBlock<BlockHyperItemSender> hyperItemSender = registerBlock("hyper_item_sender",BlockHyperItemSender::new, ModBlock::getDefaultProperties);
    public final static DeferredBlock<BlockHyperFluidReceiver> hyperFluidReceiver = registerBlock("hyper_fluid_receiver",BlockHyperFluidReceiver::new, ModBlock::getDefaultProperties);
    public final static DeferredBlock<BlockHyperFluidSender> hyperFluidSender = registerBlock("hyper_fluid_sender",BlockHyperFluidSender::new, ModBlock::getDefaultProperties);
    public final static DeferredBlock<BlockHyperEnergyReceiver> hyperEnergyReceiver = registerBlock("hyper_energy_receiver",BlockHyperEnergyReceiver::new, ModBlock::getDefaultProperties);
    public final static DeferredBlock<BlockHyperEnergySender> hyperEnergySender = registerBlock("hyper_energy_sender",BlockHyperEnergySender::new, ModBlock::getDefaultProperties);
    public final static DeferredBlock<BlockInfiniteWaterSource> infiniteWaterSource = registerBlock("infinite_water_source",BlockInfiniteWaterSource::new, ModBlock::getDefaultProperties);
    public final static DeferredBlock<BlockEnergyExtractor> energyExtractor = registerBlock("energy_extractor",BlockEnergyExtractor::new, ModBlock::getDefaultProperties);
    public final static DeferredBlock<BlockNetherStar> netherStarBlock = registerBlock("nether_star_block",BlockNetherStar::new, ModBlock::getDefaultProperties);
    public final static DeferredBlock<BlockPlayerInterface> playerInterface = registerBlock("player_interface",BlockPlayerInterface::new, ModBlock::getDefaultProperties);
    public final static DeferredBlock<BlockItemInterface> itemInterface = registerBlock("item_interface",BlockItemInterface::new, ModBlock::getDefaultProperties);
    public final static DeferredBlock<BlockMatterPurifier> matterPurifier = registerBlock("matter_purifier",BlockMatterPurifier::new, ModBlock::getDefaultProperties);
    public final static DeferredBlock<BlockTeamLoader> teamLoader = registerBlock("team_loader",BlockTeamLoader::new, ModBlock::getDefaultProperties);
    public final static DeferredBlock<BlockInstantFurnace> instantFurnace = registerBlock("instant_furnace",BlockInstantFurnace::new, ModBlock::getDefaultProperties);
    public final static DeferredBlock<BlockItemManipulator> itemManipulator = registerBlock("item_manipulator",BlockItemManipulator::new, ModBlock::getDefaultProperties);
    public final static DeferredBlock<BlockEnergyInjectorChest> energyInjectorChest = registerBlock("energy_injector_chest",BlockEnergyInjectorChest::new, ModBlock::getDefaultProperties);

    private static <T extends Block> DeferredBlock<T> registerBlock(String name, Function<BlockBehaviour.Properties, T> block, Supplier<BlockBehaviour.Properties> properties) {
        DeferredBlock<T> defBlock = BLOCKS.register(name, () -> block.apply(properties.get()));
        ModItems.ITEMS.registerSimpleBlockItem(defBlock);
        return defBlock;
    }
}
