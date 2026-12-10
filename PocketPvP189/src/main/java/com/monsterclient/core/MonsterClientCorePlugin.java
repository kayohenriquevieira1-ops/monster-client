package com.monsterclient.core;
import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;
import org.spongepowered.asm.launch.MixinBootstrap;
import org.spongepowered.asm.mixin.Mixins;
import java.util.Map;
@IFMLLoadingPlugin.Name("MonsterClientPocketCore")
@IFMLLoadingPlugin.MCVersion("1.8.9")
@IFMLLoadingPlugin.TransformerExclusions({"com.monsterclient.core"})
public class MonsterClientCorePlugin implements IFMLLoadingPlugin {
 public MonsterClientCorePlugin(){MixinBootstrap.init();Mixins.addConfiguration("mixins.monsterclient.json");}
 public String[] getASMTransformerClass(){return new String[0];}
 public String getModContainerClass(){return null;}
 public String getSetupClass(){return null;}
 public void injectData(Map<String,Object> data){}
 public String getAccessTransformerClass(){return null;}
}