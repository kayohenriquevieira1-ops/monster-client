package com.monsterclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Configurações do MONSTER CLIENT em 3 colunas:
 * menu lateral, lista de opções (com ícones e slider) e pré-visualização ao vivo.
 * Funciona por toque: arrastar rola a lista, toque rápido liga/desliga.
 */
public class MonsterSettingsScreen extends GuiScreen {

    private interface Getter { boolean get(); }

    private interface Value { String get(); }

    private static final int HEADER = 0, TOGGLE = 1, SLIDER = 2, INFO = 3, ACTION = 4, CYCLE = 5;

    private static class Row {
        final int type;
        final String label;
        final String icon;
        final Getter getter;
        final Runnable action;
        final Value value;

        Row(int type, String label, String icon, Getter getter, Runnable action) {
            this(type, label, icon, getter, action, null);
        }

        Row(int type, String label, String icon, Getter getter, Runnable action, Value value) {
            this.type = type;
            this.label = label;
            this.icon = icon;
            this.getter = getter;
            this.action = action;
            this.value = value;
        }
    }

    private static final String[] CAT_NAMES = {"Geral", "PvP", "HUD", "Visual", "Desempenho", "Mods", "Avançado"};
    private static final String[] CAT_ICONS = {"gear", "swords", "monitor", "palette", "chart", "puzzle", "wrench"};

    private static final int NONE = 0, LIST = 1, SLIDE = 2;

    private final GuiScreen parent;
    private final List<Row> rows = new ArrayList<Row>();
    private int category = 0;
    private float scroll = 0f;

    // layout
    private final int m = 8;
    private int headerH, footerH = 24, bodyTop, bodyBottom;
    private int sideX, sideW, sideItemH;
    private final int sideGap = 4;
    private int contentX, contentW, previewX, previewW;
    private boolean compact, showPreview, showLabels, showStatus;
    private int statusW;

    // toque
    private int pressMode = NONE;
    private boolean dragged;
    private int pressY;
    private float scrollAtPress;

    // mensagem do rodapé
    private String status;
    private long statusUntil;

    public MonsterSettingsScreen(GuiScreen parent) {
        this.parent = parent;
    }

    public MonsterSettingsScreen(GuiScreen parent, int startCategory) {
        this.parent = parent;
        this.category = Math.max(0, Math.min(startCategory, CAT_NAMES.length - 1));
    }

    // ------------------------------------------------------------------ linhas

    private static Row header(String t) { return new Row(HEADER, t, null, null, null); }
    private static Row toggle(String label, String icon, Getter g, Runnable a) { return new Row(TOGGLE, label, icon, g, a); }
    private static Row slider() { return new Row(SLIDER, "Tamanho do HUD", "expand", null, null); }
    private static Row info(String t) { return new Row(INFO, t, null, null, null); }
    private static Row action(String label, String icon, Runnable a) { return new Row(ACTION, label, icon, null, a); }
    private static Row cycle(String label, String icon, Value v, Runnable a) { return new Row(CYCLE, label, icon, null, a, v); }

    private static Row tMenu() { return toggle("Menu inicial do Monster", "home", () -> Settings.customMenu, () -> Settings.customMenu = !Settings.customMenu); }
    private static Row tServers() { return toggle("Lista de servidores do Monster", "list", () -> Settings.customServerList, () -> Settings.customServerList = !Settings.customServerList); }
    private static Row tParticles() { return toggle("Partículas no menu", "star", () -> Settings.menuParticles, () -> Settings.menuParticles = !Settings.menuParticles); }
    private static Row tFps() { return toggle("Mostrar FPS", "crosshair", () -> Settings.showFps, () -> Settings.showFps = !Settings.showFps); }
    private static Row tCps() { return toggle("Mostrar CPS", "mouse", () -> Settings.showCps, () -> Settings.showCps = !Settings.showCps); }
    private static Row tKeys() { return toggle("Mostrar teclas", "keyboard", () -> Settings.showKeys, () -> Settings.showKeys = !Settings.showKeys); }
    private static Row tKeyCps() { return toggle("Mostrar CPS nas teclas", "mouse", () -> Settings.showCpsInKeys, () -> Settings.showCpsInKeys = !Settings.showCpsInKeys); }
    private static Row tArmor() { return toggle("Mostrar armadura", "shield", () -> Settings.showArmor, () -> Settings.showArmor = !Settings.showArmor); }
    private static Row tPotions() { return toggle("Mostrar poções", "flask", () -> Settings.showPotions, () -> Settings.showPotions = !Settings.showPotions); }
    private static Row tSprint() { return toggle("Sprint automático", "runner", () -> Settings.toggleSprint, () -> Settings.toggleSprint = !Settings.toggleSprint); }
    private static Row tZoom() { return toggle("Zoom (tecla C)", "magnifier", () -> Settings.zoomEnabled, () -> Settings.zoomEnabled = !Settings.zoomEnabled); }
    private static Row tFullbright() { return toggle("Brilho máximo (fullbright)", "sun", () -> Settings.fullbright, () -> Settings.fullbright = !Settings.fullbright); }

