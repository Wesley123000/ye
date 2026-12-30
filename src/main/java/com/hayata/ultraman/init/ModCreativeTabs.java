package com.hayata.ultraman.init;

import com.hayata.ultraman.UltramanMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, UltramanMod.MODID);

    public static final RegistryObject<CreativeModeTab> HAYATA_TAB = CREATIVE_MODE_TABS.register("hayata_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.hayata"))
                    .icon(() -> new ItemStack(ModItems.BETA_CAPSULE.get()))
                    .displayItems((params, output) -> output.accept(ModItems.BETA_CAPSULE.get()))
                    .build());
}
