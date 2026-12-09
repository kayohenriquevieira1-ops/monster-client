from pathlib import Path

HERE = Path(__file__).resolve().parent.parent
ROOT = HERE if (HERE / "build.gradle.kts").exists() else HERE / "proj"

def edit(path, old, new):
    p = ROOT / path
    s = p.read_text(encoding="utf-8")
    if old not in s:
        raise SystemExit("Trecho esperado não encontrado: " + path + " :: " + old[:60])
    p.write_text(s.replace(old, new), encoding="utf-8")

edit("src/main/java/com/monsterclient/Settings.java",
'''    public static boolean viewModelEnabled = true;
    public static float viewModelScale = 0.8f;
''', '''    public static boolean oldAnimations = true;
''')
edit("src/main/java/com/monsterclient/Settings.java",
'''        viewModelEnabled = true;
        viewModelScale = 0.8f;
''', '''        oldAnimations = true;
''')
edit("src/main/java/com/monsterclient/Settings.java",
'''        viewModelEnabled = bool(p, "viewModelEnabled", viewModelEnabled);
        viewModelScale = flt(p, "viewModelScale", viewModelScale, 0.3f, 1.0f);
''', '''        oldAnimations = bool(p, "oldAnimations", oldAnimations);
''')
edit("src/main/java/com/monsterclient/Settings.java",
'''        p.setProperty("viewModelEnabled", String.valueOf(viewModelEnabled));
        p.setProperty("viewModelScale", String.valueOf(viewModelScale));
''', '''        p.setProperty("oldAnimations", String.valueOf(oldAnimations));
''')

edit("src/main/java/com/monsterclient/MonsterSettingsScreen.java",
'''    private static final float[] VIEW_OPTS = {1.0f, 0.9f, 0.8f, 0.7f, 0.6f, 0.5f};
''', "")
edit("src/main/java/com/monsterclient/MonsterSettingsScreen.java",
'''    private static Row tViewModel() { return toggle("View Model (item menor na mão)", "swords", () -> Settings.viewModelEnabled, () -> Settings.viewModelEnabled = !Settings.viewModelEnabled); }
''', "")
edit("src/main/java/com/monsterclient/MonsterSettingsScreen.java",
'''    private static Row cViewScale() { return cycle("Tamanho do item na mão", "expand", () -> Math.round(Settings.viewModelScale * 100) + "%", () -> Settings.viewModelScale = nextFloat(VIEW_OPTS, Settings.viewModelScale)); }
''', "")
edit("src/main/java/com/monsterclient/MonsterSettingsScreen.java",
'''rows.add(tSprint()); rows.add(tZoom()); rows.add(tZoomToggle()); rows.add(tHurt()); rows.add(tViewModel());''',
'''rows.add(tSprint()); rows.add(tZoom()); rows.add(tZoomToggle()); rows.add(tHurt());''')
edit("src/main/java/com/monsterclient/MonsterSettingsScreen.java",
'''                rows.add(header("Item na mão"));
                rows.add(tViewModel()); rows.add(cViewScale());''',
'''                // Old Animations temporariamente desativadas para manter ItemRenderer vanilla.''')
edit("src/main/java/com/monsterclient/MonsterSettingsScreen.java",
'''rows.add(tSprint()); rows.add(tZoom()); rows.add(tHurt()); rows.add(tViewModel());''',
'''rows.add(tSprint()); rows.add(tZoom()); rows.add(tHurt());''')

edit("src/main/java/com/monsterclient/MonsterClient.java", 'version = "0.1.3"', 'version = "0.1.5"')
edit("src/main/java/com/monsterclient/MonsterClient.java", 'VERSION = "0.1.3"', 'VERSION = "0.1.5"')
edit("src/main/java/com/monsterclient/MonsterClient.java",
'''        MinecraftForge.EVENT_BUS.register(new ViewModel());
''', "")
(ROOT / "src/main/java/com/monsterclient/ViewModel.java").unlink(missing_ok=True)

edit("build.gradle.kts", 'version = "0.1.3"', 'version = "0.1.5"')
with (ROOT / "build.gradle.kts").open("a", encoding="utf-8") as f:
    f.write('''

tasks.jar {
    manifest {
        attributes(
            "FMLCorePlugin" to "com.monsterclient.core.MonsterCorePlugin",
            "FMLCorePluginContainsFMLMod" to "true"
        )
    }
}
''')

