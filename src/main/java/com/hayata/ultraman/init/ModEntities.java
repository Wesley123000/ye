package com.hayata.ultraman.init;

import com.hayata.ultraman.UltramanMod;
import com.hayata.ultraman.entity.CatchRingEntity;
import com.hayata.ultraman.entity.UltraBarrierEntity;
import com.hayata.ultraman.entity.UltraSlashEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, UltramanMod.MODID);

    public static final RegistryObject<EntityType<UltraSlashEntity>> ULTRA_SLASH =
            ENTITY_TYPES.register("ultra_slash", () ->
                    EntityType.Builder.<UltraSlashEntity>of(UltraSlashEntity::new, MobCategory.MISC)
                            .sized(1.1F, 0.35F)
                            .clientTrackingRange(64)
                            .updateInterval(2)
                            .build("ultra_slash"));

    public static final RegistryObject<EntityType<CatchRingEntity>> CATCH_RING =
            ENTITY_TYPES.register("catch_ring", () ->
                    EntityType.Builder.<CatchRingEntity>of(CatchRingEntity::new, MobCategory.MISC)
                            .sized(1.3F, 0.5F)
                            .clientTrackingRange(64)
                            .updateInterval(2)
                            .build("catch_ring"));

    public static final RegistryObject<EntityType<UltraBarrierEntity>> ULTRA_BARRIER =
            ENTITY_TYPES.register("ultra_barrier", () ->
                    EntityType.Builder.<UltraBarrierEntity>of(UltraBarrierEntity::new, MobCategory.MISC)
                            .sized(3.2F, 3.0F)
                            .clientTrackingRange(64)
                            .updateInterval(5)
                            .build("ultra_barrier"));
}
