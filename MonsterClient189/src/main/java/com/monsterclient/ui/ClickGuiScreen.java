package com.monsterclient.ui;

import com.monsterclient.client.core.ClientConfig;
import com.monsterclient.client.core.ModuleCatalog;
import com.monsterclient.client.core.ServerProfileManager;
import com.monsterclient.client.gui.HudEditor;
import com.monsterclient.client.gui.ModuleSettingsScreen;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Module list made for touch: large targets, one tap to switch, drag to scroll.
 * Everything acts on release, so scrolling never switches a module by accident.
 */
public class ClickGuiScreen extends GuiScreen {
    private static final String[] TABS = {ModuleCatalog.ALL, ModuleCatalog.HUD, ModuleCatalog.PVP,
            ModuleCatalog.MOVEMENT, ModuleCatalog.PLAYER, ModuleCatalog.VISUAL, ModuleCatalog.OPTIMIZATION};
    private static final String[] TAB_NAMES = {"Todos", "HUD", "PvP", "Movimento", "Player", "Visual", "Desempenho"};
    private static final ResourceLocation GEAR = new ResourceLocation("monsterclient", "textures/menu/icons/gear.png");
    private static final ResourceLocation CLOSE = new ResourceLocation("monsterclient", "textures/menu/icons/close.png");
    private static final int HEADER = 30, CARD_H = 36, GAP = 5, MIN_CARD = 180;

    private final List<String> modules = new ArrayList<String>();
    private String category = ModuleCatalog.ALL;
    private GuiTextField search;
    private int px, py, pw, ph, side, tabH, cx, cw, top, bottom, columns, cardW, scroll;
    private boolean pressed, dragging;
    private int pressX, pressY, pressScroll;

    @Override public void initGui() {
        modules.clear();
        modules.addAll(ModuleCatalog.ordered(ClientConfig.enabled.keySet()));
        pw = Math.min(560, width - 12);
        ph = Math.min(340, height - 10);
        px = (width - pw) / 2;
        py = (height - ph) / 2;
        side = pw < 360 ? 70 : 88;
        tabH = Math.min(30, (ph - HEADER - 68) / TABS.length);
        cx = px + side + 6;
        cw = pw - side - 12;
        top = py + HEADER + 4;
        bottom = py + ph - 6;
        columns = Math.max(1, Math.min(3, (cw + GAP) / (MIN_CARD + GAP)));
        cardW = (cw - (columns - 1) * GAP) / columns;
        String old = search == null ? "" : search.getText();
        search = new GuiTextField(990, fontRendererObj, px + pw - 148, py + 11, 108, 10);
        search.setMaxStringLength(24);
        search.setEnableBackgroundDrawing(false);
        search.setText(old);
        clampScroll();
    }

    private List<String> visibleModules() {
        List<String> result = new ArrayList<String>();
        String query = search.getText().trim().toLowerCase(Locale.ROOT);
        for (String name : modules) {
            if (!ModuleCatalog.ALL.equals(category) && !ModuleCatalog.categoryOf(name).equals(category)) continue;
            if (name.toLowerCase(Locale.ROOT).contains(query)) result.add(name);
        }
        return result;
    }

    private void clampScroll() {
        int rows = (visibleModules().size() + columns - 1) / columns;
        int max = Math.max(0, rows * (CARD_H + GAP) - GAP - (bottom - top));
        scroll = Math.max(0, Math.min(scroll, max));
    }