(ROOT / "src/main/java/com/monsterclient/OldAnimations.java").write_text(r'''package com.monsterclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.util.MathHelper;

public final class OldAnimations {
    private OldAnimations() { }

    public static void applyBlockTransformations(ItemRenderer renderer, float partialTicks) {
        EntityPlayerSP player = Minecraft.getMinecraft().thePlayer;
        if (!Settings.oldAnimations || player == null) {
            vanillaBlockPose();
            return;
        }
        float swing = player.getSwingProgress(partialTicks);
        float swingSin = MathHelper.sin(swing * (float) Math.PI);
        float swingRootSin = MathHelper.sin(MathHelper.sqrt_float(swing) * (float) Math.PI);
        GlStateManager.translate(-0.5F, 0.2F, 0.0F);
        GlStateManager.rotate(30.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(-80.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotate(60.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.translate(-0.10F * swingRootSin, 0.035F * swingSin, 0.0F);
        GlStateManager.rotate(-16.0F * swingRootSin, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(10.0F * swingSin, 1.0F, 0.0F, 0.0F);
    }

    public static void applySwingTransformations(float progress) {
        float root = MathHelper.sqrt_float(progress);
        float f = -0.4F * MathHelper.sin(root * (float) Math.PI);
        float f1 = 0.2F * MathHelper.sin(root * (float) Math.PI * 2.0F);
        float f2 = -0.2F * MathHelper.sin(progress * (float) Math.PI);
        GlStateManager.translate(f, f1, f2);
        if (Settings.oldAnimations) {
            float swing = MathHelper.sin(progress * (float) Math.PI);
            float swingRoot = MathHelper.sin(root * (float) Math.PI);
            GlStateManager.rotate(-12.0F * swing, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(-18.0F * swingRoot, 0.0F, 0.0F, 1.0F);
            GlStateManager.rotate(-35.0F * swingRoot, 1.0F, 0.0F, 0.0F);
        }
    }

    private static void vanillaBlockPose() {
        GlStateManager.translate(-0.5F, 0.2F, 0.0F);
        GlStateManager.rotate(30.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(-80.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotate(60.0F, 0.0F, 1.0F, 0.0F);
    }
}
''', encoding="utf-8")

core = ROOT / "src/main/java/com/monsterclient/core"
core.mkdir(parents=True, exist_ok=True)
(core / "MonsterCorePlugin.java").write_text(r'''package com.monsterclient.core;

import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;
import java.util.Map;

@IFMLLoadingPlugin.Name("MonsterClientCore")
@IFMLLoadingPlugin.MCVersion("1.8.9")
@IFMLLoadingPlugin.TransformerExclusions({"com.monsterclient.core"})
public class MonsterCorePlugin implements IFMLLoadingPlugin {
    @Override public String[] getASMTransformerClass() { return new String[] {"com.monsterclient.core.MonsterTransformer"}; }
    @Override public String getModContainerClass() { return null; }
    @Override public String getSetupClass() { return null; }
    @Override public void injectData(Map<String, Object> data) { }
    @Override public String getAccessTransformerClass() { return null; }
}
''', encoding="utf-8")

