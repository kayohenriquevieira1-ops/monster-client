# Monster Client 0.8.0 — relatório

## Desempenho (medição de FPS: PENDENTE, nada foi medido em jogo)
- HUD: textos de FPS, ping, CPS, combo, reach e direção só são remontados quando o valor muda.
- HUD: coordenadas, bioma, poções e placar são montados uma vez por tick (20/s), não a cada quadro.
- Módulos de FPS, ping e coordenadas desligados não fazem mais nenhum cálculo.
- Retângulos arredondados: sem `glIsEnabled` (consulta que sincroniza com a GPU), sem alocação e sem trigonometria por chamada.
- Fonte dos menus: uma chamada de desenho por texto, antes uma por letra.
- Menu 3D: o buffer da neblina é reaproveitado, antes era alocado a cada quadro.
- Mira personalizada e placar reaproveitam a resolução do evento.
- Lista de servidores: ping em 4 threads separadas; texturas de ícones liberadas ao sair.

## Correções e mudanças
- Ícone M: desenhado dentro da transformação do próprio nickname (em pé e agachado).
- Posições do Keystrokes e do Scoreboard não são mais alteradas ao abrir o jogo.
- CPS e Keystrokes independentes; o CPS dentro das teclas agora é opcional e vem desligado.
- CPS e Keys: tamanho, cor, estilo e opacidade separados. Os valores padrão mantêm a aparência anterior.
- Lista de servidores nova, sobre o sistema real do jogo (salvos, LAN, ping, adicionar, editar, excluir, ordenar, direta).

## Testes
Automáticos (`src/test/java`), **passaram** na compilação com Java 8 + Forge 11.15.1.2318 (run 52912683424). Os mapeamentos do ícone M no JAR também foram conferidos:
1. Arquivo antigo `pocketpvp.json`: posições, módulos, escala e atalho preservados; o antigo continua no disco.
2. CPS movido e salvo sem alterar Keys nem Scoreboard.
3. Os pontos do código do jogo onde o ícone M é inserido existem.

Pendentes, só dá para conferir no jogo:
- Ícone M em pé, agachado, em F5 e a várias distâncias.
- Arrastar CPS e Keys no editor.
- Cada botão da lista de servidores, e a legibilidade no celular.
- FPS e estabilidade no FCL com MobileGlues/GL4ES.
