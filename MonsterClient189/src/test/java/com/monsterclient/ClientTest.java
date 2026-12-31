package com.monsterclient;

import com.monsterclient.client.core.ClientConfig;
import com.monsterclient.client.core.LegacyFiles;
import org.junit.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class ClientTest {
    /** Keys and Scoreboard at the positions older versions used to move on every start. */
    private static final String OLD = "{\"enabled\":{\"FPS\":false,\"Keys\":true,\"CPS\":true},"
            + "\"hudX\":{\"Keys\":5,\"Scoreboard\":5,\"CPS\":200},"
            + "\"hudY\":{\"Keys\":40,\"Scoreboard\":113,\"CPS\":90},"
            + "\"moduleSettings\":{\"Keys\":{\"Escala\":2},\"Zoom\":{\"Atalho\":45}}}";

    @Test
    public void oldSettingsSurviveAndCpsMovesAlone() throws Exception {
        File dir = Files.createTempDirectory("mc").toFile();
        Files.write(new File(dir, "pocketpvp.json").toPath(), OLD.getBytes("UTF-8"));
        LegacyFiles.migrate(dir);
        ClientConfig.load(dir);
        assertPositions(200, 90);
        assertEquals(Boolean.FALSE, ClientConfig.enabled.get("FPS"));
        assertEquals(2, ClientConfig.getSetting("Keys", "Escala", 1));
        assertEquals(45, ClientConfig.getModuleKey("Zoom"));

        ClientConfig.hudX.put("CPS", 300);
        ClientConfig.hudY.put("CPS", 150);
        ClientConfig.save();
        ClientConfig.hudX.clear();
        ClientConfig.hudY.clear();
        ClientConfig.load(dir);
        assertPositions(300, 150);
        assertTrue(new File(dir, "pocketpvp.json").exists());
    }

    private static void assertPositions(int cpsX, int cpsY) {
        assertEquals(Integer.valueOf(5), ClientConfig.hudX.get("Keys"));
        assertEquals(Integer.valueOf(40), ClientConfig.hudY.get("Keys"));
        assertEquals(Integer.valueOf(5), ClientConfig.hudX.get("Scoreboard"));
        assertEquals(Integer.valueOf(113), ClientConfig.hudY.get("Scoreboard"));
        assertEquals(Integer.valueOf(cpsX), ClientConfig.hudX.get("CPS"));
        assertEquals(Integer.valueOf(cpsY), ClientConfig.hudY.get("CPS"));
    }

    /** The badge mixins depend on these exact drawString calls in the game's own classes. */
    @Test
    public void nametagInjectionPointsExist() throws Exception {
        assertEquals(2, drawStringCalls("net/minecraft/client/renderer/entity/Render", "renderLivingLabel"));
        assertEquals(1, drawStringCalls("net/minecraft/client/renderer/entity/RendererLivingEntity", "renderName"));
    }

    private static int drawStringCalls(String owner, String name) throws Exception {
        InputStream in = ClientTest.class.getClassLoader().getResourceAsStream(owner + ".class");
        ClassNode node = new ClassNode();
        try { new ClassReader(in).accept(node, 0); } finally { in.close(); }
        int calls = 0;
        for (Object m : node.methods) {
            MethodNode method = (MethodNode) m;
            // Skip the bridge methods generated for generic parameters.
            if (!method.name.equals(name) || (method.access & 0x40) != 0) continue;
            for (AbstractInsnNode insn = method.instructions.getFirst(); insn != null; insn = insn.getNext()) {
                if (insn instanceof MethodInsnNode && ((MethodInsnNode) insn).name.equals("drawString")
                        && ((MethodInsnNode) insn).desc.equals("(Ljava/lang/String;III)I")) calls++;
            }
        }
        return calls;
    }
}