(core / "MonsterTransformer.java").write_text(r'''package com.monsterclient.core;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;
import net.minecraft.launchwrapper.IClassTransformer;
import net.minecraftforge.fml.common.asm.transformers.deobf.FMLDeobfuscatingRemapper;

public class MonsterTransformer implements IClassTransformer {
    private static final String SETTINGS = "com/monsterclient/Settings";
    private static final String OLD = "com/monsterclient/OldAnimations";

    @Override
    public byte[] transform(String name, String transformedName, byte[] bytes) {
        if (bytes == null || transformedName == null) return bytes;
        try {
            if ("net.minecraft.client.renderer.EntityRenderer".equals(transformedName)) return patchCamera(bytes);
            // ItemRenderer não é transformado: evita VerifyError de stackmap no Java 8.
        } catch (Throwable error) {
            System.err.println("[Monster Client] Transformer skipped: " + error.getClass().getSimpleName());
        }
        return bytes;
    }

    private byte[] patchCamera(byte[] bytes) {
        ClassNode cn = new ClassNode();
        new ClassReader(bytes).accept(cn, 0);
        for (MethodNode m : cn.methods) {
            if (matches(m.name, cn.name, "hurtCameraEffect", "func_78482_e") && "(F)V".equals(m.desc)) {
                LabelNode vanilla = new LabelNode();
                InsnList head = new InsnList();
                head.add(new FieldInsnNode(Opcodes.GETSTATIC, SETTINGS, "hurtCamOff", "Z"));
                head.add(new JumpInsnNode(Opcodes.IFEQ, vanilla));
                head.add(new InsnNode(Opcodes.RETURN));
                head.add(vanilla);
                head.add(new FrameNode(Opcodes.F_SAME, 0, null, 0, null));
                m.instructions.insert(head);
                ClassWriter cw = new ClassWriter(ClassWriter.COMPUTE_MAXS);
                cn.accept(cw);
                return cw.toByteArray();
            }
        }
        return bytes;
    }

    private byte[] patchItems(byte[] bytes) {
        ClassNode cn = new ClassNode();
        new ClassReader(bytes).accept(cn, 0);
        boolean changed = false;
        for (MethodNode m : cn.methods) {
            if (!matches(m.name, cn.name, "renderItemInFirstPerson", "func_78440_a") || !"(F)V".equals(m.desc)) continue;
            for (AbstractInsnNode n = m.instructions.getFirst(); n != null; ) {
                AbstractInsnNode next = n.getNext();
                if (n instanceof MethodInsnNode) {
                    MethodInsnNode call = (MethodInsnNode) n;
                    if (matches(call.name, call.owner, "doBlockTransformations", "func_178103_d") && "()V".equals(call.desc)) {
                        InsnList args = new InsnList();
                        args.add(new VarInsnNode(Opcodes.ALOAD, 0));
                        args.add(new VarInsnNode(Opcodes.FLOAD, 1));
                        args.add(new MethodInsnNode(Opcodes.INVOKESTATIC, OLD, "applyBlockTransformations", "(Lnet/minecraft/client/renderer/ItemRenderer;F)V", false));
                        m.instructions.insertBefore(n, args);
                        m.instructions.remove(n);
                        changed = true;
                    } else if (matches(call.name, call.owner, "doItemUsedTransformations", "func_178105_d") && "(F)V".equals(call.desc)) {
                        m.instructions.set(n, new MethodInsnNode(Opcodes.INVOKESTATIC, OLD, "applySwingTransformations", "(F)V", false));
                        changed = true;
                    }
                }
                n = next;
            }
            break;
        }
        if (!changed) return bytes;
        ClassWriter cw = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        cn.accept(cw);
        return cw.toByteArray();
    }

    private boolean matches(String name, String owner, String mcp, String srg) {
        if (mcp.equals(name) || srg.equals(name)) return true;
        try {
            String mapped = FMLDeobfuscatingRemapper.INSTANCE.mapMethodName(owner, name, "(F)V");
            if (mcp.equals(mapped) || srg.equals(mapped)) return true;
        } catch (Throwable ignored) { }
        try {
            String mapped = FMLDeobfuscatingRemapper.INSTANCE.mapMethodName(owner, name, "()V");
            return mcp.equals(mapped) || srg.equals(mapped);
        } catch (Throwable ignored) { }
        return false;
    }
}
''', encoding="utf-8")

# Perfil A55: foco em estabilidade térmica e FPS consistente em PvP.
settings_path = ROOT / "src/main/java/com/monsterclient/Settings.java"
settings_text = settings_path.read_text(encoding="utf-8")
settings_text = settings_text.replace("public static int cullDist = 48;", "public static int cullDist = 32;")
settings_text = settings_text.replace("public static int maxFps = 0;", "public static int maxFps = 90;")
settings_text = settings_text.replace("public static int renderDist = 0;", "public static int renderDist = 6;")
settings_text = settings_text.replace("public static int menuFps = 30;", "public static int menuFps = 20;")
profile_one_old = """} else if (p == 1) {
            performanceMode = true;
            entityCulling = true;
            cullDist = 48;
            maxFps = 0;
            renderDist = 0;
            particleLevel = 2;
            menuFps = 30;
            menuParticles = true;
            menuAnim = true;"""
