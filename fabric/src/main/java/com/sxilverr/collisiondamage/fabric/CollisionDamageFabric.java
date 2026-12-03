package com.sxilverr.collisiondamage.fabric;

import com.sxilverr.collisiondamage.CollisionDamage;
import com.sxilverr.collisiondamage.config.CollisionDamageConfig;
import com.sxilverr.collisiondamage.config.Config;
import com.sxilverr.collisiondamage.handler.CollisionDamageHelper;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public final class CollisionDamageFabric implements ModInitializer {

    static final CustomPacketPayload.Type<Impact> TYPE = new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(CollisionDamage.MODID, "collision_s"));

    record Impact(double accel) implements CustomPacketPayload {

        static final StreamCodec<RegistryFriendlyByteBuf, Impact> CODEC = StreamCodec.composite(ByteBufCodecs.DOUBLE, Impact::accel, Impact::new);

        @Override
        public Type<Impact> type() {
            return TYPE;
        }
    }

    @Override
    public void onInitialize() {
        CollisionDamageConfig.register();
        PayloadTypeRegistry.serverboundPlay().register(TYPE, Impact.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(TYPE, (payload, context) ->
                context.server().execute(() -> CollisionDamageHelper.onPlayerImpact(context.player(), payload.accel())));
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            CollisionDamageConfig.sync();
            if (!Config.globalCollisionDamage) return;
            for (ServerLevel level : server.getAllLevels()) {
                for (Entity entity : level.getAllEntities()) {
                    if (entity instanceof LivingEntity living) CollisionDamageHelper.tickMob(living);
                }
            }
        });
    }
}
