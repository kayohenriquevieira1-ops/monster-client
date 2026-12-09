from pathlib import Path

ROOT = Path('proj/src/main/java/com/monsterclient')

def edit(name, transform):
    path = ROOT / name
    text = path.read_text(encoding='utf-8')
    path.write_text(transform(text), encoding='utf-8')

def features(s):
    s=s.replace('import net.minecraftforge.client.event.MouseEvent;\n','')
    s=s.replace('import net.minecraftforge.client.event.EntityViewRenderEvent;\n','')
    s=s.replace('    public static final KeyBinding KEY_FREELOOK = new KeyBinding("Freelook", Keyboard.KEY_V, "MONSTER CLIENT");\n','')
    s=s.replace('    private boolean freelookActive;\n    private float freelookYaw, freelookPitch;\n    private float freelookBodyYaw, freelookBodyPitch, freelookHeadYaw, freelookRenderYaw;\n','')
    block='''        if (KEY_FREELOOK.isPressed() && Settings.freelookEnabled && player != null) {
            freelookActive = !freelookActive;
            if (freelookActive) {
                freelookYaw = player.rotationYaw;
                freelookPitch = player.rotationPitch;
                freelookBodyYaw = player.rotationYaw;
                freelookBodyPitch = player.rotationPitch;
                freelookHeadYaw = player.rotationYawHead;
                freelookRenderYaw = player.renderYawOffset;
            }
        }
        if (!Settings.freelookEnabled) freelookActive = false;
        // A câmera livre gira separadamente; o corpo mantém a direção inicial.
        if (freelookActive && player != null) {
            player.rotationYaw = freelookBodyYaw;
            player.rotationPitch = freelookBodyPitch;
            player.rotationYawHead = freelookHeadYaw;
            player.renderYawOffset = freelookRenderYaw;
        }
'''
    s=s.replace(block,'').replace('            freelookActive = false;\n','')
    start=s.find('    // ---------------------------------------------------------------- Freelook / Hit Delay Fix')
    if start>=0:
        end=s.find('    // Ajusta apenas o contador local;',start)
        if end<0: raise RuntimeError('Fim do Freelook antigo não encontrado')
        s=s[:start]+'    // ---------------------------------------------------------------- Hit Delay Fix\n\n'+s[end:]
    if any(x in s for x in ('KEY_FREELOOK','freelookActive','onFreelookMouse')):
        raise RuntimeError('Freelook antigo ainda presente em Features.java')
    return s

def settings(s):
    for line in (
        '    public static boolean freelookEnabled = false;\n',
        '        freelookEnabled = false;\n',
        '        freelookEnabled = bool(p, "freelookEnabled", freelookEnabled);\n',
        '        p.setProperty("freelookEnabled", String.valueOf(freelookEnabled));\n'):
        s=s.replace(line,'')
    return s

def screen(s):
    s=s.replace('private static final String[] CAT_NAMES = {"Interface", "HUD", "Jogabilidade", "Desempenho", "Visual", "Outros"};',
      'private static final String[] CAT_NAMES = {"Interface", "HUD", "Jogabilidade", "Desempenho", "Visual", "Freelook", "Outros"};')
    s=s.replace('private static final String[] CAT_ICONS = {"gear", "monitor", "runner", "chart", "palette", "wrench"};',
      'private static final String[] CAT_ICONS = {"gear", "monitor", "runner", "chart", "palette", "crosshair", "wrench"};')
    s=s.replace('    private static Row tFreelook() { return toggle("Freelook (tecla V)", "crosshair", () -> Settings.freelookEnabled, () -> Settings.freelookEnabled = !Settings.freelookEnabled); }\n','')
    s=s.replace('rows.add(tSprint()); rows.add(tZoom()); rows.add(tZoomToggle()); rows.add(tFreelook());',
      'rows.add(tSprint()); rows.add(tZoom()); rows.add(tZoomToggle());')
    helpers='''    private static Row tFreelookEnabled() {
        return toggle("Ativar Freelook 0.1.6", "crosshair", FreelookIntegration::isEnabled,
                () -> FreelookIntegration.setEnabled(!FreelookIntegration.isEnabled()));
    }
    private static Row tFreelookMode() {
        return cycle("Controle", "keyboard", () -> FreelookIntegration.isHoldMode() ? "Segurar" : "Alternar",
                () -> FreelookIntegration.setHoldMode(!FreelookIntegration.isHoldMode()));
    }
    private static Row cFreelookPerspective() {
        return cycle("Perspectiva", "monitor", FreelookIntegration::perspectiveName,
                () -> FreelookIntegration.nextPerspective());
    }
    private static Row tFreelookPitch() {
        return toggle("Inverter eixo vertical", "expand", FreelookIntegration::isInvertPitch,
                () -> FreelookIntegration.setInvertPitch(!FreelookIntegration.isInvertPitch()));
    }
    private static Row tFreelookLockPitch() {
        return toggle("Travar eixo vertical", "shield", FreelookIntegration::isLockPitch,
                () -> FreelookIntegration.setLockPitch(!FreelookIntegration.isLockPitch()));
    }
    private static Row tFreelookYaw() {
        return toggle("Inverter eixo horizontal", "crosshair", FreelookIntegration::isInvertYaw,
                () -> FreelookIntegration.setInvertYaw(!FreelookIntegration.isInvertYaw()));
    }
    private static Row tFreelookSmooth() {
        return toggle("Transição suave da câmera", "star", FreelookIntegration::isSmoothCamera,
                () -> FreelookIntegration.setSmoothCamera(!FreelookIntegration.isSmoothCamera()));
    }

'''
    if 'private static Row tFreelookEnabled()' not in s:
        s=s.replace('    private Row editHudRow() {\n',helpers+'    private Row editHudRow() {\n')
    old='''            case 4:
                rows.add(header("Aparência"));
                rows.add(tFullbright()); rows.add(tMenu()); rows.add(tServers()); rows.add(tParticles()); rows.add(tMenuAnim());
                rows.add(info("Fundo do menu: background.png em .minecraft/config/monsterclient."));
                break;
            default:
'''
    new='''            case 4:
                rows.add(header("Aparência"));
                rows.add(tFullbright()); rows.add(tMenu()); rows.add(tServers()); rows.add(tParticles()); rows.add(tMenuAnim());
                rows.add(info("Fundo do menu: background.png em .minecraft/config/monsterclient."));
                break;
            case 5:
                rows.add(header("Freelook 0.1.6 Forge"));
                if (!FreelookIntegration.isAvailable()) {
                    rows.add(info("Mod Freelook não detectado. Instale o Freelook 0.1.6 e o OneConfig Wrapper beta17 na pasta mods."));
                    rows.add(info("As opções ficam disponíveis quando o mod carregar."));
                } else {
                    rows.add(tFreelookEnabled());
                    rows.add(tFreelookMode());
                    rows.add(cFreelookPerspective());
                    rows.add(header("Câmera"));
                    rows.add(tFreelookPitch());
                    rows.add(tFreelookLockPitch());
                    rows.add(tFreelookYaw());
                    rows.add(tFreelookSmooth());
                    rows.add(header("Controles"));
                    rows.add(info("Tecla padrão: ALT esquerdo. Para alterar, use o painel OneConfig."));
                }
                break;
            default:
'''
    if old in s: s=s.replace(old,new)
    elif 'case 5:\n                rows.add(header("Freelook 0.1.6 Forge"))' not in s:
        raise RuntimeError('Não encontrei o ponto de inserção da categoria Freelook')
    return s

