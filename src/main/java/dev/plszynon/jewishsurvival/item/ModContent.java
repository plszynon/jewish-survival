package dev.plszynon.jewishsurvival.item;

import dev.plszynon.jewishsurvival.JewishSurvival;
import dev.plszynon.jewishsurvival.block.MenorahBlock;
import dev.plszynon.jewishsurvival.block.ShabbatCandlesBlock;
import dev.plszynon.jewishsurvival.block.TzedakahBoxBlock;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.SoundType;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public final class ModContent {
    private static final List<Item> ALL = new ArrayList<>();

    // Blocks
    public static final Block SCHACH = block("schach", b -> new Block(b.strength(0.4f).sound(SoundType.GRASS).noOcclusion()));
    public static final Block SHABBAT_CANDLES = block("shabbat_candles", b -> new ShabbatCandlesBlock(b.strength(0.2f).sound(SoundType.CANDLE).noOcclusion().lightLevel(s -> s.getValue(ShabbatCandlesBlock.LIT) ? 12 : 0)));
    public static final Block MENORAH = block("menorah", b -> new MenorahBlock(b.strength(0.8f).sound(SoundType.METAL).noOcclusion().lightLevel(s -> s.getValue(MenorahBlock.NIGHTS) == 0 ? 0 : Math.min(15, 5 + s.getValue(MenorahBlock.NIGHTS)))));
    public static final Block TZEDAKAH_BOX = block("tzedakah_box", b -> new TzedakahBoxBlock(b.strength(1.5f).sound(SoundType.METAL).noOcclusion()));

    // Block items
    public static final Item SCHACH_ITEM = blockItem("schach", SCHACH);
    public static final Item SHABBAT_CANDLES_ITEM = blockItem("shabbat_candles", SHABBAT_CANDLES);
    public static final Item MENORAH_ITEM = blockItem("menorah", MENORAH);
    public static final Item TZEDAKAH_BOX_ITEM = blockItem("tzedakah_box", TZEDAKAH_BOX);

    // Tools and ritual objects
    public static final Item JOURNAL = item("observance_journal", JournalItem::new, new Item.Properties().stacksTo(1));
    public static final Item INSPECTION_LENS = item("inspection_lens", InspectionLensItem::new, new Item.Properties().stacksTo(1));
    public static final Item SHOFAR = item("shofar", ShofarItem::new, new Item.Properties().stacksTo(1));
    public static final Item LULAV_AND_ETROG = item("lulav_and_etrog", LulavItem::new, new Item.Properties().stacksTo(1));
    public static final Item MEGILLAH = item("megillah", MegillahItem::new, new Item.Properties().stacksTo(1));
    public static final Item STUDY_BOOK = item("study_book", StudyBookItem::new, new Item.Properties().stacksTo(1));
    public static final Item DREIDEL = item("dreidel", DreidelItem::new, new Item.Properties().stacksTo(1));
    public static final Item KIDDUSH_CUP = item("kiddush_cup", KiddushCupItem::new, new Item.Properties().stacksTo(1));

    // Foods
    public static final Item MATZAH = food("matzah", 4, 0.5f);
    public static final Item CHALLAH = food("challah", 6, 0.7f);
    public static final Item CHEESE = food("cheese", 4, 0.5f);
    public static final Item CHEESECAKE = food("cheesecake", 7, 0.6f);
    public static final Item SUFGANIYAH = food("sufganiyah", 6, 0.5f);
    public static final Item HAMANTASCHEN = food("hamantaschen", 5, 0.5f);
    public static final Item APPLE_AND_HONEY = food("apple_and_honey", 6, 0.8f);

    private static Block block(String name, Function<BlockBehaviour.Properties, Block> f) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, JewishSurvival.id(name));
        return Registry.register(BuiltInRegistries.BLOCK, key, f.apply(BlockBehaviour.Properties.of().setId(key)));
    }

    private static Item blockItem(String name, Block block) {
        return item(name, p -> new BlockItem(block, p), new Item.Properties().useBlockDescriptionPrefix());
    }

    private static Item food(String name, int nutrition, float sat) {
        return item(name, Item::new, new Item.Properties().food(
                new FoodProperties.Builder().nutrition(nutrition).saturationModifier(sat).build()));
    }

    private static Item item(String name, Function<Item.Properties, Item> f, Item.Properties props) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, JewishSurvival.id(name));
        Item item = Registry.register(BuiltInRegistries.ITEM, key, f.apply(props.setId(key)));
        ALL.add(item);
        return item;
    }

    public static void register() {
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, JewishSurvival.id("main"), FabricItemGroup.builder()
                .title(Component.translatable("itemGroup.jewishsurvival"))
                .icon(() -> new ItemStack(MENORAH_ITEM))
                .displayItems((params, out) -> ALL.forEach(out::accept))
                .build());
    }
}
