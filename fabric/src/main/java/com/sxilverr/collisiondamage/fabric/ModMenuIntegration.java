package com.sxilverr.collisiondamage.fabric;

import com.sxilverr.collisiondamage.config.CollisionDamageConfig;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import me.shedaniel.autoconfig.AutoConfigClient;

public final class ModMenuIntegration implements ModMenuApi {

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> AutoConfigClient.getConfigScreen(CollisionDamageConfig.class, parent).get();
    }
}
