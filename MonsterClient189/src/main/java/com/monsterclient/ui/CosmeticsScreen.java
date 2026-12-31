package com.monsterclient.ui;
import com.monsterclient.cosmetics.CosmeticManager;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import java.io.IOException;
public final class CosmeticsScreen extends GuiScreen {
 public void initGui(){buttonList.clear();int x=width/2;buttonList.add(new NeonButton(0,x-85,height-55,170,22,"ATUALIZAR CACHE"));buttonList.add(new NeonButton(1,x-85,height-28,170,22,"VOLTAR"));}
 public void drawScreen(int x,int y,float pt){drawDefaultBackground();RenderUtils.panel(width/2-140,35,280,height-100);drawCenteredString(fontRendererObj,"COSMETICOS 3D",width/2,50,0xFFEAD8FF);drawCenteredString(fontRendererObj,"Capas  |  Asas  |  Bandanas  |  Halos",width/2,75,0xFFB98BD8);drawCenteredString(fontRendererObj,"Chifres  |  Orelhas",width/2,90,0xFFB98BD8);String n=mc.getSession()==null?"Player":mc.getSession().getUsername();drawCenteredString(fontRendererObj,n,width/2,height/2,0xFFFFFFFF);drawCenteredString(fontRendererObj,"Cosmeticos carregam quando a API retornar dados",width/2,height/2+15,0xFF9A8AA8);super.drawScreen(x,y,pt);}
 protected void actionPerformed(GuiButton b)throws IOException{if(b.id==0)CosmeticManager.clearCache();else if(b.id==1)mc.displayGuiScreen(new ClickGuiScreen());}
 public boolean doesGuiPauseGame(){return false;}
}