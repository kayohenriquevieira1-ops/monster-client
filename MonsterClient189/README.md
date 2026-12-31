# Monster Client 1.8.9

Projeto Forge 1.8.9 / Java 8 isolado do Monster Client.

## Build automático
O workflow `.github/workflows/monsterclient-build.yml` compila com ForgeGradle 2.1 e Java 8, e publica o JAR e o pacote de testes usando a versão declarada em `build.gradle`. O pacote inclui o JAR, este README e o guia `TESTERS.md`.

## Controles
- Right Shift: abrir ClickGUI
- Right Control: abrir editor HUD
- No editor, arraste os itens; ESC salva e fecha.

## Módulos implementados na BETA 0.3.4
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


## Teste BETA 0.3.4
Consulte [TESTERS.md](TESTERS.md) para requisitos, instalação no FCL/Pojav/Forge e checklist de testes. Esta versão é destinada a testes, não é uma versão estável final.


## Novos módulos 0.3.4
- **Freelook:** ativar no ClickGUI e pressionar `V`; a câmera orbita sem alterar a rotação de mira do jogador. Pressione `V` novamente para sair.
- **1.7 Animations:** altera o arco de swing durante o bloqueio com espada.
- **Hit Color:** aplica tonalidade vermelha às entidades durante a animação de dano.
- **Clean Chat:** filtra mensagens idênticas repetidas em até 1,5 segundo; não remove mensagens normais nem action bar.


## Correcoes 0.3.4
- ToggleSprint agora aciona a tecla de sprint do Minecraft e deixa a verificacao de movimento/colisao/fome para a logica vanilla, evitando disputa com `setSprinting()` a cada tick.
- 1.7 Animations aplica o deslocamento classico do bloqueio e usa o swing interpolado durante o bloqueio com espada.
- Os dois recursos precisam ser confirmados em jogo no FCL/Pojav; compilacao nao substitui teste visual.


## Perfis de servidor e regras (12/12/2026)
- **Mush:** perfil automático pelo endereço do servidor. Mantém somente os módulos das categorias informadas como permitidas pelo usuário: HUD, performance/gráficos, ToggleSprint, FreeLook confirmado, Time Changer, Crosshair e animações visuais.
- **Kaizen:** perfil automático pelo endereço do servidor; os módulos ficam disponíveis conforme a configuração do usuário.
- **ToggleSneak:** desativado globalmente por padrão e bloqueado nos perfis Mush e Kaizen.
- Os perfis são filtros locais de módulos; não representam aprovação oficial do Monster Client como client. Confirme com a equipe do servidor qualquer módulo ou client próprio que não esteja explicitamente listado.


## Organização da versão 0.3.4
- **HUD:** FPS, Ping, CPS, Keys, Coords, Biome, Direction, Armor, Potions, Scoreboard e Clean Chat.
- **PVP:** ToggleSprint, ToggleSneak (bloqueado por segurança), Freelook, Zoom, 1.7 Animations, Combo Counter e Reach Display.
- **Visual:** Fullbright, Custom Crosshair, Time Changer, Hit Color e No Camera Shake.
- **Otimização:** FPS Boost, Entity Culling, No Lag Particles, Reduzir Partículas, Otimizar Nuvens e Otimizar Sombras.
- A ordem e as categorias são centralizadas em `ModuleCatalog.java`; módulos antigos salvos no JSON continuam visíveis mesmo que ainda não estejam no catálogo.
- O menu principal passa a ter uma única implementação ativa (`GuiMonsterMainMenu`). O botão CLIENT MODULES abre a ClickGUI; o botão Discord fica desativado enquanto não houver convite configurado.
- **Freelook:** mantenha `V` pressionado para olhar ao redor; solte para restaurar a câmera. Não é um botão de alternância.
- O Time Changer altera o relógio do mundo local do cliente e pode não permanecer aplicado em servidores que sincronizam o horário.


## Mudanças 0.3.5 (ainda não testadas em jogo)
- Zoom funciona só enquanto a tecla é segurada (padrão: C; troque na configuração do módulo).
- Combo conta apenas quando o alvo atacado toma dano.
- Reach mede dos olhos até o ponto da hitbox na mira.
- Botão "Monster Client" no menu de pausa abre a ClickGUI.
- Nome nas telas: Monster Client (definido em `Brand.java`; o logo é a imagem `textures/menu/logo.png`).
- Novo menu principal de Natal com cenário, neve caindo e a skin da conta.


## Mudanças 0.4.0 (ainda não testadas em jogo)
- Consultas de badge e cosméticos desligadas até existir uma URL própria (`API_URL` em `ClientUserManager` e `CosmeticManager`). Com isso, só a badge do próprio jogador aparece e cosméticos remotos não carregam.
- Opções de vídeo carregam ao abrir o jogo. "Fog OFF" mantém a névoa de água, lava e cegueira.
- FPS Boost aplica os ajustes só quando algo muda; valores originais e brilho ficam salvos em disco. Novo ajuste "Aparelho": Fraco, Médio, Forte.
- Scoreboard: esconde o original, com título, ordem correta e até 15 linhas.
- HUD: ícones e durabilidade da armadura, nomes traduzidos das poções, oculto com F3.
- Time Changer mantém o horário. Combo zera após 3 s sem acerto.
- Entity Culling não esconde armor stands, chefes nem mobs com nome; distância ajustável.
- Render Boost não congela mais bússola e relógio.
- Config gravada com arquivo temporário e cópia `.bak`.
- Removidos: ToggleSneak, "No Lag Particles" (unido a "Reduzir Partículas") e telas sem uso.


## Menu 3D (0.5.0, ainda não testado em jogo)
- Lobby local de blocos do 1.8.9 (`ui/lobby`), sem mundo nem servidor, com câmera em órbita suave e skin/capa da conta.
- Desfoque só no fundo; desliga sozinho em caso de erro de OpenGL ou FPS baixo.
- Painel com Singleplayer/Multiplayer, ping real do servidor e último servidor lembrado em `config/monsterclient-menu.txt`.
- Fonte do menu: Inter (SIL Open Font License).


## 0.6.0 — nome único: Monster Client
- Mod ID `monsterclient`, package `com.monsterclient.client`, pasta `MonsterClient189`.
- Na primeira abertura, `config/pocketpvp.json` e `config/pocketpvp-menu.txt` são copiados para os nomes novos. Os antigos não são apagados.
- Remova o JAR anterior da pasta `mods`: os dois não podem ficar instalados juntos.

## 0.7.0 — interface para toque
- ClickGUI nova: interruptores, engrenagem de ajustes, arrastar para rolar.
- Teclas (WASD, mouse com CPS e espaço) redesenhadas.
- Editor de HUD com caixas no tamanho real e botão para sair.
- Corrigidos: ícone M cortado, Freelook sem tecla, posição das poções.
- Removidos os cosméticos (não havia servidor) e a consulta remota de badge.
