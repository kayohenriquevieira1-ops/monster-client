package com.monsterclient.client.gui;

import com.monsterclient.client.hud.Crosshair;
import com.monsterclient.client.hud.Hud;
import com.monsterclient.ui.ClickGuiScreen;
import com.monsterclient.ui.RenderUtils;
import com.monsterclient.client.core.ClientConfig;
import com.monsterclient.client.core.ServerProfileManager;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** Settings of one module: header with on/off switch, grouped rows and a fixed footer. */
public class ModuleSettingsScreen extends GuiScreen {
    private static final int HEADER_H = 44, FOOTER_H = 32, ROW_H = 24, GAP = 4, SECTION_H = 15;

    private final String module;
    private final GuiScreen parent;
    private final List<Setting> settings = new ArrayList<Setting>();
    private int panelX, panelY, panelW, panelH, scroll, columns;
    private boolean waitingForKey;
    private boolean pressed, dragging;
    private int pressX, pressY, pressScroll;

    private static final class Setting {
        final String section, key, label;
        final String[] choices;
        final int min, max, def;
        String suffix = "";
        int step = 1;
        boolean action;

        /** List of options; "ON","OFF" is drawn as a switch. */
        Setting(String section, String key, String label, int def, String... choices) {
            this.section = section; this.key = key; this.label = label; this.def = def;
            this.choices = choices; this.min = 0; this.max = choices.length - 1;
        }

        /** Number with - and + buttons. */
        Setting(String section, String key, String label, int def, int min, int max) {
            this.section = section; this.key = key; this.label = label; this.def = def;
            this.choices = null; this.min = min; this.max = max;
        }

        boolean isSwitch() {
            return choices != null && choices.length == 2 && "ON".equals(choices[0]);
        }
    }

    public ModuleSettingsScreen(String module) { this(module, new ClickGuiScreen()); }

    public ModuleSettingsScreen(String module, GuiScreen parent) {
        this.module = module;
        this.parent = parent == null ? new ClickGuiScreen() : parent;
        buildSettings();
    }

    private void toggle(String section, String key, String label, int def) {
        settings.add(new Setting(section, key, label, def, "ON", "OFF"));
    }

    private void choice(String section, String key, String label, int def, String... choices) {
        settings.add(new Setting(section, key, label, def, choices));
    }

    private void number(String section, String key, String label, int def, int min, int max) {
        settings.add(new Setting(section, key, label, def, min, max));
    }