    private static final int[] FPS_OPTS = {0, 30, 60, 90, 120, 260};
    private static final int[] DIST_OPTS = {0, 3, 4, 6, 8};
    private static final int[] CULL_OPTS = {24, 32, 48, 64};
    private static final int[] MENU_FPS_OPTS = {15, 20, 30};
    private static final float[] VIEW_OPTS = {1.0f, 0.9f, 0.8f, 0.7f, 0.6f, 0.5f};
    private static final String[] PROFILES = {"Padrão", "Desempenho", "Baixo consumo"};
    private static final String[] PARTICLE_NAMES = {"Todas", "Reduzidas", "Mínimas"};

    private static int nextInt(int[] a, int cur) {
        for (int i = 0; i < a.length; i++) {
            if (a[i] == cur) return a[(i + 1) % a.length];
        }
        return a[0];
    }

    private static float nextFloat(float[] a, float cur) {
        for (int i = 0; i < a.length; i++) {
            if (Math.abs(a[i] - cur) < 0.01f) return a[(i + 1) % a.length];
        }
        return a[0];
    }

    private static String fpsText(int v) { return v == 0 ? "Padrão" : v >= 260 ? "Ilimitado" : v + " FPS"; }

    private static Row tZoomToggle() { return toggle("Zoom alternado (um toque)", "magnifier", () -> Settings.zoomToggle, () -> Settings.zoomToggle = !Settings.zoomToggle); }
    private static Row tHurt() { return toggle("Hurt Camera OFF", "shield", () -> Settings.hurtCamOff, () -> Settings.hurtCamOff = !Settings.hurtCamOff); }
    private static Row tViewModel() { return toggle("View Model (item menor na mão)", "swords", () -> Settings.viewModelEnabled, () -> Settings.viewModelEnabled = !Settings.viewModelEnabled); }
    private static Row cViewScale() { return cycle("Tamanho do item na mão", "expand", () -> Math.round(Settings.viewModelScale * 100) + "%", () -> Settings.viewModelScale = nextFloat(VIEW_OPTS, Settings.viewModelScale)); }
    private static Row tCull() { return toggle("Entity Culling", "crosshair", () -> Settings.entityCulling, () -> Settings.entityCulling = !Settings.entityCulling); }
    private static Row cCullDist() { return cycle("Distância do culling", "expand", () -> Settings.cullDist + " blocos", () -> Settings.cullDist = nextInt(CULL_OPTS, Settings.cullDist)); }
    private static Row cParticles() { return cycle("Partículas", "star", () -> PARTICLE_NAMES[Settings.particleLevel], () -> Settings.particleLevel = (Settings.particleLevel + 1) % 3); }
    private static Row cProfile() { return cycle("Perfil de consumo", "bolt", () -> PROFILES[Settings.profile], () -> Settings.applyProfile((Settings.profile + 1) % 3)); }
    private static Row cMaxFps() { return cycle("Limite de FPS", "chart", () -> fpsText(Settings.maxFps), () -> Settings.maxFps = nextInt(FPS_OPTS, Settings.maxFps)); }
    private static Row cRenderDist() { return cycle("Distância de renderização", "monitor", () -> Settings.renderDist == 0 ? "Padrão" : Settings.renderDist + " chunks", () -> Settings.renderDist = nextInt(DIST_OPTS, Settings.renderDist)); }
    private static Row cMenuFps() { return cycle("Limite de FPS do menu", "chart", () -> Settings.menuFps + " FPS", () -> Settings.menuFps = nextInt(MENU_FPS_OPTS, Settings.menuFps)); }
    private static Row tMonitor() { return toggle("Monitor de FPS e memória", "chart", () -> Settings.showMonitor, () -> Settings.showMonitor = !Settings.showMonitor); }
    private static Row tMenuAnim() { return toggle("Animações do menu", "star", () -> Settings.menuAnim, () -> Settings.menuAnim = !Settings.menuAnim); }

