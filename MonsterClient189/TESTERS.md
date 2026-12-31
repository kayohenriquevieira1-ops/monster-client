# Monster Client 1.8.9 — Guia de Testes (BETA)

Obrigado por testar o Monster Client! Esta é uma versão BETA para Forge 1.8.9. Ela ainda está em validação; podem existir bugs.

## Requisitos
- Minecraft Java Edition 1.8.9
- Forge 1.8.9 (11.15.1.2318)
- Java 8 no ambiente do launcher
- FCL/Pojav ou launcher compatível com Forge 1.8.9

## Instalação
1. Baixe o arquivo JAR do artefato `MonsterClient189-JAR` (extraia o ZIP do artefato do GitHub Actions).
2. Coloque o JAR na pasta `.minecraft/mods` da instância Forge 1.8.9.
3. Inicie o perfil Forge 1.8.9.
4. Se houver outro JAR antigo do Monster Client, remova-o antes para evitar duplicidade.
5. Não instale este JAR em Minecraft vanilla, Fabric, NeoForge ou versões diferentes de 1.8.9.

## Controles
- **Right Shift:** abrir ClickGUI.
- **Right Control:** abrir editor HUD.
- **G:** alternar Toggle Sneak quando o módulo estiver ativado.
- **V:** mantenha pressionado para usar Freelook (ative o módulo no ClickGUI antes); solte para restaurar a câmera.
- No ClickGUI, os módulos ficam organizados em TODOS, HUD, PVP, VISUAL e OTIMIZAÇÃO. Freelook e animações ficam em PVP; Hit Color fica em VISUAL; Clean Chat fica em HUD.
- No editor HUD, arraste os elementos; **ESC** salva e fecha.

Se estiver usando celular sem teclado físico, conecte um teclado ou configure as teclas equivalentes no launcher.

## O que testar
- [ ] O jogo chega ao menu principal sem crash.
- [ ] O menu principal e a lista de servidores abrem.
- [ ] Right Shift abre a ClickGUI.
- [ ] Os módulos ativam/desativam e mantêm o estado após reiniciar.
- [ ] Right Control abre o editor HUD.
- [ ] Elementos do HUD podem ser movidos e permanecem na posição após reiniciar.
- [ ] Scoreboard, Combo Counter e Reach Display podem ser reposicionados pelo editor.
- [ ] Quando há várias poções ativas, cada efeito aparece em uma linha diferente, sem sobreposição.
- [ ] FPS, Ping, CPS, Keys e Coords mostram valores coerentes.
- [ ] FPS Boost e opções de vídeo não causam travamentos ou tela preta.
- [ ] ToggleSprint mantém corrida ao andar para frente, para ao recuar/colidir/agachar ou ficar sem fome suficiente, e não interfere no Ctrl manual.
- [ ] Freelook gira a câmera sem mudar a direção real da mira; V desativa e restaura a perspectiva anterior.
- [ ] 1.7 Animations altera a posição e o swing visual ao bloquear com espada; compare ON/OFF.
- [ ] Hit Color colore o modelo durante o dano e não deixa a tela/entidades tingidas depois.
- [ ] Clean Chat remove duplicatas consecutivas, mas mantém mensagens diferentes e action bar.
- [ ] Entrar em mundo solo e servidor funciona.
- [ ] Jogar por 10–15 minutos não causa crash, congelamento ou perda de controles.

## Como reportar um bug
Envie:
1. Modelo do dispositivo ou especificações do PC.
2. Launcher usado e versão do Java.
3. Forge e versão do Minecraft.
4. Passos exatos para reproduzir.
5. O que esperava e o que aconteceu.
6. Print/vídeo e o log completo (preferencialmente link do mclo.gs).

**Importante:** não envie apenas “não funciona”. Informe em qual etapa ocorreu o problema. Não compartilhe senhas, tokens ou dados pessoais nos logs.

## Limitações conhecidas / validação pendente
- Os quatro módulos novos precisam ser confirmados visualmente em jogo e em combate; o build sozinho não comprova o comportamento.
- Recursos de otimização dependem do renderer e do dispositivo; compare FPS e estabilidade antes/depois.
- A compilação bem-sucedida não garante compatibilidade com todos os launchers, drivers ou servidores.
- Teste primeiro em mundo solo ou servidor de teste. Não use a BETA como única instalação.

## Reteste específico da versão 0.3.4
- Teste ToggleSprint em mundo solo e servidor, andando em linha reta, mudando de direção, pulando, encostando em paredes e usando sneak.
- Com 1.7 Animations desligado/ligado, segure o botão direito com espada e observe a posição da mão; ataque enquanto bloqueia para comparar o swing. Teste também arco, comida e ferramentas para garantir que não mudaram indevidamente.


## Reteste de organização da ClickGUI (0.3.4)
- [ ] As abas TODOS, HUD, PVP, VISUAL e OTIMIZAÇÃO aparecem sem cortar o painel.
- [ ] Os módulos aparecem em ordem consistente, mesmo depois de reiniciar.
- [ ] A busca encontra módulos em todas as categorias.
- [ ] O botão CFG abre as configurações do módulo correto.
- [ ] O botão CLIENT MODULES do menu abre a ClickGUI.
- [ ] O botão Discord fica indisponível enquanto não existir um convite real configurado.
- [ ] O menu principal abre uma única tela customizada, sem alternar entre duas implementações.
