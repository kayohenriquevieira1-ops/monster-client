# PocketPvP 1.8.9

Projeto Forge 1.8.9 / Java 8 isolado do Monster Client.

## Build automático
O workflow `.github/workflows/pocketpvp-build.yml` compila com ForgeGradle 2.1 e publica o JAR como artefato **PocketPvP189-JAR**.

## Controles
- Right Shift: abrir ClickGUI
- Right Control: abrir editor HUD
- No editor, arraste os itens; ESC salva e fecha.

## Módulos nesta primeira compilação
FPS, Ping, CPS (cliques esquerdos), teclas WASD, coordenadas e editor HUD com posições salvas.

Esta é a primeira base de compilação. Ainda não inclui Freelook, hitbox customizada, animações 1.7 ou otimizações GL4ES. O projeto não inicializa Mixin nesta fase para evitar falha de carregamento por dependência ausente.


## 0.2.7 Christmas UI
- Neon violet and black interface with lightweight animated snowfall.
- Redesigned main menu without the vanilla stripe/grid treatment.
- Themed multiplayer header and neon buttons while preserving the vanilla server list and connection actions.
