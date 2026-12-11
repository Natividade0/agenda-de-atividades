# Agenda de Atividades — Android

Aplicativo nativo em Java e SQLite, com calendário, oito PAs, conta local individual, pesquisa, status, histórico, indicadores, PDF A4, impressão e lembretes Android. Temas claro e escuro inspirados no Sicoob Pro e imagens de marca fornecidas pelo solicitante. Projeto independente, não oficial; utilize a marca e os dados apenas com autorização da instituição.

## Code on the Go
Clone https://github.com/Natividade0/agenda-de-atividades.git (branch main), abra a pasta raiz que contém settings.gradle, sincronize e use Run. Configuração: AGP 9.3.1, Gradle 9.6.1, Java 17, SDK 35. O IDE fornece o Gradle; não foi incluído o JAR do wrapper. No computador, com Gradle instalado, execute gradle :app:assembleDebug.
A aba Actions contém a configuração de compilação; consulte o resultado real antes de instalar. 

## Uso e limitações
Na primeira abertura, configure a única conta local (senha de pelo menos 12 caracteres); não há cadastro público. O banco SQLite fica no armazenamento privado do aplicativo, não no GitHub. A senha usa PBKDF2 com salt; o banco não tem criptografia adicional. Não há sincronização entre aparelhos nem versão web nesta versão nativa. Limpar dados/desinstalar remove as informações; ainda não há backup integrado. Não use dados internos reais sem autorização e revisão de segurança. Notificações locais requerem permissão e podem atrasar devido ao Android; impressão depende de serviço de impressão. Exportação usa seletor de arquivos; documentos exportados são responsabilidade do usuário.

## Validação
O código ainda exige compilação e testes reais no Android. Não há confirmação de homologação, entrega de notificações, impressão física, responsividade ou funcionamento integral. A versão PWA anterior não está publicada neste repositório.