    private Row editHudRow() {
        return action("Editar HUD (arrastar elementos)", "monitor", new Runnable() {
            @Override
            public void run() {
                MonsterSettingsScreen.this.mc.displayGuiScreen(new MonsterHudEditor(MonsterSettingsScreen.this));
            }
        });
    }

    private void buildRows() {
        rows.clear();
        switch (category) {
            case 0: // Geral
                rows.add(header("Interface"));
                rows.add(tMenu()); rows.add(tServers()); rows.add(tParticles());
                rows.add(header("HUD"));
                rows.add(tFps()); rows.add(tCps()); rows.add(tKeys()); rows.add(tArmor()); rows.add(tPotions()); rows.add(tMonitor());
                rows.add(slider());
                rows.add(editHudRow());
                rows.add(header("Jogabilidade"));
                rows.add(tSprint()); rows.add(tZoom()); rows.add(tZoomToggle()); rows.add(tHurt()); rows.add(tViewModel());
                break;
            case 1: // PvP
                rows.add(header("Combate"));
                rows.add(tCps()); rows.add(tKeys()); rows.add(tArmor()); rows.add(tPotions()); rows.add(tHurt());
                rows.add(header("Item na mão"));
                rows.add(tViewModel()); rows.add(cViewScale());
                rows.add(header("Movimento"));
                rows.add(tSprint()); rows.add(tZoom()); rows.add(tZoomToggle());
                break;
            case 2: // HUD
                rows.add(header("Elementos na tela"));
                rows.add(tFps()); rows.add(tCps()); rows.add(tKeys()); rows.add(tKeyCps()); rows.add(tArmor()); rows.add(tPotions()); rows.add(tMonitor());
                rows.add(slider());
                rows.add(editHudRow());
                break;
            case 3: // Visual
                rows.add(header("Aparência"));
                rows.add(tFullbright());
                rows.add(tMenu()); rows.add(tServers()); rows.add(tParticles()); rows.add(tMenuAnim());
                rows.add(slider());
                rows.add(info("Fundo personalizado do menu: coloque uma imagem chamada background.png na pasta .minecraft/config/monsterclient e reinicie o jogo."));
                break;
            case 4: // Desempenho
                rows.add(header("Perfil"));
                rows.add(cProfile());
                rows.add(header("Monster Performance Engine"));
                rows.add(toggle("Modo desempenho", "bolt", () -> Settings.performanceMode, () -> Settings.performanceMode = !Settings.performanceMode));
                rows.add(cMaxFps()); rows.add(cRenderDist()); rows.add(cParticles());
                rows.add(tCull()); rows.add(cCullDist());
                rows.add(toggle("Gráficos rápidos", "monitor", () -> Settings.fastGraphics, () -> Settings.fastGraphics = !Settings.fastGraphics));
                rows.add(toggle("Sem sombra de entidades", "sun", () -> Settings.noShadows, () -> Settings.noShadows = !Settings.noShadows));
                rows.add(toggle("Sem balanço de câmera", "runner", () -> Settings.noBobbing, () -> Settings.noBobbing = !Settings.noBobbing));
                rows.add(cMenuFps());
                rows.add(tMonitor());
                rows.add(info("Os ajustes valem quando você entra num mundo. O limite de FPS do menu só diminui o limite de 30 FPS que o jogo já usa nos menus. Para desfazer um ajuste, volte para o perfil Padrão ou mude nas Opções do jogo."));
                break;
            case 5: // Mods
                rows.add(header("Módulos do client"));
                rows.add(tFps()); rows.add(tCps()); rows.add(tKeys()); rows.add(tArmor()); rows.add(tPotions()); rows.add(tMonitor());
                rows.add(tSprint()); rows.add(tZoom()); rows.add(tHurt()); rows.add(tViewModel());
                rows.add(tFullbright()); rows.add(tCull());
                rows.add(info("Mais módulos em breve."));
                break;
            default: // Avançado
                rows.add(header("Configuração"));
                rows.add(info("Arquivo: .minecraft/config/monsterclient.properties"));
                rows.add(info("MONSTER CLIENT v" + MonsterClient.VERSION + " - Minecraft 1.8.9 (Forge)"));
                rows.add(info("Diagnóstico: " + Diag.summary()));
                rows.add(action("Restaurar padrão", "wrench", new Runnable() {
                    @Override
                    public void run() {
                        Settings.reset();
                        note("Configurações restauradas!");
                    }
                }));
                break;
        }
        scroll = 0f;
    }

