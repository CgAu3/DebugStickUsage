package net.abslb.debugstickusage;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

// An example config class. This is not required, but it's a good idea to have one to keep your config organized.
// Demonstrates how to use Neo's config APIs
@EventBusSubscriber(modid = Debugstickusage.MODID)
public class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    private static final ModConfigSpec.BooleanValue ALLOW_TURTLE_EGGS =
        BUILDER.comment("Whether Survival Mode players can debug turtle egg counts")
            .define("AllowTurtleEggs", true);

    private static final ModConfigSpec.ConfigValue<List<? extends String>> BLACK_LISTED_BLOCKS =
        BUILDER.comment("The Blocks that cannot be debugged in Survival Mode")
            .defineListAllowEmpty(
                "BlacklistedBlocks",
                List.of("minecraft:command_block"),
                () -> "",
                Config::validateBlockName
            );

    private static final ModConfigSpec.ConfigValue<List<? extends String>> BLACK_LISTED_BLOCK_TAGS =
        BUILDER.comment("The Block Tags that cannot be debugged in Survival Mode")
            .defineListAllowEmpty(
                "BlacklistedBlockTags",
                List.of(),
                () -> "",
                Config::validateBlockTag
            );

    static final ModConfigSpec SPEC = BUILDER.build();

    public static boolean allowTurtuleEggs;
    public static Set<Block> blacklistedBlocks;
    public static Set<TagKey<Block>> blacklistedBlockTags;

    private static boolean validateBlockName(final Object obj) {
        return obj instanceof String blockName && BuiltInRegistries.BLOCK.containsKey(Identifier.parse(blockName));
    }

    private static boolean validateBlockTag(final Object obj) {
        return obj instanceof String;
        // Tags that don't exist just return an empty list, no need to validate existence
    }

    @SubscribeEvent
    static void onLoad(final ModConfigEvent event) {
        allowTurtuleEggs = ALLOW_TURTLE_EGGS.get();
        blacklistedBlocks = BLACK_LISTED_BLOCKS.get().stream()
            .map(
                blockName ->
                    BuiltInRegistries.BLOCK.getValue(Identifier.parse(blockName))
            )
            .collect(Collectors.toSet());
        blacklistedBlockTags = BLACK_LISTED_BLOCK_TAGS.get().stream()
            .map(
                blockTagName ->
                    TagKey.create(Registries.BLOCK,Identifier.parse(blockTagName))
            )
            .collect(Collectors.toSet());
    }
}
