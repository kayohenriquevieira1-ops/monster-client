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
print("Monster Client 0.1.5 patch aplicado")