profile_one_new = """} else if (p == 1) {
            performanceMode = true;
            entityCulling = true;
            cullDist = 32;
            maxFps = 90;
            renderDist = 6;
            particleLevel = 2;
            menuFps = 20;
            menuParticles = false;
            menuAnim = false;"""
if profile_one_old not in settings_text:
    raise SystemExit("Perfil Desempenho original não encontrado")
settings_text = settings_text.replace(profile_one_old, profile_one_new)
settings_path.write_text(settings_text, encoding="utf-8")

features_path = ROOT / "src/main/java/com/monsterclient/Features.java"
features_text = features_path.read_text(encoding="utf-8")
raycast = """            } else if (d > 144.0 && !player.canEntityBeSeen(e)) {
                HIDDEN.add(e.getEntityId());
            }"""
if raycast not in features_text:
    raise SystemExit("Trecho de raycast do Entity Culling não encontrado")
features_path.write_text(features_text.replace(raycast, "            }"), encoding="utf-8")

(ROOT / "src/main/java/com/monsterclient/OldAnimations.java").unlink(missing_ok=True)

# Módulos HUD adicionais para a versão mobile 0.2.0.
edit("src/main/java/com/monsterclient/Settings.java",
'''    public static final float[] DEF_X = {0f, 0f, 0f, 1f, 1f};
    public static final float[] DEF_Y = {0f, 0.12f, 0.40f, 0.45f, 0f};''',
'''    public static final float[] DEF_X = {0f, 0f, 0f, 1f, 1f, 0f, 0f, 0f, 0f, 1f};
    public static final float[] DEF_Y = {0f, 0.12f, 0.40f, 0.45f, 0f, 0.20f, 0.28f, 0.36f, 0.44f, 0.08f};''')
edit("src/main/java/com/monsterclient/Settings.java",
'''    public static boolean showMonitor = false;
    public static float hudScale = 1.0f;''',
'''    public static boolean showMonitor = false;
    public static boolean showCoordinates = false;
    public static boolean showPing = true;
    public static boolean showSpeed = false;
    public static boolean showTime = false;
    public static boolean showServerAddress = false;
    public static float hudScale = 1.0f;''')
edit("src/main/java/com/monsterclient/Settings.java",
'''        showMonitor = false;
        hudScale = 1.0f;''',
'''        showMonitor = false;
        showCoordinates = false;
        showPing = true;
        showSpeed = false;
        showTime = false;
        showServerAddress = false;
        hudScale = 1.0f;''')
edit("src/main/java/com/monsterclient/Settings.java",
'''        showMonitor = bool(p, "showMonitor", showMonitor);
        hudScale = flt(p, "hudScale", hudScale, 0.5f, 2.0f);''',
'''        showMonitor = bool(p, "showMonitor", showMonitor);
        showCoordinates = bool(p, "showCoordinates", showCoordinates);
        showPing = bool(p, "showPing", showPing);
        showSpeed = bool(p, "showSpeed", showSpeed);
        showTime = bool(p, "showTime", showTime);
        showServerAddress = bool(p, "showServerAddress", showServerAddress);
        hudScale = flt(p, "hudScale", hudScale, 0.5f, 2.0f);''')
edit("src/main/java/com/monsterclient/Settings.java",
'''        p.setProperty("showMonitor", String.valueOf(showMonitor));
        p.setProperty("hudScale", String.valueOf(hudScale));''',
'''        p.setProperty("showMonitor", String.valueOf(showMonitor));
        p.setProperty("showCoordinates", String.valueOf(showCoordinates));
        p.setProperty("showPing", String.valueOf(showPing));
        p.setProperty("showSpeed", String.valueOf(showSpeed));
        p.setProperty("showTime", String.valueOf(showTime));
        p.setProperty("showServerAddress", String.valueOf(showServerAddress));
        p.setProperty("hudScale", String.valueOf(hudScale));''')

