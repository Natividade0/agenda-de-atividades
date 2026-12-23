# Sicoob PRO • Organizador web

Após atualizar e executar o projeto Android, abra **Sicoob PRO** na lista de aplicativos. O mesmo APK inclui a Agenda anterior. O organizador abre diretamente nos oito PAs, sem login ou integração com os dados da Agenda. Use um dispositivo com acesso controlado e autorização institucional. Projeto independente.

Para usar no computador, execute `python3 -m http.server 8123 --bind 127.0.0.1 --directory web` na raiz e abra http://127.0.0.1:8123 em um navegador atualizado. Também é possível servir a pasta web por HTTPS em ambiente interno autorizado.

Cada PA tem sua lista e uma folha. A escrita aceita dedo ou caneta, inclusive pressão quando disponível. Aguarde “Salvo” antes de encerrar. O IndexedDB guarda tudo localmente por origem, perfil e dispositivo. Use uma aba por vez. Não há sincronização nem backup remoto. Desinstalar, limpar armazenamento ou perder o dispositivo pode apagar os dados. A limpeza da folha pode ser desfeita e não é uma exclusão segura.

Para testar com o servidor ativo, instale Playwright para Python e Chromium (`python -m pip install playwright` e `python -m playwright install chromium`) e rode `python scripts/test-pro.py`.

---

# Agenda de Atividades — Android 2.0

Aplicativo independente em Java e SQLite. Não é aplicativo oficial nem integra serviços bancários. Uso da marca e de informações profissionais exige autorização da instituição.

## Atualizar no Code on the Go

Abra o terminal na raiz do projeto:
```sh
git pull --ff-only origin main
```
Depois sincronize o Gradle e execute o app. Não desinstale nem limpe dados para atualizar. A atualização só preserva dados se a nova instalação tiver o mesmo applicationId e a mesma assinatura do APK anterior.

## Recursos
- Calendário mensal, oito PAs, CRUD de atividades, duplicação, reagendamento, histórico, pesquisa e produtividade.
- Novo layout: barra de navegação inferior em celulares, menu lateral em tablets, resumo diário, tema claro/escuro, marca a partir das imagens fornecidas.
- Backup AES-256-GCM autenticado com senha independente, PBKDF2-SHA256 (600 mil iterações), sal aleatório e nonce aleatório. Exporta PAs, tarefas, histórico (inclusive excluídos logicamente); não exporta conta ou preferências. Importação requer senha da conta e do arquivo e substitui estes três conjuntos de dados em uma transação. Faça backup antes de restaurar. Não há recuperação da senha do arquivo.
- Bloqueio de captura de tela e de visualização recente via FLAG_SECURE. Solicita novo login ao voltar após cinco minutos em segundo plano (exceto seletor de arquivo). O banco local continua SQLite sem criptografia adicional.
- PDF A4 e compartilhamento pelo Android; impressão requer serviço de impressão.
- Lembretes locais sujeitos a permissão e limitações de bateria.

## Construção
JDK 17, SDK Android 35, AGP 9.3.1, Gradle 9.6.1, Android 8+. IDE fornece o Gradle; wrapper JAR não incluído.
```sh
gradle :app:assembleDebug
```
Aba Actions: compilação e testes de instrumentação em emulador. O resultado deve ser consultado para cada commit; não equivale a homologação de produção. APK debug não é uma distribuição final assinada com chave de produção.

## Limitações
O app é local, sem servidor e sem sincronização automática. A versão para computador é um navegador offline, conectado aos dados somente por transferência manual de backup. Backup é transferência manual, não sincronização; não mescla mudanças de aparelhos. Não armazene bancos, chaves ou dados reais no GitHub público. A origem das imagens é o material enviado pelo solicitante, com resolução e nitidez melhoradas; não é um arquivo vetorial oficial. Testes físicos de tablet, impressão, notificações e homologação de segurança ainda necessários.

## Computador (modo offline)
Após clonar/baixar o repositório, abra desktop/agenda.html no Chrome ou Edge atual. No Android, exporte um backup .agenda e abra-o no computador usando a senha do arquivo. A versão web mantém uma cópia criptografada em IndexedDB quando o navegador permite; se não permitir, exporte antes de fechar. Para devolver alterações, exporte no navegador e restaure no Android com as senhas solicitadas. Não edite duas cópias simultaneamente: a restauração substitui, não mescla. Não use hospedagem pública para dados profissionais. O navegador usa a janela de impressão para salvar PDF. Não há notificações no desktop.

## Interface Android 2.0 — conceito premium
Cabeçalho em gradiente verde-petróleo, painel inferior arredondado, dashboard mensal com quatro cartões de status, navegação inferior de cinco itens e menu lateral em tablet, ícones vetoriais próprios, formulários em painel deslizante, calendário mensal/semanal/lista, gráficos reais, prévia A4 paginada, avisos derivados da agenda, perfil e categorias de ajustes. Login com controle de visibilidade da senha e biometria forte opcional (Android 11+, ativada com senha e chave Android Keystore). Mantém a implementação nativa Java com componentes personalizados e a tipografia sans-serif do Android; não usa Compose nem Inter. Mantém applicationId e esquema SQLite anteriores. A interface desktop continua na versão anterior. A aparência precisa de conferência visual em dispositivos físicos; não há garantia de equivalência pixel a pixel com o conceito.