    private void buildSettings() {
        settings.clear();
        if ("Time Changer".equals(module)) {
            choice("MUNDO", "Horário", "Horário", 2, "Dia", "Pôr do sol", "Noite");
        } else if ("Custom Crosshair".equals(module)) {
            choice("ESTILO", "Estilo", "Modelo", 0, Crosshair.STYLES);
            choice("CORES", "Cor", "Cor", 0, Crosshair.COLORS);
            choice("CORES", "Cor2", "Cor do ponto", 1, Crosshair.COLORS);
            number("CORES", "Opacidade", "Opacidade", 10, 1, 10);
            number("FORMA", "Tamanho", "Tamanho", 8, 2, 20);
            number("FORMA", "Espessura", "Espessura", 2, 1, 8);
            number("FORMA", "Espaco", "Espaço (-1 auto)", -1, -1, 15);
            number("FORMA", "LinhaH", "Linha horiz. (-1 = tam.)", -1, -1, 30);
            number("FORMA", "LinhaV", "Linha vert. (-1 = tam.)", -1, -1, 30);
            toggle("FORMA", "LinhaTopo", "Linha de cima (Custom)", 0);
            toggle("PONTO E CONTORNO", "Ponto", "Ponto central", 1);
            number("PONTO E CONTORNO", "TamanhoPonto", "Tamanho do ponto", 2, 1, 6);
            toggle("PONTO E CONTORNO", "Contorno", "Contorno", 1);
            number("PONTO E CONTORNO", "LarguraContorno", "Largura do contorno", 1, 1, 4);
            choice("PONTO E CONTORNO", "CorContorno", "Cor do contorno", 7, Crosshair.COLORS);
            toggle("DINÂMICA (Dynamic)", "DinMovimento", "Abrir ao andar", 0);
            toggle("DINÂMICA (Dynamic)", "DinPulo", "Abrir ao pular", 0);
            toggle("DINÂMICA (Dynamic)", "DinAtaque", "Abrir ao atacar", 0);
            number("DINÂMICA (Dynamic)", "Intensidade", "Intensidade", 5, 1, 10);
            number("DINÂMICA (Dynamic)", "Velocidade", "Velocidade", 5, 1, 10);
            number("POSIÇÃO", "OffsetX", "Deslocar X (pixels)", 0, -50, 50);
            number("POSIÇÃO", "OffsetY", "Deslocar Y (pixels)", 0, -50, 50);
            action("RESTAURAR", "centro", "Voltar ao centro");
            action("RESTAURAR", "padrao", "Restaurar padrão");
        } else if ("WeatherChanger".equals(module)) {
            choice("MUNDO", "Clima", "Clima", 0, "Limpo", "Chuva", "Tempestade");
        } else if ("Camera".equals(module)) {
            number("CÂMERA", "Distancia", "Distância em F5", 4, 2, 6);
            toggle("CÂMERA", "SemFrontal", "Pular visão de frente", 1);
        } else if ("Hit Particles".equals(module)) {
            number("PARTÍCULAS", "Quantidade", "Quantidade", 2, 1, 5);
            choice("PARTÍCULAS", "Tipo", "Tipo", 0, "Crítico", "Encantado", "Ambos");
        } else if ("Zoom".equals(module)) {
            choice("ZOOM", "Nível de Zoom", "Aproximação", 1, "2x", "4x", "6x");
            toggle("ZOOM", "Câmera Suave", "Câmera suave", 0);
        } else if ("Render Boost".equals(module)) {
            toggle("GANHAR FPS", "Animacoes", "Parar água e lava", 0);
            toggle("GANHAR FPS", "Itens", "Ocultar itens longe", 0);
            toggle("GANHAR FPS", "Blocos", "Ocultar baús longe", 0);
        } else if ("Entity Culling".equals(module)) {
            choice("MOBS", "Distancia", "Esconder além de", 1, "32 blocos", "48 blocos", "64 blocos");
        } else if ("Item Lock".equals(module)) {
            toggle("NÃO DROPAR", "Espada", "Espada", 0);
            toggle("NÃO DROPAR", "Arco", "Arco", 0);
            toggle("NÃO DROPAR", "Ferramentas", "Ferramentas", 0);
            toggle("NÃO DROPAR", "Vara", "Vara de pesca", 0);
            toggle("NÃO DROPAR", "Maçã dourada", "Maçã dourada", 0);
        } else if ("Hit Color".equals(module)) {
            choice("COR", "Cor", "Cor do dano", 0, "Vermelho", "Laranja", "Roxo", "Ciano", "Verde", "Branco");
        } else if ("1.7 Animations".equals(module)) {
            toggle("ESPADA E ITENS", "blockHit", "Bater defendendo", 0);
            toggle("ESPADA E ITENS", "eatAndDrink", "Bater comendo", 0);
            toggle("ESPADA E ITENS", "bow", "Bater com arco", 0);
            toggle("ESPADA E ITENS", "thirdPersonBlock", "Bloqueio em F5", 0);
            toggle("CORPO", "redArmor", "Armadura vermelha", 0);
            toggle("CORPO", "smoothSneak", "Agachar suave", 0);
            choice("ESTILO", "Estilo", "Estilo", 0, "Clássico", "Suave");
            number("ESTILO", "Forca", "Força (Suave)", 8, 1, 10);
        } else if ("Keys".equals(module)) {
            toggle("EXIBIR", "Mostrar Mouse", "Botões do mouse", 0);
            toggle("EXIBIR", "CPS nas teclas", "CPS nos botões", 1);
            toggle("EXIBIR", "Mostrar SPACE", "Barra de espaço", 0);
            choice("APARÊNCIA", "Estilo", "Estilo", 0, "Neon", "Minimal", "Clássico");
            choice("APARÊNCIA", "Cor", "Cor", 0, "Roxo", "Azul", "Vermelho", "Verde", "Rosa");
            number("APARÊNCIA", "Opacidade", "Opacidade", 10, 2, 10);
            size();
        } else if ("CPS".equals(module)) {
            toggle("EXIBIR", "Exibir Esquerdo", "Botão esquerdo", 0);
            toggle("EXIBIR", "Exibir Direito", "Botão direito", 0);
            toggle("EXIBIR", "Mostrar Fundo", "Fundo", 0);
            choice("APARÊNCIA", "Formato", "Formato", 0, "Completo", "Compacto");
            style();
        } else if ("FPS Boost".equals(module)) {
            choice("PERFIL", "Perfil", "Aparelho", 0, "Manual", "Fraco", "Médio", "Forte");
            number("VÍDEO", "Distância de Renderização", "Distância", 8, 2, 16);
            number("VÍDEO", "Mipmaps", "Mipmaps", 0, 0, 4);
            choice("EFEITOS", "Partículas", "Partículas", 2, "Todas", "Reduzidas", "Mínimas");
            choice("EFEITOS", "Nuvens", "Nuvens", 0, "Desligadas", "Rápidas", "Detalhadas");
            choice("EFEITOS", "Iluminação Suave", "Luz suave", 0, "Desligada", "Mínima", "Máxima");
            toggle("EFEITOS", "Sombras de Entidades", "Sombras", 1);
            toggle("EFEITOS", "VBO", "VBO", 0);
        } else if ("Armor".equals(module)) {
            choice("APARÊNCIA", "Cor", "Cor do número", 0, Hud.COLORS);
            size();
        } else if ("Scoreboard".equals(module)) {
            number("APARÊNCIA", "Opacidade", "Fundo (opacidade)", 3, 0, 10);
            number("APARÊNCIA", "Canto", "Cantos arredondados", 2, 0, 6);
            choice("APARÊNCIA", "Estilo", "Borda", 0, "Nenhuma", "Linha", "Contorno");
            choice("APARÊNCIA", "Cor2", "Cor da borda", 1, Hud.COLORS);
            toggle("APARÊNCIA", "Sombra", "Sombra do texto", 0);
            size();
        } else if (java.util.Arrays.asList(Hud.NAMES).contains(module)) {
            style();
        }
    }

