# Homologação Android

Use conta e atividades fictícias em ambiente de teste. Não inserir dados corporativos reais.

| Caso | Como testar | Evidência |
|---|---|---|
| Oito PAs | primeira instalação, conferir ordem e nomes | instrumentação |
| Criar em PAs diferentes | criar e listar | instrumentação |
| Filtro por PA | alternar PA | instrumentação de dados + UI manual |
| Todos os PAs | agrupamento no calendário | UI manual |
| Navegar meses | anterior, próximo, hoje | UI manual |
| Alterar status | conferir conclusão e histórico | instrumentação |
| Atraso | tarefa de ontem | instrumentação |
| Reagendar | manter original | instrumentação |
| Pesquisa antiga | descrição, observações, PA | instrumentação + UI manual |
| Indicadores | total por status e percentual | instrumentação de dados + UI manual |
| Notificações | ativar, permissão, horário, reiniciar, desligar | dispositivo físico |
| Imprimir um PA | data específica e impressora | dispositivo físico |
| Imprimir todos | data específica, agrupamento | dispositivo físico |
| PDF | quatro formatos, arquivo válido e compartilhamento | instrumentação + UI manual |
| Persistência | fechar, abrir, autenticar | instrumentação + UI manual |
| Autenticação | login, senha errada, alteração, saída | instrumentação + UI manual |
| Tablet | retrato/paisagem, navegação e toque | dispositivo físico |
| Temas | alternar, reiniciar | instrumentação de configuração + UI manual |
| Cores | contraste, cartões, status | UI manual |
| Logos | decodificação, proporção, nitidez | instrumentação + UI manual |
| Backup | exportar, restaurar, senha incorreta, arquivo adulterado | instrumentação + seletor de arquivos manual |

Não marque teste como aprovado sem executar. O script scripts/test-android.sh roda o conjunto automatizado em Android conectado.
