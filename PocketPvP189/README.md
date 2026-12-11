# PocketPvP 1.8.9

Projeto Forge 1.8.9 / Java 8 isolado do Monster Client.

## Build automático
O workflow `.github/workflows/pocketpvp-build.yml` compila com ForgeGradle 2.1 e publica o JAR e um pacote de testes com o nome **PocketPvP189-0.2.8-BETA**. O pacote inclui o JAR, este README e o guia `TESTERS.md`.

## Controles
- Right Shift: abrir ClickGUI
- Right Control: abrir editor HUD
- No editor, arraste os itens; ESC salva e fecha.

## Módulos nesta primeira compilação
FPS, Ping, CPS (cliques esquerdos), teclas WASD, coordenadas e editor HUD com posições salvas.

Esta base usa Mixin embarcado no JAR e configuração de refmap para os Mixins registrados.


## 0.2.7 Christmas UI
- Neon violet and black interface with lightweight animated snowfall.
- Redesigned main menu without the vanilla stripe/grid treatment.
- Themed multiplayer header and neon buttons while preserving the vanilla server list and connection actions.


## 0.2.8 Video options
- Native Video Settings screen extended with Details, Animations and Performance submenus.
- Settings persist in `options_monster.txt` in the Minecraft directory.
- Weather, fog, sky and particle limiting are connected to client rendering hooks.
- Fast Math, Smart Animations, Smooth FPS and Chunk Updates are exposed and persisted; renderer-specific behavior still needs device/runtime validation before being described as fully optimized.


## Teste BETA 0.2.8
Consulte [TESTERS.md](TESTERS.md) para requisitos, instalação no FCL/Pojav/Forge e checklist de testes. Esta versão é destinada a testes, não é uma versão estável final.