    private void size() {
        number("APARÊNCIA", "HudScale", "Tamanho", Hud.scalePercent(module), 50, 250);
        Setting s = settings.get(settings.size() - 1);
        s.suffix = "%";
        s.step = 10;
    }

    /** Options every text element of the HUD really uses. */
    private void style() {
        choice("APARÊNCIA", "Cor", "Cor do texto", 0, Hud.COLORS);
        number("APARÊNCIA", "Opacidade", "Fundo (opacidade)", Hud.defaultOpacity(module), 0, 10);
        number("APARÊNCIA", "Canto", "Cantos arredondados", 2, 0, 6);
        choice("APARÊNCIA", "Estilo", "Borda", 0, "Nenhuma", "Linha", "Contorno");
        choice("APARÊNCIA", "Cor2", "Cor da borda", 1, Hud.COLORS);
        toggle("APARÊNCIA", "Sombra", "Sombra do texto", 0);
        if (Hud.multiline(module)) number("APARÊNCIA", "Espaco", "Espaço entre linhas", 12, 9, 20);
        size();
    }

    private void action(String section, String key, String label) {
        settings.add(new Setting(section, key, label, 0, 0, 0));
        settings.get(settings.size() - 1).action = true;
    }

    private void run(String key) {
        java.util.Map<String, Integer> values = ClientConfig.moduleSettings.get(module);
        if (values == null) return;
        if ("centro".equals(key)) {
            values.remove("OffsetX");
            values.remove("OffsetY");
        } else {
            Integer shortcut = values.get("Atalho");
            values.clear();
            if (shortcut != null) values.put("Atalho", shortcut);
        }
        ClientConfig.save();
    }

