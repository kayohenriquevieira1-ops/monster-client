package com.monsterclient.ui;

import com.pvpclient.core.ClientConfig;
import com.pvpclient.core.ModuleCatalog;
import com.pvpclient.gui.HudEditor;
import com.pvpclient.gui.ModuleSettingsScreen;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.GuiButton;
import org.lwjgl.input.Mouse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ClickGuiScreen extends GuiScreen {
    private static final String[] TABS = {ModuleCatalog.ALL, ModuleCatalog.HUD, ModuleCatalog.PVP, ModuleCatalog.VISUAL, ModuleCatalog.OPTIMIZATION};
    private static final String[] TAB_HINTS = {"Tudo", "Informações na tela", "Combate e movimento", "Aparência e câmera", "Desempenho"};
    private final List<String> modules = new ArrayList<String>();
    private String category = "TODOS";
    private GuiTextField search;
    private int px, py, pw, ph, scroll;
    private int sideW, contentX, contentW, contentTop, contentBottom, cardWidth, columns;
    private final int cardHeight = 38;
    private boolean draggingScroll;
    private int dragStartY, dragStartScroll, snowTicks;

    @Override public void initGui() {
        modules.clear();
        modules.addAll(ModuleCatalog.ordered(ClientConfig.enabled.keySet()));
        pw = Math.min(600, Math.max(290, width - 24));
        ph = Math.min(410, Math.max(230, height - 24));
        px = (width - pw) / 2;
        py = (height - ph) / 2;
        sideW = Math.max(82, Math.min(104, pw / 5));
        contentX = px + sideW + 12;
        contentW = pw - sideW - 24;
        contentTop = py + 91;
        contentBottom = py + ph - 43;
        columns = contentW < 220 ? 1 : 2;
        cardWidth = columns == 1 ? contentW : Math.max(100, (contentW - 9) / 2);
        search = new GuiTextField(990, fontRendererObj, px + pw - 145, py + 17, 132, 19);
        search.setMaxStringLength(32);
        search.setEnableBackgroundDrawing(true);
        search.setFocused(false);
        buttonList.clear();
        buttonList.add(new NeonButton(900, contentX, py + ph - 31, 96, 21, "Editar HUD"));
        buttonList.add(new NeonButton(902, contentX + 102, py + ph - 31, 100, 21, "Cosmeticos"));
        buttonList.add(new NeonButton(901, px + pw - 92, py + ph - 31, 80, 21, "Fechar"));
        clampScroll();
    }

    private String moduleCategory(String n) {
        return ModuleCatalog.categoryOf(n);
    }

    private List<String> visibleModules() {
        List<String> result = new ArrayList<String>();
        String q = search == null ? "" : search.getText().trim().toLowerCase(Locale.ROOT);
        for (String n : modules) {
            if (!"TODOS".equals(category) && !moduleCategory(n).equals(category)) continue;
            if (!n.toLowerCase(Locale.ROOT).contains(q)) continue;
            result.add(n);
        }
        return result;
    }

    private void clampScroll() {
        int rows = (visibleModules().size() + columns - 1) / columns;
        int max = Math.max(0, rows * (cardHeight + 7) - Math.max(0, contentBottom - contentTop));
        scroll = Math.max(0, Math.min(scroll, max));
    }

    public static String description(String n) {
        if (n.equals("Time Changer")) return "Altera o horário visual do mundo local";
        if (n.equals("No Camera Shake")) return "Remove a tremida da câmera ao receber dano";
        if (n.equals("Reduzir Partículas") || n.equals("No Lag Particles")) return "Reduz efeitos de partículas para aliviar o render";
        if (n.equals("Otimizar Nuvens")) return "Desativa nuvens para reduzir trabalho gráfico";
        if (n.equals("Otimizar Sombras")) return "Desativa sombras de entidades";
        if (n.equals("Combo Counter")) return "Conta acertos registrados durante o combate";
        if (n.equals("Reach Display")) return "Exibe a distância do último alvo atacado";
        if (n.equals("Clean Chat")) return "Filtra mensagens repetidas no chat";
        if (n.equals("Armor")) return "Mostra os equipamentos de armadura";
        if (n.equals("Potions")) return "Mostra efeitos e duração das poções";
        if (n.equals("Scoreboard")) return "Exibe o placar do servidor";
        if (n.equals("Biome")) return "Mostra o bioma atual";
        if (n.equals("Direction")) return "Mostra a direção em que você está olhando";
        if (n.equals("Custom Crosshair")) return "Personalize sua mira";
        if (n.equals("Zoom")) return "Aproxime a visao durante a partida";
        if (n.equals("Keys")) return "Mostra suas teclas de movimento";
        if (n.equals("CPS")) return "Contador de cliques esquerdo e direito";
        if (n.equals("FPS")) return "Exibe os quadros por segundo";
        if (n.equals("Ping")) return "Mostra sua latencia no servidor";
        if (n.equals("Fullbright")) return "Aumenta a iluminacao do jogo";
        if (n.equals("ToggleSprint")) return "Mantem a corrida automaticamente";
        if (n.equals("ToggleSneak")) return "Alterna o modo furtivo";
        if (n.equals("FPS Boost")) return "Aplica ajustes de desempenho";
        if (n.equals("Entity Culling")) return "Reduz renderizacao de mobs distantes";
        if (n.equals("Freelook")) return "Mova a camera sem alterar sua mira";
        if (n.equals("1.7 Animations")) return "Animações antigas da espada, itens e corpo";
        if (n.equals("Hit Color")) return "Destaca entidades durante o dano";
        if (n.equals("Clean Chat")) return "Oculta mensagens repetidas em sequencia";
        if (n.equals("No Pumpkin")) return "Tira a abóbora da frente da tela";
        if (n.equals("Render Boost")) return "Desenha menos coisas pra ganhar FPS";
        if (n.equals("Item Lock")) return "Não deixa dropar itens importantes";
        return "Ative ou configure este recurso";
    }

    private void drawTrimmed(String text, int x, int y, int maxWidth, int color) {
        if (text == null) return;
        String shown = text;
        while (shown.length() > 3 && fontRendererObj.getStringWidth(shown) > maxWidth)
            shown = shown.substring(0, shown.length() - 4) + "...";
        fontRendererObj.drawString(shown, x, y, color);
    }

    private void drawCard(String n, int x, int y, int mx, int my) {
        boolean active = ClientConfig.isEnabled(n);
        boolean hover = mx >= x && mx <= x + cardWidth && my >= y && my <= y + cardHeight;
        RenderUtils.roundedRect(x, y + 2, cardWidth, cardHeight, 6, active ? 0xE51D1427 : 0xE5101018);
        RenderUtils.roundedRect(x, y + 2, 3, cardHeight, 2, active ? 0xFFB54CFF : 0xFF35313E);
        if (active || hover) RenderUtils.border(x, y + 2, cardWidth, cardHeight, 1, active ? 0xFFB54CFF : 0xFF655078);
        drawTrimmed(n, x + 11, y + 9, cardWidth - 66, active ? 0xFFF4DFFF : 0xFFE0DCE8);
        drawTrimmed(description(n), x + 11, y + 23, cardWidth - 66, 0xFF9891A4);
        int bx = x + cardWidth - 43;
        RenderUtils.roundedRect(bx, y + 10, 34, 20, 5, active ? 0xFF542079 : 0xFF292631);
        RenderUtils.border(bx, y + 10, 34, 20, 1, active ? 0xFFBD61FF : 0xFF514B5C);
        drawCenteredString(fontRendererObj, "CFG", bx + 17, y + 16, active ? 0xFFFFFFFF : 0xFFB8B0C4);
    }

    @Override public void drawScreen(int mx, int my, float pt) {
        RenderUtils.roundedRect(px - 4, py - 3, pw + 8, ph + 8, 10, 0x55200035);
        RenderUtils.panel(px, py, pw, ph);
        RenderUtils.roundedRect(px + 1, py + 1, sideW - 1, ph - 2, 5, 0xB20A0912);
        RenderUtils.rect(px + sideW, py + 12, 1, ph - 24, 0x553F2852);
        drawString(fontRendererObj, "MONSTER", px + 12, py + 14, 0xFFCE72FF);
        drawString(fontRendererObj, "CLIENT", px + 12, py + 27, 0xFF8F4BC2);
        drawString(fontRendererObj, com.pvpclient.Brand.NAME + "  /  1.8.9", px + 12, py + 48, 0xFF777181);

        int sy = py + 68;
        for (int i = 0; i < TABS.length; i++) {
            String tab = TABS[i];
            int h = 28;
            boolean active = tab.equals(category);
            int tx = px + 8, ty = sy + i * 31;
            RenderUtils.roundedRect(tx, ty, sideW - 16, h, 5, active ? 0xFF321743 : 0x661A1820);
            if (active) RenderUtils.roundedRect(tx, ty + 4, 3, h - 8, 2, 0xFFCB69FF);
            drawTrimmed(tab, tx + 9, ty + 5, sideW - 34, active ? 0xFFF0D5FF : 0xFFB4AEBE);
            drawTrimmed(TAB_HINTS[i], tx + 9, ty + 16, sideW - 34, 0xFF777180);
        }

        drawString(fontRendererObj, "CENTRAL DE MODULOS", contentX, py + 14, 0xFFF2E9FA);
        drawString(fontRendererObj, "Gerencie seus recursos e personalize seu PvP", contentX, py + 30, 0xFF9B93A8);
        RenderUtils.rect(contentX, py + 51, contentW, 1, 0x553F2852);
        search.drawTextBox();
        if (search.getText().isEmpty() && !search.isFocused())
            fontRendererObj.drawString("Buscar modulo...", px + pw - 139, py + 23, 0xFF777181);

        int enabled = 0;
        for (String n : modules) if (ClientConfig.isEnabled(n)) enabled++;
        drawString(fontRendererObj, enabled + " ATIVOS", contentX, py + 59, 0xFFB96CFF);
        drawString(fontRendererObj, visibleModules().size() + " DISPONIVEIS", contentX + 75, py + 59, 0xFF777181);

        List<String> shown = visibleModules();
        int firstY = contentTop - scroll;
        for (int i = 0; i < shown.size(); i++) {
            int col = i % columns, row = i / columns;
            int x = contentX + col * (cardWidth + 9);
            int y = firstY + row * (cardHeight + 7);
            if (y + cardHeight >= contentTop && y <= contentBottom) drawCard(shown.get(i), x, y, mx, my);
        }
        super.drawScreen(mx, my, pt);
        ChristmasSnow.drawClipped(this, ++snowTicks, px + 1, py + 1, pw - 2, ph - 2);
    }

    @Override protected void actionPerformed(GuiButton b) {
        if (b.id == 900) mc.displayGuiScreen(new HudEditor());
        else if (b.id == 902) mc.displayGuiScreen(new CosmeticsScreen());
        else if (b.id == 901) mc.displayGuiScreen(null);
    }

    @Override protected void mouseClicked(int mx, int my, int button) throws IOException {
        search.mouseClicked(mx, my, button);
        if (mx >= px + pw - 145 && mx <= px + pw - 13 && my >= py + 17 && my <= py + 36) return;
        if (mx >= px + 8 && mx <= px + sideW - 8 && my >= py + 68 && my <= py + 68 + TABS.length * 31) {
            int index = (my - (py + 68)) / 31;
            if (index >= 0 && index < TABS.length) { category = TABS[index]; scroll = 0; return; }
        }
        if (button == 0 && my >= contentTop && my <= contentBottom) {
            List<String> shown = visibleModules();
            for (int i = 0; i < shown.size(); i++) {
                int x = contentX + (i % columns) * (cardWidth + 9);
                int y = contentTop - scroll + (i / columns) * (cardHeight + 7);
                if (mx >= x && mx <= x + cardWidth && my >= y && my <= y + cardHeight) {
                    if (mx >= x + cardWidth - 48) mc.displayGuiScreen(new ModuleSettingsScreen(shown.get(i), this));
                    else ClientConfig.toggle(shown.get(i));
                    return;
                }
            }
            draggingScroll = true; dragStartY = my; dragStartScroll = scroll; return;
        }
        if (button == 1 && my >= contentTop && my <= contentBottom) {
            List<String> shown = visibleModules();
            for (int i = 0; i < shown.size(); i++) {
                int x = contentX + (i % columns) * (cardWidth + 9);
                int y = contentTop - scroll + (i / columns) * (cardHeight + 7);
                if (mx >= x && mx <= x + cardWidth && my >= y && my <= y + cardHeight) {
                    mc.displayGuiScreen(new ModuleSettingsScreen(shown.get(i), this)); return;
                }
            }
        }
        super.mouseClicked(mx, my, button);
    }

    @Override protected void mouseClickMove(int mx, int my, int button, long elapsed) {
        if (draggingScroll) { scroll = Math.max(0, dragStartScroll + dragStartY - my); clampScroll(); }
        else super.mouseClickMove(mx, my, button, elapsed);
    }
    @Override protected void mouseReleased(int mx, int my, int state) {
        draggingScroll = false;
        super.mouseReleased(mx, my, state);
    }
    @Override public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0) { scroll += wheel > 0 ? -38 : 38; clampScroll(); }
    }
    @Override protected void keyTyped(char c, int k) throws IOException {
        if (k == 1 || k == 54) mc.displayGuiScreen(null);
        else { search.textboxKeyTyped(c, k); clampScroll(); }
    }
    @Override public boolean doesGuiPauseGame() { return false; }
}