    // ------------------------------------------------------------------ layout

    private FontRenderer fr() { return this.mc.fontRendererObj; }

    @Override
    public void initGui() {
        this.buttonList.clear();
        compact = this.height < 260;
        headerH = compact ? 26 : 58;
        bodyTop = m + headerH + 4;
        bodyBottom = this.height - m - footerH - 4;
        showPreview = this.width >= 560;

        if (this.width >= 340) {
            sideW = showPreview ? 120 : 100;
            showLabels = true;
        } else {
            sideW = 28;
            showLabels = false;
        }
        sideX = m;
        sideItemH = compact ? 24 : 30;
        int gap = 6;
        contentX = sideX + sideW + gap;
        if (showPreview) {
            previewW = Math.min(290, (int) ((this.width - 2 * m - sideW - 2 * gap) * 0.38f));
            previewX = this.width - m - previewW;
            contentW = previewX - gap - contentX;
        } else {
            previewW = 0;
            contentW = this.width - m - contentX;
        }

        int total = this.width - 2 * m;
        int saveW, restoreW;
        if (total >= 520) {
            saveW = 140;
            restoreW = 130;
            statusW = total - saveW - restoreW - 12;
            showStatus = true;
        } else {
            saveW = (total - 6) / 2;
            restoreW = saveW;
            statusW = 0;
            showStatus = false;
        }
        int by = this.height - m - 22;
        this.buttonList.add(new MonsterButton(1, this.width - m - saveW, by, saveW, 22, "Salvar e fechar"));
        this.buttonList.add(new MonsterButton(2, this.width - m - saveW - 6 - restoreW, by, restoreW, 22, "Restaurar padrão"));
        buildRows();
    }

    private int listLeft() { return contentX + 6; }
    private int listWidth() { return contentW - 12; }
    private int listTop() { return bodyTop + 6; }
    private int listBottom() { return bodyBottom - 6; }

    private int rowH(Row r) {
        switch (r.type) {
            case HEADER: return 24;
            case TOGGLE: return 24;
            case CYCLE: return 24;
            case SLIDER: return 26;
            case ACTION: return 26;
            default: {
                List<?> lines = fr().listFormattedStringToWidth(r.label, listWidth() - 8);
                return lines.size() * 10 + 8;
            }
        }
    }

    private int totalH() {
        int h = 6;
        for (Row r : rows) h += rowH(r);
        return h;
    }

    private void clampScroll() {
        float max = Math.max(0, totalH() - (listBottom() - listTop()));
        if (scroll > max) scroll = max;
        if (scroll < 0) scroll = 0;
    }

    private int rowIndexAt(int mouseY) {
        int y = listTop() - (int) scroll + 2;
        for (int i = 0; i < rows.size(); i++) {
            int h = rowH(rows.get(i));
            if (mouseY >= y && mouseY < y + h - 3) return i;
            y += h;
        }
        return -1;
    }

    private int trackX0() { return listLeft() + (int) (listWidth() * 0.46f); }
    private int trackX1() { return listLeft() + listWidth() - 56; }

    private void scissor(int x, int y, int w, int h) {
        float sx = this.mc.displayWidth / (float) this.width;
        float sy = this.mc.displayHeight / (float) this.height;
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor((int) (x * sx), (int) ((this.height - (y + h)) * sy), (int) (w * sx), (int) (h * sy));
    }

    private void note(String msg) {
        status = msg;
        statusUntil = System.currentTimeMillis() + 3000L;
    }

