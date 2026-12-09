from pathlib import Path

ROOT = Path("proj")
def edit(path, old, new):
    p = ROOT / path
    s = p.read_text(encoding="utf-8")
    if new in s:
        return
    if old not in s:
        raise SystemExit("Trecho não encontrado: " + str(path) + " :: " + old[:90])
    p.write_text(s.replace(old, new, 1), encoding="utf-8")

# Freelook only. Do not alter Zoom or its FOV/transition code.
edit("src/main/java/com/monsterclient/Features.java",
'''        freelookYaw = wrapDegrees(freelookYaw + event.dx * sensitivity * 0.15f);
        freelookPitch -= event.dy * sensitivity * 0.15f;''',
'''        // Touch/trackpad deltas can be much larger than a physical mouse.
        // Keep Freelook slower and predictable without changing vanilla mouse sensitivity.
        freelookYaw = wrapDegrees(freelookYaw + event.dx * sensitivity * 0.045f);
        freelookPitch -= event.dy * sensitivity * 0.045f;''')

# Restore player view cleanly when Freelook is switched off.
edit("src/main/java/com/monsterclient/Features.java",
'''        if (!Settings.freelookEnabled || mc.currentScreen != null) freelookActive = false;''',
'''        if (!Settings.freelookEnabled || mc.currentScreen != null || player == null) freelookActive = false;''')

print("Freelook ajustado: sensibilidade efetiva reduzida para 30% da anterior e encerramento seguro. Zoom preservado sem alterações neste patch.")
