from pathlib import Path
root=Path("proj")
for p in sorted(root.rglob("*.java")):
    if any(x in p.name.lower() for x in ("feature","hud","settings","client","render")):
        print("\\n===== "+str(p)+" =====")
        try:
            print(p.read_text(encoding="utf-8")[:18000])
        except Exception as e: print("READ ERROR",e)
