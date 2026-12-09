from pathlib import Path

ROOT = Path("proj")
def replace(path, old, new):
    p = ROOT / path
    text = p.read_text(encoding="utf-8")
    if new in text:
        return
    if old not in text:
        raise SystemExit("Trecho da interface não encontrado: " + path + " :: " + old[:70])
    p.write_text(text.replace(old, new, 1), encoding="utf-8")

replace("src/main/java/com/monsterclient/MonsterSettingsScreen.java",
'''        if (!compact) {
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
        }''',
'''        // Cabeçalho horizontal: libera espaço para as opções e mantém a identidade Monster.
        int logoSize = compact ? 18 : 26;
        int logoY = compact ? m + 1 : m + 4;
        UiUtil.image("crown", m + 2, logoY, logoSize, logoSize, 0xFFFFFFFF);
        float scale = compact ? 1.35f : 1.85f;
        float brandX = m + logoSize + 10;
        float brandY = compact ? m + 5 : m + 7;
        UiUtil.drawScaled(a, brandX, brandY, scale, UiUtil.WHITE);
        UiUtil.drawScaled(b, brandX + fr.getStringWidth(a) * scale, brandY, scale, UiUtil.PURPLE_LIGHT);
        String subtitle = compact ? "CONFIGURAÇÕES  /  1.8.9" : "PVP CLIENT  •  PERFORMANCE  •  PERSONALIZAÇÃO";
        UiUtil.drawScaled(subtitle, brandX + 1, brandY + (compact ? 13 : 19), compact ? 0.68f : 0.78f, UiUtil.GRAY);
        int lineY = bodyTop - 3;
        drawRect(m, lineY, this.width - m, lineY + 1, 0xFF38245F);
        drawRect(m, lineY, Math.min(this.width - m, m + 54), lineY + 2, UiUtil.PURPLE);
        if (this.width > 420) {
            String current = CAT_NAMES[Math.max(0, Math.min(category, CAT_NAMES.length - 1))].toUpperCase();
            int badgeW = fr.getStringWidth(current) + 22;
            int bx = this.width - m - badgeW;
            int by = compact ? m + 4 : m + 10;
            UiUtil.panel(bx, by, badgeW, compact ? 18 : 22, 6, 0xFF6844A5, 0xCC170D2B);
            UiUtil.drawCenteredScaled(current, bx + badgeW / 2f, by + (compact ? 5 : 7), 0.78f, UiUtil.PURPLE_LIGHT);
        }''')

replace("src/main/java/com/monsterclient/MonsterSettingsScreen.java",
'''            UiUtil.panel(sideX, y, sideW, sideItemH, 6,
                    sel ? UiUtil.PURPLE_LIGHT : 0xFF3F2F66,
                    sel ? 0xFF6D28D9 : hover ? 0xEE2A1850 : 0xEE150C28);''',
'''            UiUtil.panel(sideX, y, sideW, sideItemH, 7,
                    sel ? 0xFFB69AFF : hover ? 0xFF67439E : 0xFF33234F,
                    sel ? 0xFF352052 : hover ? 0xFF211431 : 0xCC100A1D);
            if (sel) UiUtil.roundedRect(sideX + 2, y + 5, 3, sideItemH - 10, 2, UiUtil.PURPLE_LIGHT);''')

replace("src/main/java/com/monsterclient/MonsterSettingsScreen.java",
'''UiUtil.roundedRect(lx, y, lw, h - 3, 5, hover ? 0xFF2A1850 : 0xAA170D2C);''',
'''UiUtil.panel(lx, y, lw, h - 3, 6, hover ? 0xFF7652B6 : 0xFF33234F, hover ? 0xFF26183D : 0xCC120B20);''')

replace("src/main/java/com/monsterclient/MonsterSettingsScreen.java",
'''UiUtil.panel(contentX, bodyTop, contentW, bodyBottom - bodyTop, 6, 0xFF4C3A78, 0xDD0F0820);''',
'''UiUtil.panel(contentX, bodyTop, contentW, bodyBottom - bodyTop, 8, 0xFF6847A4, 0xE6090610);''')
replace("src/main/java/com/monsterclient/MonsterSettingsScreen.java",
'''UiUtil.panel(previewX, bodyTop, previewW, panelH, 6, 0xFF4C3A78, 0xDD0F0820);''',
'''UiUtil.panel(previewX, bodyTop, previewW, panelH, 8, 0xFF6847A4, 0xE6090610);''')
replace("src/main/java/com/monsterclient/MonsterSettingsScreen.java",
'''UiUtil.panel(previewX, ay, previewW, ah, 6, 0xFF4C3A78, 0xDD0F0820);''',
'''UiUtil.panel(previewX, ay, previewW, ah, 8, 0xFF6847A4, 0xE6090610);''')

replace("src/main/java/com/monsterclient/MonsterSettingsScreen.java",
'''            ly += 11;
            ly += 11;
''',
'''            ly += 11;
''')

replace("src/main/java/com/monsterclient/UiUtil.java",
'''    public static final int PURPLE = 0xFF8B5CF6;
    public static final int PURPLE_DARK = 0xFF5B34B8;
    public static final int PURPLE_LIGHT = 0xFFC4B5FD;
    public static final int PANEL = 0xAA120A22;
    public static final int WHITE = 0xFFFFFFFF;
    public static final int GRAY = 0xFFA79CC4;''',
'''    public static final int PURPLE = 0xFF9B6BFF;
    public static final int PURPLE_DARK = 0xFF6338C8;
    public static final int PURPLE_LIGHT = 0xFFD8C7FF;
    public static final int PANEL = 0xE6100A1B;
    public static final int WHITE = 0xFFF8F5FF;
    public static final int GRAY = 0xFFAAA0BD;''')

replace("src/main/java/com/monsterclient/UiUtil.java",
'''        roundedRect(x, y, 26, 12, 6, on ? PURPLE : 0xFF3A3050);
        roundedRect(on ? x + 15 : x + 1, y + 1, 10, 10, 5, WHITE);''',
'''        roundedRect(x, y, 28, 14, 7, on ? PURPLE_DARK : 0xFF393044);
        if (on) roundedRect(x + 1, y + 1, 26, 12, 6, 0xFF7042D8);
        roundedRect(on ? x + 17 : x + 1, y + 2, 10, 10, 5, WHITE);''')

print("Redesign visual da interface aplicado.")
