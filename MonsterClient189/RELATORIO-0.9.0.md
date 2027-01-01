# Monster Client 0.9.0 — relatório

## Feito
**HUD Editor**
- Lista de elementos com ligado/desligado, seleção, arrastar, ajuste de X e Y, tamanho por elemento.
- Zoom pela roda do mouse e pelos botões - / +, com volta a 100%. Não muda posição nem tamanho no jogo.
- Centralizar, encostar nas bordas, posição e tamanho originais, opção de evitar sobreposição.
- Com os painéis abertos, a tela inteira é reduzida para caber entre eles.
- Cor, fundo, cantos, borda, sombra e espaçamento, onde o elemento usa.

**CPS**
- O código anterior já desenhava o CPS sem o Keystrokes. Não reproduzi a falha que você viu.
- Corrigido um caso real que faz ele sumir: posição salva fora da tela (outra resolução ou escala). Agora é puxada para dentro, sem alterar o que está salvo.

**Módulos novos** (começam desligados): Hit Counter, Session Info, Stopwatch, Speed, Motion, Jump Counter,
Hit Delay, Damage Indicator, Target Info, Attack Stats, ToggleSneak, AutoGG, AutoRespawn, WeatherChanger,
Camera (cobre "Perspective Customizer" e "Camera Settings"), Hit Particles.
- ToggleSneak fica bloqueado no Mush e no Kaizen.

**Crosshair Editor**: 8 modelos, cores, tamanho, espessura, espaço, linhas, ponto, contorno, deslocamento,
abertura dinâmica, prévia e restaurar padrão.

## NÃO feito
- Custom Nametag e Interface Customizer.
- Animações configuráveis por elemento do HUD.

## Testado dentro do jogo (Minecraft real, numa máquina de teste com tela virtual)
Passaram: menu principal; tela de servidores abre, mostra um servidor offline e o ping do Mush; entrar num mundo;
CPS contando LMB e RMB com Keystrokes desligado; posição fora da tela; zoom pela roda sem mover nada;
arrastar o CPS sem mover o Keystrokes.
Conferido nas capturas: ícone M em pé e agachado, editor de HUD, ClickGUI, Crosshair Editor, modelos de mira.

## NÃO testado
- Celular, FCL, MobileGlues/GL4ES, toque.
- Botões adicionar, editar, excluir e entrar da lista de servidores.
- Comportamento dos módulos novos (AutoGG, AutoRespawn, ToggleSneak, clima, câmera, partículas e contadores de combate).
- Reiniciar o jogo com suas configurações (há teste automático de gravação e leitura).
- FPS e desempenho.