    public static String description(String n) {
        if (n.equals("Hit Counter")) return "Total de acertos";
        if (n.equals("Session Info")) return "Tempo de jogo e servidor";
        if (n.equals("Stopwatch")) return "Cronômetro com tecla";
        if (n.equals("Speed")) return "Blocos por segundo";
        if (n.equals("Motion")) return "Movimento em X, Y e Z";
        if (n.equals("Jump Counter")) return "Pulos da sessão";
        if (n.equals("Hit Delay")) return "Tempo entre acertos";
        if (n.equals("Damage Indicator")) return "Dano do último acerto";
        if (n.equals("Target Info")) return "Nome, vida e distância";
        if (n.equals("Attack Stats")) return "Ataques, acertos e combo";
        if (n.equals("ToggleSneak")) return "Agachar com um toque";
        if (n.equals("AutoGG")) return "Envia gg no fim da partida";
        if (n.equals("AutoRespawn")) return "Renasce sozinho";
        if (n.equals("WeatherChanger")) return "Clima visual";
        if (n.equals("Camera")) return "Distância da câmera em F5";
        if (n.equals("Hit Particles")) return "Mais partículas ao acertar";
        if (n.equals("FPS")) return "Quadros por segundo";
        if (n.equals("Ping")) return "Latência no servidor";
        if (n.equals("CPS")) return "Cliques por segundo";
        if (n.equals("Keys")) return "WASD, mouse e espaço";
        if (n.equals("Coords")) return "Sua posição XYZ";
        if (n.equals("Biome")) return "Bioma atual";
        if (n.equals("Direction")) return "Para onde você olha";
        if (n.equals("Armor")) return "Armadura e durabilidade";
        if (n.equals("Potions")) return "Efeitos e tempo restante";
        if (n.equals("Scoreboard")) return "Placar do servidor";
        if (n.equals("Clean Chat")) return "Oculta mensagens repetidas";
        if (n.equals("ToggleSprint")) return "Corrida automática";
        if (n.equals("Freelook")) return "Olhar sem mudar a mira";
        if (n.equals("Zoom")) return "Aproxima a visão";
        if (n.equals("1.7 Animations")) return "Animações antigas";
        if (n.equals("Combo Counter")) return "Acertos seguidos";
        if (n.equals("Reach Display")) return "Distância do último acerto";
        if (n.equals("Item Lock")) return "Não deixa dropar itens";
        if (n.equals("Fullbright")) return "Iluminação máxima";
        if (n.equals("Custom Crosshair")) return "Mira personalizada";
        if (n.equals("Time Changer")) return "Horário visual do mundo";
        if (n.equals("Hit Color")) return "Cor do dano";
        if (n.equals("No Camera Shake")) return "Sem tremida ao levar dano";
        if (n.equals("Client Badge")) return "M roxo no seu nick";
        if (n.equals("No Pumpkin")) return "Tira a abóbora da tela";
        if (n.equals("FPS Boost")) return "Ajustes de desempenho";
        if (n.equals("Render Boost")) return "Desenha menos para ganhar FPS";
        if (n.equals("Entity Culling")) return "Esconde mobs distantes";
        if (n.equals("Reduzir Partículas")) return "Menos partículas";
        if (n.equals("Otimizar Nuvens")) return "Desliga as nuvens";
        if (n.equals("Otimizar Sombras")) return "Desliga sombras de entidades";
        return "";
    }

