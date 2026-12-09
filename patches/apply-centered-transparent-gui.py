from pathlib import Path

p = Path("proj/src/main/java/com/monsterclient/MonsterSettingsScreen.java")
s = p.read_text(encoding="utf-8")

def replace(old, new):
    global s
    if new in s:
        return
    if old not in s:
        raise SystemExit("Trecho da Click GUI não encontrado: " + old[:90])
    s = s.replace(old, new, 1)

replace("    private int statusW;\n",
"""    private int statusW;
    // Área da janela flutuante, centralizada sobre o jogo.
    private int uiWidth, uiHeight, offsetX, offsetY;
""")
replace("""    public void initGui() {
        this.buttonList.clear();
        compact = this.height < 260;
        headerH = compact ? 26 : 58;
        bodyTop = m + headerH + 4;
        bodyBottom = this.height - m - footerH - 4;
        showPreview = this.width >= 560;

        if (this.width >= 340) {""",
"""    public void initGui() {
        this.buttonList.clear();
        uiWidth = Math.max(180, Math.min(920, this.width - 24));
        uiHeight = Math.max(150, Math.min(560, this.height - 24));
        offsetX = (this.width - uiWidth) / 2;
        offsetY = (this.height - uiHeight) / 2;
        compact = uiHeight < 260;
        headerH = compact ? 26 : 58;
        bodyTop = m + headerH + 4;
        bodyBottom = uiHeight - m - footerH - 4;
        showPreview = uiWidth >= 560;

        if (uiWidth >= 340) {""")
replace("previewW = Math.min(290, (int) ((this.width - 2 * m - sideW - 2 * gap) * 0.38f));\n            previewX = this.width - m - previewW;",
        "previewW = Math.min(290, (int) ((uiWidth - 2 * m - sideW - 2 * gap) * 0.38f));\n            previewX = uiWidth - m - previewW;")
replace("contentW = this.width - m - contentX;", "contentW = uiWidth - m - contentX;")
replace("int total = this.width - 2 * m;", "int total = uiWidth - 2 * m;")
replace("""int by = this.height - m - 22;
        this.buttonList.add(new MonsterButton(1, this.width - m - saveW, by, saveW, 22, "Salvar e fechar"));
        this.buttonList.add(new MonsterButton(2, this.width - m - saveW - 6 - restoreW, by, restoreW, 22, "Restaurar padrão"));""",
"""int by = uiHeight - m - 22;
        this.buttonList.add(new MonsterButton(1, uiWidth - m - saveW, by, saveW, 22, "Salvar e fechar"));
        this.buttonList.add(new MonsterButton(2, uiWidth - m - saveW - 6 - restoreW, by, restoreW, 22, "Restaurar padrão"));""")
replace("GL11.glScissor((int) (x * sx), (int) ((this.height - (y + h)) * sy), (int) (w * sx), (int) (h * sy));",
        "GL11.glScissor((int) ((x + offsetX) * sx), (int) ((this.height - (y + offsetY + h)) * sy), (int) (w * sx), (int) (h * sy));")
replace("""    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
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
    }""",
"""    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        // Mantém o mundo/menu visível e aplica apenas um véu escuro muito leve.
        drawRect(0, 0, this.width, this.height, 0x5505000D);
        int localMouseX = mouseX - offsetX;
        int localMouseY = mouseY - offsetY;
        GlStateManager.pushMatrix();
        GlStateManager.translate(offsetX, offsetY, 0.0F);
        // Janela flutuante translúcida com contorno violeta.
        UiUtil.panel(0, 0, uiWidth, uiHeight, 10, 0xFF986BFF, 0xD90A0712);
        UiUtil.roundedRect(2, 2, uiWidth - 4, 2, 1, 0xFFBDA1FF);
        clampScroll();
        drawHeader();
        drawSidebar(localMouseX, localMouseY);
        drawList(localMouseX, localMouseY);
        if (showPreview) drawPreview();
        drawFooter();
        super.drawScreen(localMouseX, localMouseY, partialTicks);
        GlStateManager.popMatrix();
    }""")
replace("drawRect(m, lineY, this.width - m, lineY + 1, 0xFF38245F);\n        drawRect(m, lineY, Math.min(this.width - m, m + 54), lineY + 2, UiUtil.PURPLE);\n        if (this.width > 420) {",
        "drawRect(m, lineY, uiWidth - m, lineY + 1, 0xFF38245F);\n        drawRect(m, lineY, Math.min(uiWidth - m, m + 54), lineY + 2, UiUtil.PURPLE);\n        if (uiWidth > 420) {")
replace("int bx = this.width - m - badgeW;", "int bx = uiWidth - m - badgeW;")
replace("int y = this.height - m - 22;", "int y = uiHeight - m - 22;")
replace("""    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);""",
"""    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        mouseX -= offsetX;
        mouseY -= offsetY;
        super.mouseClicked(mouseX, mouseY, mouseButton);""")
replace("""    protected void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
        super.mouseClickMove(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);""",
"""    protected void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
        mouseX -= offsetX;
        mouseY -= offsetY;
        super.mouseClickMove(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);""")
replace("""    protected void mouseReleased(int mouseX, int mouseY, int state) {
        super.mouseReleased(mouseX, mouseY, state);""",
"""    protected void mouseReleased(int mouseX, int mouseY, int state) {
        mouseX -= offsetX;
        mouseY -= offsetY;
        super.mouseReleased(mouseX, mouseY, state);""")


# Refinamento visual para aproximar a Click GUI da referência aprovada:
# transparência real nos cartões internos, sem perder contraste do texto.
for old, new in [
    ("0xD90A0712", "0xB80A0712"),
    ("0xE6090610", "0xB8090610"),
    ("0xCC120B20", "0xA6120B20"),
    ("0xCC170D2B", "0xB8170D2B"),
    ("0xEE150C28", "0xB8150C28"),
    ("0xDD0F0820", "0xA80F0820"),
    ("0xFF33234F", "0xCC211832"),
    ("0xFF26183D", "0xCC1C122B"),
    ("0xFF211431", "0xB81A1028"),
    ("0xAA170D2C", "0x99170D2C"),
    ("0xFF2A1850", "0xCC2A1850"),
]:
    s = s.replace(old, new)

# Cabeçalho com faixa discreta, mantendo o logo e a identidade violeta.
old_header = """        int lineY = bodyTop - 3;
        drawRect(m, lineY, uiWidth - m, lineY + 1, 0xFF38245F);"""
new_header = """        int lineY = bodyTop - 3;
        drawRect(m, m + headerH - 2, uiWidth - m, m + headerH - 1, 0x553A2460);
        drawRect(m, lineY, uiWidth - m, lineY + 1, 0xFF38245F);"""
if old_header in s and new_header not in s:
    s = s.replace(old_header, new_header, 1)

p.write_text(s, encoding="utf-8")
print("Click GUI centralizada e translúcida aplicada.")