edit("src/main/java/com/monsterclient/HudRenderer.java",
'''import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;''',
'''import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.multiplayer.ServerData;''')
edit("src/main/java/com/monsterclient/HudRenderer.java",
'''import java.util.List;''',
'''import java.util.List;
import java.util.Locale;''')
edit("src/main/java/com/monsterclient/HudRenderer.java",
'''    public static final int E_INFO = 0, E_KEYS = 1, E_POTIONS = 2, E_ARMOR = 3, E_MONITOR = 4, COUNT = 5;
    private static final String[] NAMES = {"FPS e CPS", "Teclas", "Poções", "Armadura", "Monitor"};''',
'''    public static final int E_INFO = 0, E_KEYS = 1, E_POTIONS = 2, E_ARMOR = 3, E_MONITOR = 4;
    public static final int E_COORDS = 5, E_PING = 6, E_SPEED = 7, E_TIME = 8, E_SERVER = 9, COUNT = 10;
    private static final String[] NAMES = {"FPS e CPS", "Teclas", "Poções", "Armadura", "Monitor",
            "Coordenadas", "Ping", "Velocidade", "Horário", "Servidor"};''')
edit("src/main/java/com/monsterclient/HudRenderer.java",
'''            case E_ARMOR: return Settings.showArmor;
            default: return Settings.showMonitor;''',
'''            case E_ARMOR: return Settings.showArmor;
            case E_MONITOR: return Settings.showMonitor;
            case E_COORDS: return Settings.showCoordinates;
            case E_PING: return Settings.showPing;
            case E_SPEED: return Settings.showSpeed;
            case E_TIME: return Settings.showTime;
            case E_SERVER: return Settings.showServerAddress;
            default: return false;''')
edit("src/main/java/com/monsterclient/HudRenderer.java",
'''    private static class Line {''',
'''    private static String coordinatesText(boolean preview) {
        if (preview) return "XYZ 123, 64, -456";
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return "";
        return "XYZ " + (int) Math.floor(mc.thePlayer.posX) + ", "
                + (int) Math.floor(mc.thePlayer.posY) + ", "
                + (int) Math.floor(mc.thePlayer.posZ);
    }

    private static String pingText(boolean preview) {
        if (preview) return "Ping 42 ms";
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.isSingleplayer() || mc.getNetHandler() == null) return "Ping --";
        NetworkPlayerInfo info = mc.getNetHandler().getPlayerInfo(mc.thePlayer.getUniqueID());
        return info == null ? "Ping --" : "Ping " + info.getResponseTime() + " ms";
    }

    private static String speedText(boolean preview) {
        if (preview) return "Speed 5.42 b/s";
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return "";
        double speed = Math.sqrt(mc.thePlayer.motionX * mc.thePlayer.motionX
                + mc.thePlayer.motionZ * mc.thePlayer.motionZ) * 20.0D;
        return String.format(Locale.US, "Speed %.2f b/s", speed);
    }

    private static String timeText(boolean preview) {
        if (preview) return "Hora 12:30";
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld == null) return "";
        long ticks = mc.theWorld.getWorldTime() % 24000L;
        int hour = (int) ((ticks / 1000L + 6L) % 24L);
        int minute = (int) ((ticks % 1000L) * 60L / 1000L);
        return String.format(Locale.US, "Hora %02d:%02d", hour, minute);
    }

    private static String serverText(boolean preview) {
        if (preview) return "Servidor: exemplo.net";
        Minecraft mc = Minecraft.getMinecraft();
        ServerData data = mc.getCurrentServerData();
        if (data == null || data.serverIP == null || data.serverIP.isEmpty()) return "Servidor: Singleplayer";
        return "Servidor: " + mc.fontRendererObj.trimStringToWidth(data.serverIP, 150);
    }

    private static int[] textSize(String text) {
        return new int[]{Minecraft.getMinecraft().fontRendererObj.getStringWidth(text) + 10, 16};
    }

    private static void drawTextPanel(FontRenderer fr, String text) {
        if (text == null || text.isEmpty()) return;
        int width = fr.getStringWidth(text) + 10;
        UiUtil.roundedRect(0, 0, width, 16, 4, UiUtil.PANEL);
        fr.drawStringWithShadow(text, 5f, 4f, UiUtil.PURPLE_LIGHT);
    }

    private static class Line {''')