    // ------------------------------------------------------------------ desenho

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        if (this.mc.theWorld == null) {
            MenuBackground.draw(this.mc, this.width, this.height, false, 215);
        } else {
            drawGradientRect(0, 0, this.width, this.height, 0xFF07040F, 0xFF1A0B36);
        }
        clampScroll();
        drawHeader();
        drawSidebar(mouseX, mouseY);
        drawList(mouseX, mouseY);
        if (showPreview) drawPreview();
        drawFooter();
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private void drawHeader() {
        FontRenderer fr = fr();
        float cx = this.width / 2f;
        String a = "MONSTER ";
        String b = "CLIENT";
        if (!compact) {
            UiUtil.image("crown", (int) cx - 14, m, 28, 28, 0xFFFFFFFF);
            float s = 2.2f;
            float total = fr.getStringWidth(a + b) * s;
            float x0 = cx - total / 2f;
            float ty = m + 28;
            UiUtil.drawScaled(a, x0, ty, s, UiUtil.WHITE);
            UiUtil.drawScaled(b, x0 + fr.getStringWidth(a) * s, ty, s, UiUtil.PURPLE);
            UiUtil.drawCenteredScaled("PvP  |  Performance  |  Dominação", cx, ty + 8 * s + 3, 0.9f, UiUtil.GRAY);
            int ly = (int) (ty + 8);
            drawRect(m, ly, (int) (x0 - 12), ly + 1, 0xFF5B34B8);
            drawRect((int) (x0 + total + 12), ly, this.width - m, ly + 1, 0xFF5B34B8);
        } else {
            UiUtil.image("crown", m, m, 18, 18, 0xFFFFFFFF);
            float s = 1.4f;
            UiUtil.drawScaled(a, m + 24, m + 5, s, UiUtil.WHITE);
            UiUtil.drawScaled(b, m + 24 + fr.getStringWidth(a) * s, m + 5, s, UiUtil.PURPLE);
        }
    }

    private void drawSidebar(int mouseX, int mouseY) {
        FontRenderer fr = fr();
        for (int i = 0; i < CAT_NAMES.length; i++) {
            int y = bodyTop + i * (sideItemH + sideGap);
            if (y + sideItemH > bodyBottom) break;
            boolean sel = i == category;
            boolean hover = mouseX >= sideX && mouseX < sideX + sideW && mouseY >= y && mouseY < y + sideItemH;
            UiUtil.panel(sideX, y, sideW, sideItemH, 6,
                    sel ? UiUtil.PURPLE_LIGHT : 0xFF3F2F66,
                    sel ? 0xFF6D28D9 : hover ? 0xEE2A1850 : 0xEE150C28);
            int ix = showLabels ? sideX + 8 : sideX + (sideW - 14) / 2;
            UiUtil.icon(CAT_ICONS[i], ix, y + (sideItemH - 14) / 2, 14, sel ? UiUtil.WHITE : UiUtil.PURPLE_LIGHT);
            if (showLabels) {
                String t = fr.trimStringToWidth(CAT_NAMES[i], sideW - 34);
                fr.drawStringWithShadow(t, sideX + 28, y + (sideItemH - 8) / 2f, UiUtil.WHITE);
            }
        }
        // cartão com a coroa embaixo
        int itemsEnd = bodyTop + CAT_NAMES.length * (sideItemH + sideGap);
        int cardH = bodyBottom - itemsEnd;
        if (showLabels && cardH >= 54) {
            int cy = bodyBottom - Math.min(cardH, 64);
            int ch = bodyBottom - cy;
            UiUtil.panel(sideX, cy, sideW, ch, 6, 0xFF3F2F66, 0xEE150C28);
            UiUtil.image("crown", sideX + sideW / 2 - 12, cy + 6, 24, 24, 0xFFFFFFFF);
            UiUtil.drawCenteredScaled("MONSTER CLIENT", sideX + sideW / 2f, cy + 34, 0.8f, UiUtil.WHITE);
            UiUtil.drawCenteredScaled("v" + MonsterClient.VERSION, sideX + sideW / 2f, cy + 45, 0.75f, UiUtil.GRAY);
        }
    }

