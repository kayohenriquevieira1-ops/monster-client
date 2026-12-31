package com.monsterclient.core;

import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;
import org.spongepowered.asm.launch.MixinBootstrap;
import org.spongepowered.asm.mixin.Mixins;

import java.util.Map;

/**
 * Forge 1.8.9 core plugin that bootstraps SpongePowered Mixin before
 * Minecraft client classes are transformed.
 */
@IFMLLoadingPlugin.Name("MonsterClientCore")
@IFMLLoadingPlugin.MCVersion("1.8.9")
@IFMLLoadingPlugin.TransformerExclusions({"com.monsterclient.core"})
public final class MonsterCoreMod implements IFMLLoadingPlugin {
    public MonsterCoreMod() {
        System.out.println("[MONSTERCLIENT-MIXIN] Inicializando Mixin...");
        MixinBootstrap.init();
        Mixins.addConfiguration("mixins.monsterclient.json");
        System.out.println("[MONSTERCLIENT-MIXIN] Configuração mixins.monsterclient.json registrada.");
    }

    @Override
    public String[] getASMTransformerClass() {
        return new String[0];
    }

    @Override
    public String getModContainerClass() {
        return null;
    }

    @Override
    public String getSetupClass() {
        return null;
    }

    @Override
    public void injectData(Map<String, Object> data) {
    }

    @Override
    public String getAccessTransformerClass() {
        return null;
    }
}
