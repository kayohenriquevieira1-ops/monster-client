# Monster Client 0.2.0 — plano de implementação

Compatibilidade-alvo: Minecraft 1.8.9 Forge; validar no Prism Launcher (Windows) e FCL/Pojav (Android) separadamente.

## Regras de entrega
- Nenhum item aparece como concluído só por existir um botão na GUI.
- Cada módulo precisa de configuração persistente, estado correto, fallback seguro e testes de compilação.
- Recursos puramente visuais/client-side não devem alterar pacotes, alcance real, cooldown do servidor ou autoridade de combate.
- Funcionalidades dependentes de servidor devem ser rotuladas como estimativas ou integração específica.
- Não prometer "sem erro": publicar limitações e resultados de teste.

## Fase 1 — HUD essencial
- CPS e Keystrokes em tempo real.
- FPS, ping e endereço do servidor.
- Coordenadas e direção cardinal.
- Armor Status e Potion Effects.
- Crosshair configurável.
- Contador de itens selecionáveis.
- Editor de posição/escala dos widgets.

## Fase 2 — PvP visual e QoL
- Combo Counter baseado em eventos locais de acerto, com reset/timeout claro.
- Reach Display apenas como distância geométrica cliente-alvo, sem alegar alcance validado pelo servidor.
- Hit Color e hitbox visual, com cores e filtros.
- Toggle Sprint/Sneak com cancelamento ao abrir GUI/morrer/desconectar.
- Cooldown HUD para itens com temporizadores locais claramente identificados.
- TNT countdown visual com tempo estimado da versão, sem garantia de sincronização com servidor.
- Poções brilhantes/realce visual.
- Animações 1.7 visuais compatíveis com Forge 1.8.9.

## Fase 3 — HUD avançado
- Saturation, scoreboard, boss bar e Tab: primeiro avaliar pontos de extensão e preservar renderização padrão.
- Waypoints locais com salvar/remover e limites.
- Editor de HUD para mover/redimensionar widgets.

## Fase 4 — Câmera e aparência
- Freelook/Snaplook com entrada e restauração de rotação testadas.
- Zoom.
- Fullbright e alterações visuais de clima/horário.
- Física de itens e partículas.
- Ajustes visuais de skins, sujeitos à compatibilidade.

## Fase 5 — ferramentas e integrações
- Replay: avaliar dependências, armazenamento e impacto em Android antes de implementar.
- BedWars/Hypixel: apenas dados públicos/fornecidos pelo servidor; sem automação proibida.
- Nick Hider.
- Gerenciador de resource packs.
- WorldEdit CUI apenas se protocolo/integração estiver disponível.

## Estado
Planejamento registrado. A implementação começa pela Fase 1 após inspeção da estrutura real do projeto-base. Cada fase terá build e validação no jogo antes de ser marcada como pronta.