    private void drawList(int mouseX, int mouseY) {
        FontRenderer fr = fr();
        UiUtil.panel(contentX, bodyTop, contentW, bodyBottom - bodyTop, 6, 0xFF4C3A78, 0xDD0F0820);

        int lx = listLeft();
        int lw = listWidth();
        int top = listTop();
        int bottom = listBottom();
        scissor(contentX + 2, top, contentW - 4, bottom - top);

        int y = top - (int) scroll + 2;
        for (Row r : rows) {
            int h = rowH(r);
            if (y + h >= top && y <= bottom) {
                boolean hover = mouseX >= lx && mouseX < lx + lw && mouseY >= y && mouseY < y + h - 3
                        && mouseY >= top && mouseY < bottom;
                switch (r.type) {
                    case HEADER:
                        UiUtil.drawScaled(">>", lx + 2, y + 9, 1f, UiUtil.PURPLE);
                        UiUtil.drawScaled(r.label, lx + 18, y + 8, 1.15f, UiUtil.PURPLE_LIGHT);
                        break;
                    case TOGGLE:
                        UiUtil.roundedRect(lx, y, lw, h - 3, 5, hover ? 0xFF2A1850 : 0xAA170D2C);
                        UiUtil.icon(r.icon, lx + 8, y + (h - 3 - 14) / 2, 14, UiUtil.PURPLE_LIGHT);
                        fr.drawStringWithShadow(fr.trimStringToWidth(r.label, lw - 76), lx + 30, y + (h - 3 - 8) / 2f, UiUtil.WHITE);
                        UiUtil.toggleSwitch(lx + lw - 34, y + (h - 3 - 12) / 2, r.getter.get());
                        break;
                    case CYCLE: {
                        UiUtil.roundedRect(lx, y, lw, h - 3, 5, hover ? 0xFF2A1850 : 0xAA170D2C);
                        UiUtil.icon(r.icon, lx + 8, y + (h - 3 - 14) / 2, 14, UiUtil.PURPLE_LIGHT);
                        String v = r.value.get();
                        int vw = fr.getStringWidth(v);
                        fr.drawStringWithShadow(fr.trimStringToWidth(r.label, lw - vw - 50), lx + 30, y + (h - 3 - 8) / 2f, UiUtil.WHITE);
                        fr.drawStringWithShadow(v, lx + lw - 10 - vw, y + (h - 3 - 8) / 2f, UiUtil.PURPLE_LIGHT);
                        break;
                    }
                    case SLIDER: {
                        UiUtil.roundedRect(lx, y, lw, h - 3, 5, hover ? 0xFF2A1850 : 0xAA170D2C);
                        UiUtil.icon(r.icon, lx + 8, y + (h - 3 - 14) / 2, 14, UiUtil.PURPLE_LIGHT);
                        fr.drawStringWithShadow(fr.trimStringToWidth(r.label, trackX0() - lx - 40), lx + 30, y + (h - 3 - 8) / 2f, UiUtil.WHITE);
                        int x0 = trackX0();
                        int x1 = trackX1();
                        int cy = y + (h - 3) / 2;
                        UiUtil.roundedRect(x0, cy - 2, x1 - x0, 4, 2, 0xFF3A3050);
                        float t = (Settings.hudScale - 0.5f) / 1.5f;
                        int hx = x0 + (int) (t * (x1 - x0));
                        UiUtil.roundedRect(x0, cy - 2, Math.max(2, hx - x0), 4, 2, UiUtil.PURPLE);
                        UiUtil.roundedRect(hx - 5, cy - 5, 10, 10, 5, UiUtil.WHITE);
                        String pct = Math.round(Settings.hudScale * 100) + "%";
                        fr.drawStringWithShadow(pct, lx + lw - 8 - fr.getStringWidth(pct), y + (h - 3 - 8) / 2f, UiUtil.WHITE);
                        break;
                    }
                    case ACTION:
                        UiUtil.panel(lx, y, lw, h - 3, 5, hover ? UiUtil.PURPLE_LIGHT : 0xFF5B34B8, hover ? 0xFF6D28D9 : 0xFF3B1D7A);
                        UiUtil.icon(r.icon, lx + 8, y + (h - 3 - 14) / 2, 14, UiUtil.WHITE);
                        fr.drawStringWithShadow(r.label, lx + 30, y + (h - 3 - 8) / 2f, UiUtil.WHITE);
                        break;
                    default: {
                        List<?> lines = fr.listFormattedStringToWidth(r.label, lw - 8);
                        for (int i = 0; i < lines.size(); i++) {
                            fr.drawStringWithShadow((String) lines.get(i), lx + 4, y + 4 + i * 10, UiUtil.GRAY);
                        }
                        break;
                    }
                }
            }
            y += h;
        }
        GL11.glDisable(GL11.GL_SCISSOR_TEST);

        int view = bottom - top;
        int total = totalH();
        if (total > view) {
            int bar = Math.max(16, view * view / total);
            float max = total - view;
            int by = top + (int) ((view - bar) * (scroll / max));
            UiUtil.roundedRect(contentX + contentW - 5, by, 3, bar, 1, UiUtil.PURPLE);
        }
    }

