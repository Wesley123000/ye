package com.hayata.ultraman.init;

import com.hayata.ultraman.UltramanMod;
import com.hayata.ultraman.item.BetaCapsuleItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, UltramanMod.MODID);

    public static final RegistryObject<Item> BETA_CAPSULE = ITEMS.register("beta_capsule",
            () -> new BetaCapsuleItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
}
