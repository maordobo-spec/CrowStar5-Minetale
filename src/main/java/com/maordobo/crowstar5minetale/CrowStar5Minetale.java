package com.maordobo.crowstar5minetale;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;
import org.slf4j.Logger;

@Mod(CrowStar5Minetale.MODID)
public class CrowStar5Minetale {
    public static final String MODID = "crowstar5_minetale";
    public static final Logger LOGGER = LogUtils.getLogger();

    public CrowStar5Minetale(IEventBus modEventBus, ModContainer modContainer) {
        UnifiedContent.register(modEventBus);
    }
}