    private static boolean over(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override public void drawScreen(int mx, int my, float partial) {
        drawRect(0, 0, width, height, 0x66000000);
        RenderUtils.roundedRect(px, py, pw, ph, 9, 0xF20C0912);
        MenuFont.draw("MONSTER", px + 10, py + 8, 12, 0xFFFFFFFF);
        MenuFont.draw("CLIENT", px + 10 + MenuFont.width("MONSTER ", 12), py + 8, 12, 0xFFA855F7);
        int active = 0;
        for (String n : modules) if (ClientConfig.isEnabled(n)) active++;
        float after = px + 20 + MenuFont.width("MONSTER CLIENT", 12);
        if (after + 60 < px + pw - 154) MenuFont.draw(active + " ativos", after, py + 11, 8, 0xFF8F869E);

        RenderUtils.roundedRect(px + pw - 154, py + 5, 118, 20, 6, 0xFF1A1524);
        if (search.getText().isEmpty() && !search.isFocused()) {
            MenuFont.draw("Buscar...", px + pw - 147, py + 9, 8, 0xFF756D84);
        } else {
            search.drawTextBox();
        }
        RenderUtils.roundedRect(px + pw - 30, py + 5, 24, 20, 6, over(mx, my, px + pw - 30, py + 5, 24, 20) ? 0xFF7E22CE : 0xFF1A1524);
        MenuRender.texture(CLOSE, px + pw - 23, py + 10, 10, 10, 0, 0, 1, 1, 0xFFFFFFFF);

        for (int i = 0; i < TABS.length; i++) {
            int y = top + i * tabH;
            boolean selected = TABS[i].equals(category);
            RenderUtils.roundedRect(px + 6, y, side - 6, tabH - 3, 6, selected ? 0xFF7E22CE : 0xFF15111E);
            MenuFont.draw(MenuFont.trim(TAB_NAMES[i], 8.5F, side - 16), px + 12, y + (tabH - 3 - 11) / 2.0F,
                    8.5F, selected ? 0xFFFFFFFF : 0xFFB4ACC2);
        }
        RenderUtils.roundedRect(px + 6, py + ph - 56, side - 6, 23, 6, 0xFF2A1B40);
        String aim = "Editar mira";
        MenuFont.draw(aim, px + 3 + (side - MenuFont.width(aim, 8.5F)) / 2.0F, py + ph - 50, 8.5F, 0xFFE9D5FF);
        RenderUtils.roundedRect(px + 6, py + ph - 30, side - 6, 24, 6, 0xFF2A1B40);
        String edit = "Editar HUD";
        MenuFont.draw(edit, px + 3 + (side - MenuFont.width(edit, 8.5F)) / 2.0F, py + ph - 24, 8.5F, 0xFFE9D5FF);

        int scale = new ScaledResolution(mc).getScaleFactor();
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(cx * scale, mc.displayHeight - bottom * scale, cw * scale, (bottom - top) * scale);
        List<String> shown = visibleModules();
        for (int i = 0; i < shown.size(); i++) {
            int x = cx + (i % columns) * (cardW + GAP);
            int y = top + (i / columns) * (CARD_H + GAP) - scroll;
            if (y + CARD_H > top && y < bottom) card(shown.get(i), x, y);
        }
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
        if (shown.isEmpty()) MenuFont.draw("Nenhum módulo encontrado", cx + 8, top + 8, 9, 0xFF8F869E);
    }

    private void card(String name, int x, int y) {
        boolean allowed = ServerProfileManager.isModuleAllowed(mc, name);
        boolean on = ClientConfig.isEnabled(name);
        RenderUtils.roundedRect(x, y, cardW, CARD_H, 7, on ? 0xFF22152F : 0xFF15111E);
        if (on) RenderUtils.roundedRect(x, y + 7, 3, CARD_H - 14, 1.5F, 0xFFA855F7);
        float text = cardW - 70;
        MenuFont.draw(MenuFont.trim(name, 9, text), x + 9, y + 6, 9, allowed ? 0xFFF6F2FC : 0xFF77707F);
        MenuFont.draw(MenuFont.trim(allowed ? description(name) : "Bloqueado neste servidor", 7, text),
                x + 9, y + 21, 7, allowed ? 0xFF948BA5 : 0xFFE57373);
        int sx = x + cardW - 58;
        RenderUtils.roundedRect(sx, y + 12, 26, 12, 6, on ? 0xFF9333EA : 0xFF3A3448);
        RenderUtils.roundedRect(on ? sx + 15 : sx + 1, y + 13, 10, 10, 5, on ? 0xFFFFFFFF : 0xFFA59DB3);
        RenderUtils.roundedRect(x + cardW - 28, y + 6, 24, 24, 6, 0xFF2B2339);
        MenuRender.texture(GEAR, x + cardW - 22, y + 12, 12, 12, 0, 0, 1, 1, 0xFFE9D5FF);
    }

    private void openSettings(String module) {
        mc.displayGuiScreen("Custom Crosshair".equals(module)
                ? new com.monsterclient.client.gui.CrosshairEditor(this)
                : new ModuleSettingsScreen(module, this));
    }

    private void tap(int mx, int my) {
        if (over(mx, my, px + pw - 30, py + 5, 24, 20)) { mc.displayGuiScreen(null); return; }
        if (over(mx, my, px + 6, py + ph - 30, side - 6, 24)) { mc.displayGuiScreen(new HudEditor()); return; }
        if (over(mx, my, px + 6, py + ph - 56, side - 6, 23)) { mc.displayGuiScreen(new com.monsterclient.client.gui.CrosshairEditor(this)); return; }
        for (int i = 0; i < TABS.length; i++) {
            if (over(mx, my, px + 6, top + i * tabH, side - 6, tabH - 3)) { category = TABS[i]; scroll = 0; return; }
        }
        if (!over(mx, my, cx, top, cw, bottom - top)) return;
        List<String> shown = visibleModules();
        for (int i = 0; i < shown.size(); i++) {
            int x = cx + (i % columns) * (cardW + GAP);
            int y = top + (i / columns) * (CARD_H + GAP) - scroll;
            if (!over(mx, my, x, y, cardW, CARD_H)) continue;
            if (mx >= x + cardW - 30) openSettings(shown.get(i));
            else ClientConfig.toggle(shown.get(i));
            return;
        }
    }

    @Override protected void mouseClicked(int mx, int my, int button) throws IOException {
        boolean onSearch = over(mx, my, px + pw - 154, py + 5, 118, 20);
        search.setFocused(onSearch);
        if (onSearch) return;
        if (button == 1) {
            List<String> shown = visibleModules();
            for (int i = 0; i < shown.size(); i++) {
                int x = cx + (i % columns) * (cardW + GAP);
                int y = top + (i / columns) * (CARD_H + GAP) - scroll;
                if (over(mx, my, x, y, cardW, CARD_H) && my >= top && my < bottom) {
                    openSettings(shown.get(i));
                    return;
                }
            }
        }
        if (button != 0) return;
        pressed = true;
        dragging = false;
        pressX = mx;
        pressY = my;
        pressScroll = scroll;
    }

    @Override protected void mouseClickMove(int mx, int my, int button, long elapsed) {
        if (!pressed) return;
        if (Math.abs(my - pressY) > 5 || Math.abs(mx - pressX) > 8) dragging = true;
        if (dragging) { scroll = pressScroll + pressY - my; clampScroll(); }
    }

    @Override protected void mouseReleased(int mx, int my, int state) {
        if (state != 0 || !pressed) return;
        pressed = false;
        if (!dragging) tap(pressX, pressY);
    }

    @Override public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0) { scroll += wheel > 0 ? -(CARD_H + GAP) : CARD_H + GAP; clampScroll(); }
    }

    @Override protected void keyTyped(char c, int key) throws IOException {
        if (key == 1 || key == 54) mc.displayGuiScreen(null);
        else if (search.textboxKeyTyped(c, key)) { scroll = 0; }
    }

    @Override public boolean doesGuiPauseGame() { return false; }
}
