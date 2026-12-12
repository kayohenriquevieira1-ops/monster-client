# PocketPvP 1.8.9

Projeto Forge 1.8.9 / Java 8 isolado do Monster Client.

## Build automático
O workflow `.github/workflows/pocketpvp-build.yml` compila com ForgeGradle 2.1 e publica o JAR e um pacote de testes com o nome **PocketPvP189-0.3.0-BETA**. O pacote inclui o JAR, este README e o guia `TESTERS.md`.

## Controles
- Right Shift: abrir ClickGUI
- Right Control: abrir editor HUD
- No editor, arraste os itens; ESC salva e fecha.

## Módulos implementados na BETA 0.3.0
HUD (FPS, Ping, CPS esquerdo/direito, teclas, coordenadas, bioma, direção, armadura, poções e scoreboard), ClickGUI, editor HUD, ToggleSprint, ToggleSneak, Fullbright, Zoom, Custom Crosshair, Time Changer, Combo Counter, Reach Display, Freelook, 1.7 block-hit swing, Hit Color, Clean Chat e opções gráficas conectadas a eventos de renderização.

Esta base usa Mixin embarcado no JAR e configuração de refmap para os Mixins registrados.


## 0.2.7 Christmas UI
- Neon violet and black interface with lightweight animated snowfall.
- Redesigned main menu without the vanilla stripe/grid treatment.
- Themed multiplayer header and neon buttons while preserving the vanilla server list and connection actions.


## 0.2.8 Video options
- Native Video Settings screen extended with Details, Animations and Performance submenus.
- Settings persist in `options_monster.txt` in the Minecraft directory.
- Weather, fog, sky and particle limiting are connected to client rendering hooks.
- The Performance submenu toggles the real FPS Boost, Entity Culling, cloud, shadow and particle modules. Options without an implemented rendering hook are not exposed as working switches.


## Teste BETA 0.3.0
Consulte [TESTERS.md](TESTERS.md) para requisitos, instalação no FCL/Pojav/Forge e checklist de testes. Esta versão é destinada a testes, não é uma versão estável final.


## Novos módulos 0.3.0
- **Freelook:** ativar no ClickGUI e pressionar `V`; a câmera orbita sem alterar a rotação de mira do jogador. Pressione `V` novamente para sair.
- **1.7 Animations:** altera o arco de swing durante o bloqueio com espada.
- **Hit Color:** aplica tonalidade vermelha às entidades durante a animação de dano.
- **Clean Chat:** filtra mensagens idênticas repetidas em até 1,5 segundo; não remove mensagens normais nem action bar.


## Correcoes 0.3.0
- ToggleSprint agora aciona a tecla de sprint do Minecraft e deixa a verificacao de movimento/colisao/fome para a logica vanilla, evitando disputa com `setSprinting()` a cada tick.
- 1.7 Animations aplica o deslocamento classico do bloqueio e usa o swing interpolado durante o bloqueio com espada.
- Os dois recursos precisam ser confirmados em jogo no FCL/Pojav; compilacao nao substitui teste visual.


## Perfis de servidor e regras (12/12/2026)
- **Mush:** perfil automático pelo endereço do servidor. Mantém somente os módulos das categorias informadas como permitidas pelo usuário: HUD, performance/gráficos, ToggleSprint, FreeLook confirmado, Time Changer, Crosshair e animações visuais.
- **Kaizen:** perfil automático pelo endereço do servidor; ToggleSneak permanece bloqueado e os demais módulos ficam disponíveis conforme a configuração do usuário.
- **ToggleSneak:** desativado globalmente por padrão e bloqueado nos perfis Mush e Kaizen.
- Os perfis são filtros locais de módulos; não representam aprovação oficial do PocketPvP como client. Confirme com a equipe do servidor qualquer módulo ou client próprio que não esteja explicitamente listado.
