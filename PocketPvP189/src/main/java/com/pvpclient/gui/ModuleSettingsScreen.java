package com.pvpclient.gui;

import com.monsterclient.ui.ClickGuiScreen;
import com.monsterclient.ui.NeonButton;
import com.monsterclient.ui.RenderUtils;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import java.io.IOException;
import java.util.*;

public class ModuleSettingsScreen extends GuiScreen {
    private static final Map<String, Map<String, Integer>> VALUES = new HashMap<String, Map<String, Integer>>();
    private final String module;
    private final List<Setting> settings = new ArrayList<Setting>();
    private int panelX, panelY, panelW = 250, panelH;

    private static final class Setting {
        final String name;
        final String[] choices;
        final int min, max;
        final boolean slider;
        Setting(String n, String... c) { name=n; choices=c; min=0; max=c.length-1; slider=false; }
        Setting(String n, int lo, int hi) { name=n; choices=null; min=lo; max=hi; slider=true; }
    }

    public ModuleSettingsScreen(String module) { this.module = module; buildSettings(); }
    private Map<String,Integer> values() {
        Map<String,Integer> m=VALUES.get(module);
        if(m==null){m=new HashMap<String,Integer>();VALUES.put(module,m);}
        return m;
    }
    private int value(Setting s) { Integer v=values().get(s.name); return v==null?0:v; }
    private void buildSettings() {
        settings.clear();
        if (isHud(module)) {
            settings.add(new Setting("Cor do Texto","Roxo Neon","Branco","Ciano","Vermelho"));
            settings.add(new Setting("Modo Chroma","OFF","ON"));
            settings.add(new Setting("Fundo","ON","OFF"));
            settings.add(new Setting("Escala",5,20));
        } else if ("1.7 Animations".equals(module)) {
            settings.add(new Setting("BlockHit 1.7","ON","OFF"));
            settings.add(new Setting("Comer/Beber 1.7","ON","OFF"));
            settings.add(new Setting("Arco/Vara 1.7","ON","OFF"));
        } else if ("Time Changer".equals(module)) {
            settings.add(new Setting("Horário","Dia (1000)","Pôr do Sol (12500)","Noite (18000)"));
        } else if ("Hit Color".equals(module)) {
            settings.add(new Setting("Cor do Dano","Roxo Neon","Vermelho","Azul","Verde","Chroma"));
            settings.add(new Setting("Opacidade",1,10));
        } else if ("Custom Crosshair".equals(module)) {
            settings.add(new Setting("Estilo","Cruz","Ponto","Círculo"));
            settings.add(new Setting("Tamanho",2,20));
            settings.add(new Setting("Espessura",1,8));
            settings.add(new Setting("Cor","Roxo Neon","Branco","Vermelho","Ciano"));
        } else if ("Zoom".equals(module)) {
            settings.add(new Setting("Nível de Zoom","2x","4x","6x"));
            settings.add(new Setting("Câmera Suave","ON","OFF"));
        } else if ("Clean Chat".equals(module)) {
            settings.add(new Setting("Remover Fundo","ON","OFF"));
            settings.add(new Setting("Agrupar Mensagens","ON","OFF"));
        }
        panelH = 74 + settings.size()*27 + 34;
    }
    private boolean isHud(String n) {
        return "FPS".equals(n)||"Ping".equals(n)||"CPS".equals(n)||"Keys".equals(n)||
            "Keystrokes".equals(n)||"Combo Counter".equals(n)||"Reach Display".equals(n);
    }
    @Override public void initGui() {
        buttonList.clear();
        panelW=Math.min(280,Math.max(230,width-16));
        panelH=Math.min(height-16,74+settings.size()*27+34);
        panelX=(width-panelW)/2; panelY=(height-panelH)/2;
        int y=panelY+48;
        for(int i=0;i<settings.size();i++) {
            Setting s=settings.get(i);
            if(s.slider) {
                buttonList.add(new NeonButton(i*2+1,panelX+12,y,34,20,"-"));
                buttonList.add(new NeonButton(i*2+2,panelX+panelW-46,y,34,20,"+"));
            } else {
                buttonList.add(new NeonButton(i+100,panelX+12,y,panelW-24,20,label(s)));
            }
            y+=27;
        }
        buttonList.add(new NeonButton(900,panelX+12,panelY+panelH-29,panelW-24,20,"Voltar"));
    }
    private String label(Setting s) {
        return s.name+": "+(s.choices==null?String.valueOf(value(s)):s.choices[Math.max(0,Math.min(value(s),s.choices.length-1))]);
    }
    @Override protected void actionPerformed(GuiButton b) {
        if(b.id==900){mc.displayGuiScreen(new ClickGuiScreen());return;}
        for(int i=0;i<settings.size();i++) {
            Setting s=settings.get(i); int v=value(s);
            if(s.slider && (b.id==i*2+1||b.id==i*2+2)) {
                values().put(s.name,Math.max(s.min,Math.min(s.max,v+(b.id==i*2+1?-1:1))));
                initGui(); return;
            }
            if(!s.slider&&b.id==i+100) {
                values().put(s.name,(v+1)%(s.choices==null?1:s.choices.length));
                initGui(); return;
            }
        }
    }
    @Override public void drawScreen(int mx,int my,float partial) {
        drawDefaultBackground();
        RenderUtils.panel(panelX,panelY,panelW,panelH);
        drawCenteredString(fontRendererObj,"CONFIGURAR MODULO",width/2,panelY+10,0xFFB85CFF);
        drawCenteredString(fontRendererObj,module,width/2,panelY+26,0xFFFFFFFF);
        for(int i=0;i<settings.size();i++) {
            Setting s=settings.get(i);
            if(s.slider) {
                String valueText=s.name+": "+(s.name.equals("Escala")?String.format(Locale.US,"%.1fx",value(s)/10.0F):String.valueOf(value(s)));
                drawString(fontRendererObj,valueText,panelX+54,panelY+54+i*27,0xFFE6D8F2);
            }
        }
        if(settings.isEmpty()) drawCenteredString(fontRendererObj,"Sem opções adicionais",width/2,panelY+53,0xFFB8A9C6);
        super.drawScreen(mx,my,partial);
    }
    @Override protected void keyTyped(char c,int key)throws IOException {
        if(key==1)mc.displayGuiScreen(new ClickGuiScreen());else super.keyTyped(c,key);
    }
    @Override public boolean doesGuiPauseGame(){return false;}
}