    private void drawPreview() {
        FontRenderer fr = fr();
        int avail = bodyBottom - bodyTop;
        int sceneW = previewW - 12;
        int sceneH = sceneW * 9 / 16;
        if (sceneH + 32 > avail * 0.75f) {
            sceneH = (int) (avail * 0.75f) - 32;
            sceneW = sceneH * 16 / 9;
        }
        if (sceneH < 30) return;
        int panelH = sceneH + 32;

        UiUtil.panel(previewX, bodyTop, previewW, panelH, 6, 0xFF4C3A78, 0xDD0F0820);
        UiUtil.drawScaled(">", previewX + 8, bodyTop + 8, 1f, UiUtil.PURPLE);
        UiUtil.drawScaled("Pré-visualização", previewX + 20, bodyTop + 7, 1.1f, UiUtil.PURPLE_LIGHT);

        int sx = previewX + (previewW - sceneW) / 2;
        int sy = bodyTop + 22;
        UiUtil.image("preview_scene", sx, sy, sceneW, sceneH, 0xFFFFFFFF);

        scissor(sx, sy, sceneW, sceneH);
        GlStateManager.pushMatrix();
        float s = Math.max(0.5f, (sceneW / 300f) * Settings.hudScale);
        GlStateManager.translate(sx + 4, sy + 4, 0f);
        GlStateManager.scale(s, s, 1f);
        int ly = 0;
        if (Settings.showFps) {
            fr.drawStringWithShadow("FPS: " + Minecraft.getDebugFPS(), 0f, ly, UiUtil.WHITE);
            ly += 11;
        }
        if (Settings.showCps) {
            fr.drawStringWithShadow("CPS: 0 | 0", 0f, ly, UiUtil.WHITE);
            ly += 11;
        }
        if (Settings.showKeys) {
            fr.drawStringWithShadow("W A S D", 0f, ly, UiUtil.WHITE);
            ly += 12;
        }
        if (Settings.showArmor) {
            for (int i = 0; i < 4; i++) {
                UiUtil.icon("shield", 0, ly - 1, 9, UiUtil.PURPLE_LIGHT);
                fr.drawStringWithShadow("100%", 13f, ly, UiUtil.WHITE);
                ly += 11;
            }
        }
        if (Settings.showPotions) {
            fr.drawStringWithShadow("Velocidade II  1:30", 0f, ly, 0xFF4ADE80);
        }
        GlStateManager.popMatrix();
        GL11.glDisable(GL11.GL_SCISSOR_TEST);

        UiUtil.drawScaled("MONSTER CLIENT", sx + sceneW - 4 - fr.getStringWidth("MONSTER CLIENT") * 0.75f, sy + 4, 0.75f, UiUtil.PURPLE_LIGHT);

        // cartão "Sobre"
        int ay = bodyTop + panelH + 6;
        int ah = bodyBottom - ay;
        if (ah >= 56) {
            UiUtil.panel(previewX, ay, previewW, ah, 6, 0xFF4C3A78, 0xDD0F0820);
            UiUtil.icon("star", previewX + 8, ay + 7, 12, UiUtil.PURPLE);
            UiUtil.drawScaled("Sobre o Monster Client", previewX + 24, ay + 8, 1.05f, UiUtil.PURPLE_LIGHT);
            List<?> lines = fr.listFormattedStringToWidth("Client leve feito para celular, com foco em desempenho e PvP.", previewW - 20);
            int maxLines = Math.max(1, (ah - 40) / 10);
            for (int i = 0; i < lines.size() && i < maxLines; i++) {
                fr.drawStringWithShadow((String) lines.get(i), previewX + 10, ay + 24 + i * 10, UiUtil.WHITE);
            }
            UiUtil.drawScaled("v" + MonsterClient.VERSION + " - Minecraft 1.8.9", previewX + 10, ay + ah - 13, 0.8f, UiUtil.GRAY);
        }
    }