edit("src/main/java/com/monsterclient/HudRenderer.java",
'''            case E_ARMOR:
                return new int[]{58, 78};
            default: {''',
'''            case E_ARMOR:
                return new int[]{58, 78};
            case E_COORDS: return textSize(coordinatesText(preview));
            case E_PING: return textSize(pingText(preview));
            case E_SPEED: return textSize(speedText(preview));
            case E_TIME: return textSize(timeText(preview));
            case E_SERVER: return textSize(serverText(preview));
            default: {''')
edit("src/main/java/com/monsterclient/HudRenderer.java",
'''            case E_ARMOR:
                drawArmor(mc, fr, preview);
                break;
            default: {''',
'''            case E_ARMOR:
                drawArmor(mc, fr, preview);
                break;
            case E_COORDS:
                drawTextPanel(fr, coordinatesText(preview));
                break;
            case E_PING:
                drawTextPanel(fr, pingText(preview));
                break;
            case E_SPEED:
                drawTextPanel(fr, speedText(preview));
                break;
            case E_TIME:
                drawTextPanel(fr, timeText(preview));
                break;
            case E_SERVER:
                drawTextPanel(fr, serverText(preview));
                break;
            default: {''')

edit("src/main/java/com/monsterclient/MonsterSettingsScreen.java",
'''    private static Row tPotions() { return toggle("Mostrar poções", "flask", () -> Settings.showPotions, () -> Settings.showPotions = !Settings.showPotions); }
    private static Row tSprint()''',
'''    private static Row tPotions() { return toggle("Mostrar poções", "flask", () -> Settings.showPotions, () -> Settings.showPotions = !Settings.showPotions); }
    private static Row tCoordinates() { return toggle("Mostrar coordenadas", "monitor", () -> Settings.showCoordinates, () -> Settings.showCoordinates = !Settings.showCoordinates); }
    private static Row tPing() { return toggle("Mostrar ping", "chart", () -> Settings.showPing, () -> Settings.showPing = !Settings.showPing); }
    private static Row tSpeed() { return toggle("Mostrar velocidade", "runner", () -> Settings.showSpeed, () -> Settings.showSpeed = !Settings.showSpeed); }
    private static Row tTime() { return toggle("Mostrar horário do mundo", "gear", () -> Settings.showTime, () -> Settings.showTime = !Settings.showTime); }
    private static Row tServer() { return toggle("Mostrar endereço do servidor", "list", () -> Settings.showServerAddress, () -> Settings.showServerAddress = !Settings.showServerAddress); }
    private static Row tSprint()''')
edit("src/main/java/com/monsterclient/MonsterSettingsScreen.java",
'''                rows.add(header("Elementos na tela"));
                rows.add(tFps()); rows.add(tCps()); rows.add(tKeys()); rows.add(tArmor()); rows.add(tPotions()); rows.add(tMonitor());
                rows.add(slider());''',
'''                rows.add(header("Elementos na tela"));
                rows.add(tFps()); rows.add(tCps()); rows.add(tKeys()); rows.add(tArmor()); rows.add(tPotions()); rows.add(tMonitor());
                rows.add(header("HUD adicional"));
                rows.add(tCoordinates()); rows.add(tPing()); rows.add(tSpeed()); rows.add(tTime()); rows.add(tServer());
                rows.add(slider());''')
edit("src/main/java/com/monsterclient/MonsterSettingsScreen.java",
'''                rows.add(tFps()); rows.add(tCps()); rows.add(tKeys()); rows.add(tArmor()); rows.add(tPotions()); rows.add(tMonitor());
                rows.add(tSprint()); rows.add(tZoom()); rows.add(tHurt());''',
'''                rows.add(tFps()); rows.add(tCps()); rows.add(tKeys()); rows.add(tArmor()); rows.add(tPotions()); rows.add(tMonitor());
                rows.add(tCoordinates()); rows.add(tPing()); rows.add(tSpeed()); rows.add(tTime()); rows.add(tServer());
                rows.add(tSprint()); rows.add(tZoom()); rows.add(tHurt());''')

edit("src/main/java/com/monsterclient/MonsterClient.java", 'version = "0.1.5"', 'version = "0.2.0"')
edit("src/main/java/com/monsterclient/MonsterClient.java", 'VERSION = "0.1.5"', 'VERSION = "0.2.0"')
edit("build.gradle.kts", 'version = "0.1.5"', 'version = "0.2.0"')

print("Monster Client 0.2.0 patch aplicado")
