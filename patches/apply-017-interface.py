from pathlib import Path
import re

root = Path("proj")
screen = root / "src/main/java/com/monsterclient/MonsterSettingsScreen.java"
s = screen.read_text(encoding="utf-8")

def section(start, end, replacement):
    global s
    a = s.index(start)
    b = s.index(end, a)
    s = s[:a] + replacement + s[b:]

s = s.replace(
    'private static final String[] CAT_NAMES = {"Geral", "PvP", "HUD", "Visual", "Desempenho", "Mods", "Avançado"};',
    'private static final String[] CAT_NAMES = {"Interface", "HUD", "Jogabilidade", "Desempenho", "Visual", "Outros"};')
s = s.replace(
    'private static final String[] CAT_ICONS = {"gear", "swords", "monitor", "palette", "chart", "puzzle", "wrench"};',
    'private static final String[] CAT_ICONS = {"gear", "monitor", "runner", "chart", "palette", "wrench"};')

section('    private void buildRows() {', '    // ------------------------------------------------------------------ layout', '''    private void buildRows() {
        rows.clear();
        switch (category) {
            case 0:
                rows.add(header("Menu")); rows.add(tMenu()); rows.add(tServers()); rows.add(tMenuAnim());
                rows.add(header("Partículas")); rows.add(tParticles()); rows.add(cParticles());
                rows.add(header("FPS e CPS")); rows.add(tFps()); rows.add(tCps());
                break;
            case 1:
                rows.add(header("Elementos do HUD"));
                rows.add(tKeys()); rows.add(tArmor()); rows.add(tPotions()); rows.add(tMonitor());
                rows.add(slider()); rows.add(editHudRow());
                break;
            case 2:
                rows.add(header("Movimento"));
                rows.add(tSprint()); rows.add(tZoom()); rows.add(tZoomToggle()); rows.add(tFreelook());
                rows.add(header("Combate")); rows.add(tHitDelay()); rows.add(tHurt());
                break;
            case 3:
                rows.add(header("Perfil de desempenho"));
                rows.add(cProfile()); rows.add(cMaxFps()); rows.add(cRenderDist()); rows.add(cMenuFps());
                rows.add(header("Otimizações")); rows.add(tCull()); rows.add(cCullDist());
                rows.add(toggle("Gráficos rápidos", "monitor", () -> Settings.fastGraphics, () -> Settings.fastGraphics = !Settings.fastGraphics));
                rows.add(toggle("Sem sombra de entidades", "sun", () -> Settings.noShadows, () -> Settings.noShadows = !Settings.noShadows));
                rows.add(toggle("Sem balanço de câmera", "runner", () -> Settings.noBobbing, () -> Settings.noBobbing = !Settings.noBobbing));
                break;
            case 4:
                rows.add(header("Aparência"));
                rows.add(tFullbright()); rows.add(tMenu()); rows.add(tServers()); rows.add(tParticles()); rows.add(tMenuAnim());
                rows.add(info("Fundo do menu: background.png em .minecraft/config/monsterclient."));
                break;
            default:
                rows.add(header("Monster Client"));
                rows.add(info("MONSTER CLIENT v" + MonsterClient.VERSION + " - Minecraft 1.8.9 Forge"));
                rows.add(info("Arquivo: .minecraft/config/monsterclient.properties"));
                rows.add(info("Diagnóstico: " + Diag.summary()));
                rows.add(action("Restaurar padrão", "wrench", new Runnable() {
                    @Override public void run() { Settings.reset(); note("Configurações restauradas!"); }
                }));
                break;
        }
        scroll = 0f;
    }

''')

section('    @Override\n    public void initGui() {', '    private int listLeft()', '''    @Override
    public void initGui() {
        this.buttonList.clear();
        // A GUI do Minecraft usa coordenadas escaladas. Limites menores evitam
        // que o painel vire uma tela maximizada em monitores/resoluções grandes.
        uiWidth = Math.max(300, Math.min(470, (int)(this.width * 0.62F)));
        uiHeight = Math.max(220, Math.min(300, (int)(this.height * 0.88F)));
        offsetX = (this.width - uiWidth) / 2;
        offsetY = (this.height - uiHeight) / 2;
        compact = uiHeight < 340;
        headerH = compact ? 52 : 72;
        bodyTop = m + headerH + 4;
        bodyBottom = uiHeight - m - footerH - 4;
        showPreview = false;
        showLabels = true;
        sideW = uiWidth < 520 ? 104 : 142;
        sideX = m;
        sideItemH = compact ? 25 : 34;
        int gap = 8;
        contentX = sideX + sideW + gap;
        previewW = 0;
        previewX = 0;
        contentW = uiWidth - m - contentX;
        int total = uiWidth - 2 * m;
        int saveW = total >= 520 ? 140 : Math.max(80, (total - 6) / 2);
        int restoreW = total >= 520 ? 130 : saveW;
        statusW = total >= 520 ? total - saveW - restoreW - 12 : 0;
        showStatus = total >= 520;
        int by = uiHeight - m - 22;
        this.buttonList.add(new MonsterButton(1, uiWidth - m - saveW, by, saveW, 22, "Salvar e fechar"));
        this.buttonList.add(new MonsterButton(2, uiWidth - m - saveW - 6 - restoreW, by, restoreW, 22, "Restaurar padrão"));
        buildRows();
    }

''')