    /** Extra column left of the panel, used by the crosshair editor. */
    protected int previewWidth() { return 0; }
    protected void drawPreview(int x, int y, int w, int h) {}

    private int value(Setting s) {
        int v = ClientConfig.getSetting(module, s.key, s.def);
        return Math.max(s.min, Math.min(s.max, v));
    }

    private void returnToParent() { mc.displayGuiScreen(parent); }

    /** Row rectangles relative to the top of the scrolling body: {x, y, width, settingIndex or -1}. */
    private List<int[]> layout() {
        List<int[]> rows = new ArrayList<int[]>();
        int inner = panelW - 20;
        int colW = columns == 2 ? (inner - GAP) / 2 : inner;
        int y = 4, col = 0;
        String section = null;
        for (int i = 0; i < settings.size(); i++) {
            Setting s = settings.get(i);
            if (!s.section.equals(section)) {
                if (col != 0) { y += ROW_H + GAP; col = 0; }
                section = s.section;
                rows.add(new int[]{panelX + 10, y, inner, -1 - i});
                y += SECTION_H;
            }
            rows.add(new int[]{panelX + 10 + col * (colW + GAP), y, colW, i});
            if (++col >= columns) { col = 0; y += ROW_H + GAP; }
        }
        return rows;
    }

    private int bodyHeight() {
        int bottom = 0;
        for (int[] r : layout()) bottom = Math.max(bottom, r[1] + (r[3] < 0 ? SECTION_H : ROW_H));
        return settings.isEmpty() ? 46 : bottom + 4;
    }

    private void clampScroll() {
        int max = Math.max(0, bodyHeight() - (panelH - HEADER_H - FOOTER_H));
        scroll = Math.max(0, Math.min(scroll, max));
    }

    @Override public void initGui() {
        int preview = previewWidth() > 0 ? previewWidth() + 6 : 0;
        panelW = Math.min(440, Math.max(200, width - 16 - preview));
        columns = panelW >= 400 && settings.size() >= 4 ? 2 : 1;
        panelH = Math.min(height - 12, HEADER_H + FOOTER_H + bodyHeight());
        panelX = (width - panelW - preview) / 2 + preview;
        panelY = (height - panelH) / 2;
        clampScroll();
    }

    private String trim(String text, int maxWidth) {
        if (fontRendererObj.getStringWidth(text) <= maxWidth) return text;
        return fontRendererObj.trimStringToWidth(text, maxWidth - fontRendererObj.getStringWidth("...")) + "...";
    }

    private void drawSwitch(int x, int y, boolean on) {
        RenderUtils.roundedRect(x, y, 26, 12, 6, on ? 0xFF8E35D6 : 0xFF3A3645);
        RenderUtils.roundedRect(on ? x + 15 : x + 1, y + 1, 10, 10, 5, 0xFFFFFFFF);
    }

    private void drawRow(Setting s, int x, int y, int w, int mx, int my) {
        boolean hover = mx >= x && mx < x + w && my >= y && my < y + ROW_H;
        RenderUtils.roundedRect(x, y, w, ROW_H, 5, hover ? 0xF0221A2E : 0xE5171420);
        int textY = y + (ROW_H - 8) / 2;
        if (s.action) {
            drawCenteredString(fontRendererObj, s.label, x + w / 2, textY, 0xFFCE72FF);
            return;
        }
        int controlW = s.isSwitch() ? 26 : (s.choices == null ? 66 : 92);
        int cx = x + w - controlW - 7;
        fontRendererObj.drawString(trim(s.label, w - controlW - 20), x + 8, textY, 0xFFE6E0EE);
        int v = value(s);
        if (s.isSwitch()) {
            drawSwitch(cx, y + 6, v == 0);
            return;
        }
        RenderUtils.roundedRect(cx, y + 4, controlW, ROW_H - 8, 5, 0xFF2A2236);
        String left = s.choices == null ? "-" : "<";
        String right = s.choices == null ? "+" : ">";
        fontRendererObj.drawString(left, cx + 5, textY, v > s.min || s.choices != null ? 0xFFCE72FF : 0xFF5E5769);
        fontRendererObj.drawString(right, cx + controlW - 10, textY, v < s.max || s.choices != null ? 0xFFCE72FF : 0xFF5E5769);
        String shown = s.choices == null ? v + s.suffix : trim(s.choices[v], controlW - 28);
        drawCenteredString(fontRendererObj, shown, cx + controlW / 2, textY, 0xFFFFFFFF);
    }

