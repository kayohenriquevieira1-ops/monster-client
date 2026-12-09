# Monster Client 1.0.0 — Plano de desenvolvimento

## Direção do projeto
- Plataforma-alvo: Android, Minecraft Java 1.8.9 Forge, executado por FCL/PojavLauncher.
- Prioridade: Mobile PvP (BedWars e PvP).
- Identidade visual: preto, roxo neon, interface compacta, centralizada e translúcida.
- Objetivo: versão 1.0.0 estável; builds intermediários devem ser identificados como desenvolvimento até a validação em aparelho real.

## Regras de desenvolvimento
1. Preservar recursos existentes que já funcionam; não criar duplicatas de HUD/Zoom/Freelook.
2. Não alterar Zoom sem necessidade: sua implementação atual deve ser preservada.
3. Não declarar recurso pronto apenas porque o Gradle compilou. Exigir teste dentro do FCL/Pojav.
4. Não remover configurações salvas sem migração compatível.
5. Priorizar correções reproduzíveis e commits pequenos.

## Etapas

### Fase 0 — Base e diagnóstico
- [x] Reaplicar patches existentes em uma base limpa durante o CI.
- [x] Confirmar que o projeto compila no GitHub Actions (build anterior concluído com sucesso).
- [ ] Fixar uma única fonte de verdade para versão, dependências e configuração Gradle.
- [ ] Fazer inventário dos recursos atuais e dos problemas conhecidos.

### Fase 1 — Mobile PvP (prioridade máxima)
- [ ] Freelook: câmera independente da orientação do corpo, sem alterar a direção de movimento/rotação enviada ao servidor.
- [ ] Sensibilidade Freelook configurável e adequada a toque, trackpad e mouse USB.
- [ ] Controles e alvos de toque com áreas utilizáveis em telas pequenas.
- [ ] Verificar conflitos com teclado, mouse, overlay do launcher e telas de configuração.
- [ ] Testar entrada/saída de mundo, respawn, troca de dimensão e abertura de GUI.

### Fase 2 — HUD e interface
- [ ] Editor HUD funcional: mover, redimensionar e salvar elementos.
- [ ] Escala e posicionamento independentes para FPS, CPS, Keystrokes, Armor e Potion HUD.
- [ ] Menu compacto e centralizado, com rolagem e áreas de toque adequadas.
- [ ] Persistência das opções e botão para restaurar padrões.

### Fase 3 — Desempenho e estabilidade
- [ ] Medir FPS e travamentos em repouso, lobby e combate; comparar antes/depois.
- [ ] Otimizar apenas gargalos medidos; evitar prometer FPS fixo.
- [ ] Testar uso de memória, carregamento de mundo e estabilidade em sessões longas.
- [ ] Tratar erros sem esconder falhas relevantes nos logs.

### Fase 4 — Preparação da versão final
- [ ] Testes limpos em FCL e PojavLauncher no Android.
- [ ] Testar com teclado/mouse USB e controles touch.
- [ ] Confirmar configurações persistentes após reiniciar o jogo.
- [ ] Gerar JAR final, fontes, changelog e instruções de instalação.
- [ ] Só então marcar e publicar a tag 1.0.0.

## Critérios de aceite da 1.0.0
- Compilação CI verde e JAR produzido.
- Nenhum crash conhecido nos fluxos básicos de inicialização, mundo, GUI e saída.
- Freelook realmente separa câmera e corpo sem desalinhar movimento/servidor.
- HUD pode ser editado e suas posições permanecem após reiniciar.
- Zoom e demais recursos existentes continuam funcionando.
- Validação documentada em aparelho Android real com FCL/Pojav.

## Estado conhecido / riscos
- O patch atual de Freelook salva e restaura rotação do jogador a cada tick. Isso ainda precisa de teste real: pode interferir com movimento e sincronização de rotação. Não considerar corrigido até validar câmera, corpo, movimento e servidor.
- O último CI conhecido compilou com sucesso, mas isso não prova o comportamento em Android.
- Os artefatos do workflow são identificados como 1.0.0-dev; não são uma release estável.