    private void drawFooter() {
        if (!showStatus) return;
        int y = this.height - m - 22;
        UiUtil.panel(m, y, statusW, 22, 6, 0xFF3F2F66, 0xDD0F0820);
        boolean ok = status != null && System.currentTimeMillis() < statusUntil;
        if (ok) {
            UiUtil.icon("check", m + 8, y + 5, 12, 0xFF4ADE80);
            fr().drawStringWithShadow(fr().trimStringToWidth(status, statusW - 30), m + 24, y + 7, 0xFF4ADE80);
        } else {
            fr().drawStringWithShadow(fr().trimStringToWidth("As alterações são salvas automaticamente", statusW - 16), m + 8, y + 7, UiUtil.GRAY);
        }
    }

    // ------------------------------------------------------------------ toque

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == 1) {
            Settings.save();
            this.mc.displayGuiScreen(parent); // parent nulo = volta para o jogo
        } else if (button.id == 2) {
            Settings.reset();
            note("Configurações restauradas!");
        }
    }

    private boolean inList(int mx, int my) {
        return mx >= contentX && mx < contentX + contentW && my >= listTop() && my < listBottom();
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        if (mouseButton != 0) return;

        if (mouseX >= sideX && mouseX < sideX + sideW && mouseY >= bodyTop) {
            int step = sideItemH + sideGap;
            int i = (mouseY - bodyTop) / step;
            int rem = (mouseY - bodyTop) % step;
            if (i >= 0 && i < CAT_NAMES.length && rem < sideItemH && i != category) {
                category = i;
                buildRows();
            }
            return;
        }
        if (inList(mouseX, mouseY)) {
            int idx = rowIndexAt(mouseY);
            if (idx >= 0 && rows.get(idx).type == SLIDER
                    && mouseX >= trackX0() - 8 && mouseX <= trackX1() + 8) {
                pressMode = SLIDE;
                setSlider(mouseX);
                return;
            }
            pressMode = LIST;
            dragged = false;
            pressY = mouseY;
            scrollAtPress = scroll;
        }
    }

    private void setSlider(int mouseX) {
        float t = (mouseX - trackX0()) / (float) (trackX1() - trackX0());
        if (t < 0f) t = 0f;
        if (t > 1f) t = 1f;
        float v = 0.5f + t * 1.5f;
        v = Math.round(v * 20f) / 20f; // passos de 5%
        Settings.hudScale = v;
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
        super.mouseClickMove(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
        if (pressMode == SLIDE) {
            setSlider(mouseX);
        } else if (pressMode == LIST) {
            int d = pressY - mouseY;
            if (Math.abs(d) > 4) dragged = true;
            if (dragged) {
                scroll = scrollAtPress + d;
                clampScroll();
            }
        }
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        super.mouseReleased(mouseX, mouseY, state);
        if (state != 0) return;
        if (pressMode == SLIDE) {
            Settings.save();
            note("Configurações aplicadas com sucesso!");
        } else if (pressMode == LIST && !dragged && inList(mouseX, mouseY)) {
            int idx = rowIndexAt(mouseY);
            if (idx >= 0) {
                Row r = rows.get(idx);
                if (r.type == TOGGLE || r.type == ACTION || r.type == CYCLE) {
                    r.action.run();
                    Settings.applyPerf = true;
                    Settings.save();
                    if (r.type != ACTION) note("Configurações aplicadas com sucesso!");
                }
            }
        }
        pressMode = NONE;
        dragged = false;
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0) {
            scroll -= Math.signum(wheel) * 20f;
            clampScroll();
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == Keyboard.KEY_ESCAPE) {
            Settings.save();
            this.mc.displayGuiScreen(parent);
        }
    }

    @Override
    public void onGuiClosed() {
        Settings.save();
    }
}