    private String keyLabel() {
        if (waitingForKey) return "APERTE UMA TECLA...";
        int key = ClientConfig.getModuleKey(module);
        boolean hold = "Freelook".equals(module) || "Zoom".equals(module);
        return ("Stopwatch".equals(module) ? "Iniciar/parar: " : hold ? "Segurar: " : "Atalho: ") + (key == 0 ? "nenhum" : Keyboard.getKeyName(key));
    }

    private void drawFooterButton(int x, int y, int w, String text, int mx, int my) {
        boolean hover = mx >= x && mx < x + w && my >= y && my < y + 20;
        RenderUtils.roundedRect(x, y, w, 20, 5, hover ? 0xFF4A2268 : 0xFF2A2236);
        drawCenteredString(fontRendererObj, trim(text, w - 8), x + w / 2, y + 6, 0xFFF0E4FA);
    }

    @Override public void drawScreen(int mx, int my, float partial) {
        drawDefaultBackground();
        RenderUtils.roundedRect(panelX - 3, panelY - 3, panelW + 6, panelH + 6, 10, 0x55200035);
        RenderUtils.roundedRect(panelX, panelY, panelW, panelH, 8, 0xF20D0B13);
        if (previewWidth() > 0) drawPreview(panelX - previewWidth() - 6, panelY, previewWidth(), panelH);
        RenderUtils.rect(panelX + 10, panelY + HEADER_H - 1, panelW - 20, 1, 0x88703A99);

        boolean allowed = ServerProfileManager.isModuleAllowed(mc, module);
        fontRendererObj.drawString("Custom Crosshair".equals(module) ? "Crosshair Editor" : module, panelX + 12, panelY + 11, 0xFFFFFFFF);
        String subtitle = allowed ? ClickGuiScreen.description(module) : "Bloqueado neste servidor";
        fontRendererObj.drawString(trim(subtitle, panelW - 66), panelX + 12, panelY + 26,
                allowed ? 0xFF9891A4 : 0xFFFF7070);
        drawSwitch(panelX + panelW - 38, panelY + 15, ClientConfig.isEnabled(module));

        int bodyTop = panelY + HEADER_H;
        int bodyH = panelH - HEADER_H - FOOTER_H;
        int scale = new ScaledResolution(mc).getScaleFactor();
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(panelX * scale, mc.displayHeight - (bodyTop + bodyH) * scale, panelW * scale, bodyH * scale);
        boolean inBody = my >= bodyTop && my < bodyTop + bodyH;
        for (int[] r : layout()) {
            int y = bodyTop + r[1] - scroll;
            if (r[3] < 0) fontRendererObj.drawString(settings.get(-1 - r[3]).section, r[0] + 2, y + 3, 0xFFB96CFF);
            else drawRow(settings.get(r[3]), r[0], y, r[2], mx, inBody ? my : -1);
        }
        if (settings.isEmpty()) {
            drawCenteredString(fontRendererObj, "Sem ajustes extras", width / 2, bodyTop + 12, 0xFFB8A9C6);
            drawCenteredString(fontRendererObj, "Voce pode definir um atalho abaixo", width / 2, bodyTop + 26, 0xFF91899C);
        }
        GL11.glDisable(GL11.GL_SCISSOR_TEST);

        int footerY = panelY + panelH - FOOTER_H + 6;
        int half = (panelW - 26) / 2;
        drawFooterButton(panelX + 10, footerY, half, keyLabel(), mx, my);
        drawFooterButton(panelX + 16 + half, footerY, half, "Voltar", mx, my);
    }

