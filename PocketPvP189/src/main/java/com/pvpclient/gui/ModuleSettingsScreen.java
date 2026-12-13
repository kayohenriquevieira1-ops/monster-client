package com.pvpclient.gui;

import com.monsterclient.ui.ClickGuiScreen;
import com.pvpclient.core.ClientConfig;
import com.monsterclient.ui.NeonButton;
import com.monsterclient.ui.RenderUtils;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.lwjgl.input.Mouse;
import org.lwjgl.input.Keyboard;

public class ModuleSettingsScreen extends GuiScreen {
    private final String module;
    private final GuiScreen parent;
    private final List<Setting> settings = new ArrayList<Setting>();
    private int panelX, panelY, panelW = 280, panelH, scroll;
    private boolean waitingForKey;
    private static final class Setting {
        final String name; final String[] choices; final int min,max; final boolean slider;
        Setting(String n,String... c){name=n;choices=c;min=0;max=c.length-1;slider=false;}
        Setting(String n,int lo,int hi){name=n;choices=null;min=lo;max=hi;slider=true;}
    }
    public ModuleSettingsScreen(String module){this(module,new ClickGuiScreen());}
    public ModuleSettingsScreen(String module,GuiScreen parent){this.module=module;this.parent=parent==null?new ClickGuiScreen():parent;buildSettings();}
    private int value(Setting s){
        int d=0;
        if("Horário".equals(s.name))d=2;
        else if("Nível de Zoom".equals(s.name))d=1;
        else if("Tamanho".equals(s.name))d=8;
        else if("Espessura".equals(s.name))d=2;
        else if("Forca".equals(s.name))d=8;
        else if("Escala".equals(s.name))d=1;
        else if("Distância de Renderização".equals(s.name))d=8;
        else if("Partículas".equals(s.name))d=2;
        else if("Sombras de Entidades".equals(s.name))d=1;
        else if("VBO".equals(s.name))d=0;
        return ClientConfig.getSetting(module,s.name,d);
    }
    private void buildSettings(){
        settings.clear();
        if("Time Changer".equals(module))settings.add(new Setting("Horário","Dia (1000)","Pôr do Sol (12500)","Noite (18000)"));
        else if("Custom Crosshair".equals(module)){settings.add(new Setting("Estilo","Cruz","Ponto","Círculo"));settings.add(new Setting("Tamanho",2,20));settings.add(new Setting("Espessura",1,8));settings.add(new Setting("Cor","Roxo Neon","Branco","Vermelho","Ciano"));}
        else if("Zoom".equals(module)){settings.add(new Setting("Nível de Zoom","2x","4x","6x"));settings.add(new Setting("Câmera Suave","ON","OFF"));}
        else if("Hit Color".equals(module)){settings.add(new Setting("Cor","Vermelho","Laranja","Roxo","Ciano","Verde","Branco"));}
        else if("1.7 Animations".equals(module)){settings.add(new Setting("blockHit","ON","OFF"));settings.add(new Setting("eatAndDrink","ON","OFF"));settings.add(new Setting("bow","ON","OFF"));settings.add(new Setting("redArmor","ON","OFF"));settings.add(new Setting("thirdPersonBlock","ON","OFF"));settings.add(new Setting("smoothSneak","ON","OFF"));settings.add(new Setting("Estilo","1.7 Classico","1.7 Suave"));settings.add(new Setting("Forca",1,10));}
        else if("Keys".equals(module)){settings.add(new Setting("Mostrar Título","ON","OFF"));settings.add(new Setting("Mostrar SPACE","ON","OFF"));settings.add(new Setting("Estilo","Neon","Minimal","Clássico"));settings.add(new Setting("Escala","Pequena","Normal","Grande"));}
        else if("CPS".equals(module)){settings.add(new Setting("Exibir Esquerdo","ON","OFF"));settings.add(new Setting("Exibir Direito","ON","OFF"));settings.add(new Setting("Mostrar Fundo","ON","OFF"));settings.add(new Setting("Formato","Completo","Compacto"));settings.add(new Setting("Escala","Pequena","Normal","Grande"));}
        else if("FPS Boost".equals(module)){settings.add(new Setting("Distância de Renderização",2,16));settings.add(new Setting("Partículas","Todas","Reduzidas","Mínimas"));settings.add(new Setting("Nuvens","Desligadas","Rápidas","Detalhadas"));settings.add(new Setting("Iluminação Suave","Desligada","Mínima","Máxima"));settings.add(new Setting("Sombras de Entidades","ON","OFF"));settings.add(new Setting("VBO","ON","OFF"));settings.add(new Setting("Mipmaps",0,4));}
        panelH=116+settings.size()*31+42;
    }
    private void returnToParent(){mc.displayGuiScreen(parent);}
    @Override public void initGui(){
        buttonList.clear();panelW=Math.min(340,Math.max(250,width-16));panelH=Math.min(height-16,116+settings.size()*31+42);
        panelX=(width-panelW)/2;panelY=(height-panelH)/2;
        int maxScroll=Math.max(0,settings.size()*31-(panelH-112));scroll=Math.max(0,Math.min(scroll,maxScroll));
        for(int i=0;i<settings.size();i++){int y=panelY+63+i*31-scroll;if(y<panelY+54||y>panelY+panelH-57)continue;Setting s=settings.get(i);if(s.slider){buttonList.add(new NeonButton(i*2+1,panelX+14,y,34,22,"-"));buttonList.add(new NeonButton(i*2+2,panelX+panelW-48,y,34,22,"+"));}else buttonList.add(new NeonButton(i+100,panelX+14,y,panelW-28,22,label(s)));}
        buttonList.add(new NeonButton(800,panelX+14,panelY+panelH-58,panelW-28,22,keyLabel()));
        buttonList.add(new NeonButton(900,panelX+14,panelY+panelH-31,panelW-28,22,"VOLTAR PARA MODULOS"));
    }
    private String keyLabel(){int key=ClientConfig.getModuleKey(module);return waitingForKey?"PRESSIONE UMA TECLA...":("Freelook".equals(module)||"Zoom".equals(module)?"TECLA (SEGURAR): ":"ATALHO: ")+(key==0?"NENHUM":Keyboard.getKeyName(key));}
    private String label(Setting s){int v=value(s);String name=s.name; if("blockHit".equals(name))name="Bater defendendo";else if("eatAndDrink".equals(name))name="Swing ao comer/beber";else if("bow".equals(name))name="Swing ao puxar arco";else if("redArmor".equals(name))name="Armadura vermelha";else if("thirdPersonBlock".equals(name))name="Bloqueio em 3ª pessoa";else if("smoothSneak".equals(name))name="Agachar suave";return name+": "+(s.choices==null?String.valueOf(v):s.choices[Math.max(0,Math.min(v,s.choices.length-1))]);}
    @Override protected void actionPerformed(GuiButton b){
        if(b.id==900){returnToParent();return;}
        if(b.id==800){waitingForKey=true;initGui();return;}
        for(int i=0;i<settings.size();i++){Setting s=settings.get(i);int v=value(s);
            if(s.slider&&(b.id==i*2+1||b.id==i*2+2)){ClientConfig.setSetting(module,s.name,Math.max(s.min,Math.min(s.max,v+(b.id==i*2+1?-1:1))));initGui();return;}
            if(!s.slider&&b.id==i+100){ClientConfig.setSetting(module,s.name,(v+1)%s.choices.length);initGui();return;}
        }
    }
    @Override public void drawScreen(int mx,int my,float partial){
        drawDefaultBackground();RenderUtils.roundedRect(panelX-3,panelY-3,panelW+6,panelH+6,9,0x55200035);RenderUtils.panel(panelX,panelY,panelW,panelH);
        drawString(fontRendererObj,com.pvpclient.Brand.TITLE + "  /  CONFIGURACAO",panelX+14,panelY+13,0xFFB85CFF);
        drawString(fontRendererObj,module,panelX+14,panelY+31,0xFFFFFFFF);drawString(fontRendererObj,waitingForKey?"Pressione a tecla desejada":"As alteracoes sao salvas automaticamente",panelX+14,panelY+45,0xFF91899C);
        for(int i=0;i<settings.size();i++){Setting s=settings.get(i);if(s.slider)drawCenteredString(fontRendererObj,s.name+": "+value(s),width/2,panelY+68+i*31-scroll,0xFFE6D8F2);}
        if(settings.isEmpty()) {
            drawCenteredString(fontRendererObj,"Este modulo nao possui ajustes extras",width/2,panelY+78,0xFFB8A9C6);
            drawCenteredString(fontRendererObj,"Voce ainda pode definir um atalho abaixo.",width/2,panelY+92,0xFF91899C);
        }
        if ("Freelook".equals(module)) drawCenteredString(fontRendererObj,"Segure a tecla escolhida para mover somente a camera.",width/2,panelY+106,0xFFB96CFF);
        super.drawScreen(mx,my,partial);
    }
    @Override public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel=Mouse.getEventDWheel();
        if(wheel!=0&&Mouse.getX()>=panelX&&Mouse.getX()<=panelX+panelW){
            scroll=Math.max(0,scroll+(wheel>0?-31:31));initGui();
        }
    }
    @Override protected void keyTyped(char c,int key)throws IOException{if(waitingForKey){ClientConfig.setModuleKey(module,key==1?0:key);waitingForKey=false;initGui();return;}if(key==1)returnToParent();else super.keyTyped(c,key);}
    @Override public boolean doesGuiPauseGame(){return false;}
}