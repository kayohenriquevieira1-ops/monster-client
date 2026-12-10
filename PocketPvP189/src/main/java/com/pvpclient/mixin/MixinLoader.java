package com.pvpclient.mixin;

import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;
import org.spongepowered.asm.launch.MixinBootstrap;
import org.spongepowered.asm.mixin.MixinEnvironment;
import org.spongepowered.asm.mixin.Mixins;

import java.util.Map;

/**
 * FML core-plugin entry point. It runs early enough to register the
 * client mixin configuration before Minecraft classes are transformed.
 */
@IFMLLoadingPlugin.Name("PocketPvPMixinLoader")
@IFMLLoadingPlugin.MCVersion("1.8.9")
@IFMLLoadingPlugin.TransformerExclusions({"com.pvpclient.mixin"})
public final class MixinLoader implements IFMLLoadingPlugin {
    public MixinLoader() {
        System.out.println("[POCKETPVP-MIXIN] Inicializando Mixin 0.7.11...");
        MixinBootstrap.init();
        Mixins.addConfiguration("mixins.monsterclient.json");
        MixinEnvironment.getDefaultEnvironment().setSide(MixinEnvironment.Side.CLIENT);
        System.out.println("[POCKETPVP-MIXIN] Configuração mixins.monsterclient.json registrada.");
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