    /** Acts on release, so dragging the list on a touch screen does not change options. */
    private void click(int mx, int my) {
        int footerY = panelY + panelH - FOOTER_H + 6;
        int half = (panelW - 26) / 2;
        if (my >= footerY && my < footerY + 20) {
            if (mx >= panelX + 10 && mx < panelX + 10 + half) waitingForKey = true;
            else if (mx >= panelX + 16 + half && mx < panelX + 16 + half * 2) returnToParent();
            return;
        }
        if (mx >= panelX + panelW - 44 && mx < panelX + panelW - 6 && my >= panelY + 9 && my < panelY + 33) {
            ClientConfig.toggle(module);
            return;
        }
        int bodyTop = panelY + HEADER_H;
        if (my < bodyTop || my >= panelY + panelH - FOOTER_H) return;
        for (int[] r : layout()) {
            if (r[3] < 0) continue;
            int y = bodyTop + r[1] - scroll;
            if (mx < r[0] || mx >= r[0] + r[2] || my < y || my >= y + ROW_H) continue;
            Setting s = settings.get(r[3]);
            if (s.action) { run(s.key); return; }
            int v = value(s);
            if (s.isSwitch()) {
                ClientConfig.setSetting(module, s.key, 1 - v);
                if ("FPS Boost".equals(module)) ClientConfig.setSetting(module, "Perfil", 0);
            } else {
                int controlW = s.choices == null ? 66 : 92;
                int cx = r[0] + r[2] - controlW - 7;
                if (mx < cx) return;
                int step = mx < cx + controlW / 2 ? -1 : 1;
                int next = s.choices == null ? Math.max(s.min, Math.min(s.max, v + step * s.step))
                        : (v + step + s.choices.length) % s.choices.length;
                ClientConfig.setSetting(module, s.key, next);
                if ("FPS Boost".equals(module)) {
                    if ("Perfil".equals(s.key)) applyProfile(next);
                    else ClientConfig.setSetting(module, "Perfil", 0);
                }
            }
            return;
        }
    }

    /** Fills the FPS Boost values for a device class. */
    private void applyProfile(int profile) {
        if (profile == 0) return;
        int[][] values = {
                // distance, particles, clouds, smooth light, shadows (0=ON), mipmaps
                {4, 2, 0, 0, 1, 0},
                {8, 1, 0, 0, 1, 0},
                {12, 0, 1, 1, 0, 2}};
        String[] keys = {"Distância de Renderização", "Partículas", "Nuvens", "Iluminação Suave",
                "Sombras de Entidades", "Mipmaps"};
        for (int i = 0; i < keys.length; i++) ClientConfig.setSetting(module, keys[i], values[profile - 1][i]);
    }

    @Override protected void mouseClicked(int mx, int my, int button) throws IOException {
        if (button != 0) return;
        pressed = true;
        dragging = false;
        pressX = mx;
        pressY = my;
        pressScroll = scroll;
    }

    @Override protected void mouseClickMove(int mx, int my, int button, long elapsed) {
        if (!pressed) return;
        if (Math.abs(my - pressY) > 5) dragging = true;
        if (dragging) {
            scroll = pressScroll + pressY - my;
            clampScroll();
        }
    }

    @Override protected void mouseReleased(int mx, int my, int state) {
        if (state != 0 || !pressed) return;
        pressed = false;
        if (!dragging) click(pressX, pressY);
    }

    @Override public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0) {
            scroll += wheel > 0 ? -28 : 28;
            clampScroll();
        }
    }

    @Override protected void keyTyped(char c, int key) throws IOException {
        if (waitingForKey) {
            ClientConfig.setModuleKey(module, key == 1 ? 0 : key);
            waitingForKey = false;
            return;
        }
        if (key == 1) returnToParent();
        else super.keyTyped(c, key);
    }

    @Override public boolean doesGuiPauseGame() { return false; }
}