section('    private void drawHeader() {', '    private void drawSidebar(', '''    private void drawHeader() {
        FontRenderer fr = fr();
        int logo = compact ? 22 : 32;
        UiUtil.image("crown", m + 10, m + (headerH - logo) / 2, logo, logo, 0xFFFFFFFF);
        float scale = compact ? 1.5f : 2.25f;
        float x = m + logo + 22;
        float y = m + (compact ? 12 : 17);
        UiUtil.drawScaled("MONSTER", x, y, scale, UiUtil.WHITE);
        float bx = x + fr.getStringWidth("MONSTER") * scale + 8;
        UiUtil.drawScaled("CLIENT", bx, y, scale, 0xFFD42BFF);
        UiUtil.drawScaled("Jogue melhor. Seja lendário.", x + 2, y + (compact ? 17 : 25), 0.85f, UiUtil.PURPLE_LIGHT);
        String version = "v" + MonsterClient.VERSION;
        UiUtil.panel(uiWidth - m - 72, m + 8, 68, 22, 6, 0xFF8E20FF, 0xAA100719);
        UiUtil.drawCenteredScaled(version, uiWidth - m - 38, m + 15, 0.8f, UiUtil.PURPLE_LIGHT);
        int lineY = m + headerH - 2;
        drawRect(m, lineY, uiWidth - m, lineY + 2, 0xFF9B20FF);
    }

''')

s = s.replace('drawRect(0, 0, this.width, this.height, 0x5505000D);',
              'drawRect(0, 0, this.width, this.height, 0x3305000D);')
s = s.replace('UiUtil.panel(0, 0, uiWidth, uiHeight, 10, 0xFF986BFF, 0xD90A0712);',
              'UiUtil.panel(0, 0, uiWidth, uiHeight, 10, 0xFF9B22FF, 0xB8080612);')
s = s.replace('sel ? 0xFFB69AFF : hover ? 0xFF67439E : 0xFF33234F,\n                    sel ? 0xFF352052 : hover ? 0xFF211431 : 0xCC100A1D',
              'sel ? 0xFFD12BFF : hover ? 0xFF8A2BE2 : 0xFF33234F,\n                    sel ? 0xFF45106E : hover ? 0xFF211431 : 0xAA100719')
s = s.replace('UiUtil.panel(contentX, bodyTop, contentW, bodyBottom - bodyTop, 8, 0xFF6847A4, 0xE6090610);',
              'UiUtil.panel(contentX, bodyTop, contentW, bodyBottom - bodyTop, 8, 0xFF8E20FF, 0xA6080610);')
s = s.replace('hover ? 0xFF7652B6 : 0xFF33234F, hover ? 0xFF26183D : 0xCC120B20',
              'hover ? 0xFF8B2BCE : 0xFF33234F, hover ? 0xBB26103D : 0x99120B20')
s = s.replace('hover ? 0xFF2A1850 : 0xAA170D2C',
              'hover ? 0xCC2A1850 : 0x88170D2C')

screen.write_text(s, encoding="utf-8")

# Atualização de versão consistente em todos os metadados do mod.
client = root / "src/main/java/com/monsterclient/MonsterClient.java"
c = client.read_text(encoding="utf-8").replace('version = "0.1.6"', 'version = "0.1.7"').replace('VERSION = "0.1.6"', 'VERSION = "0.1.7"')
client.write_text(c, encoding="utf-8")
gradle = root / "build.gradle.kts"
gradle.write_text(gradle.read_text(encoding="utf-8").replace('version = "0.1.6"', 'version = "0.1.7"'), encoding="utf-8")
info = root / "src/main/resources/mcmod.info"
if info.exists():
    info.write_text(info.read_text(encoding="utf-8").replace("0.1.6", "0.1.7"), encoding="utf-8")
print("Monster Client 0.1.7 interface applied")