edit('Features.java',features)
edit('Settings.java',settings)
edit('MonsterClient.java',lambda s:s.replace('        ClientRegistry.registerKeyBinding(Features.KEY_FREELOOK);\n',''))
edit('MonsterSettingsScreen.java',screen)

bridge='''package com.monsterclient;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/** Integra o menu Monster Client ao Freelook 0.1.6 sem dependência de compilação com OneConfig. */
public final class FreelookIntegration {
    private static final String CONFIG_CLASS = "com.github.chromaticforge.freelook.config.FreelookConfig";
    private static final String[] PERSPECTIVES = {"Primeira pessoa", "Terceira pessoa", "Invertida"};
    private FreelookIntegration() { }

    private static Object config() {
        try {
            Class<?> type = Class.forName(CONFIG_CLASS, true, FreelookIntegration.class.getClassLoader());
            return type.getField("INSTANCE").get(null);
        } catch (Throwable ignored) { return null; }
    }
    public static boolean isAvailable() { return config() != null; }
    private static Object invoke(String method) {
        try {
            Object cfg=config();
            return cfg==null ? null : cfg.getClass().getMethod(method).invoke(cfg);
        } catch (Throwable ignored) { return null; }
    }
    private static boolean bool(String method, boolean fallback) {
        Object value=invoke(method);
        return value instanceof Boolean ? ((Boolean)value).booleanValue() : fallback;
    }
    private static void set(String method, Class<?> type, Object value) {
        try {
            Object cfg=config();
            if(cfg==null) return;
            cfg.getClass().getMethod(method,type).invoke(cfg,value);
            try { cfg.getClass().getMethod("save").invoke(cfg); } catch(Throwable ignored) { }
        } catch(Throwable ignored) { }
    }
    public static boolean isEnabled() {
        try { Object c=config(); return c!=null && c.getClass().getField("enabled").getBoolean(c); }
        catch(Throwable ignored) { return false; }
    }
    public static void setEnabled(boolean value) {
        try {
            Object c=config();
            if(c!=null) {
                c.getClass().getField("enabled").setBoolean(c,value);
                try { c.getClass().getMethod("save").invoke(c); } catch(Throwable ignored) { }
            }
        } catch(Throwable ignored) { }
    }
    public static boolean isHoldMode() { return bool("getMode",true); }
    public static void setHoldMode(boolean v) { set("setMode",Boolean.TYPE,Boolean.valueOf(v)); }
    public static boolean isInvertPitch() { return bool("getInvertPitch",false); }
    public static void setInvertPitch(boolean v) { set("setInvertPitch",Boolean.TYPE,Boolean.valueOf(v)); }
    public static boolean isLockPitch() { return bool("getLockPitch",true); }
    public static void setLockPitch(boolean v) { set("setLockPitch",Boolean.TYPE,Boolean.valueOf(v)); }
    public static boolean isInvertYaw() { return bool("getInvertYaw",false); }
    public static void setInvertYaw(boolean v) { set("setInvertYaw",Boolean.TYPE,Boolean.valueOf(v)); }
    public static boolean isSmoothCamera() { return bool("getSmoothCamera",true); }
    public static void setSmoothCamera(boolean v) { set("setSmoothCamera",Boolean.TYPE,Boolean.valueOf(v)); }
    public static int getPerspective() {
        Object value=invoke("getPerspective");
        return value instanceof Number ? Math.max(0,Math.min(2,((Number)value).intValue())) : 1;
    }
    public static String perspectiveName() { return PERSPECTIVES[getPerspective()]; }
    public static void nextPerspective() { set("setPerspective",Integer.TYPE,Integer.valueOf((getPerspective()+1)%3)); }
}
'''

(ROOT / 'FreelookIntegration.java').write_text(bridge, encoding='utf-8')
