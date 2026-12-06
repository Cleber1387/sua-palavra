package com.cleber.palavradodia.domain

/**
 * Texto da politica de privacidade exibido no app (exigencia da Google Play para todo app).
 * A mesma politica, para o endereco publico pedido no Play Console, esta em docs/privacidade.html:
 * ao mudar aqui, mude la tambem (o teste PoliticaPrivacidadeTest confere que as duas batem).
 */
object PoliticaPrivacidade {
    const val ATUALIZADA_EM = "6 de dezembro de 2026"

    /**
     * E-mail de contato do desenvolvedor para privacidade (informado pelo Cleber em 02/12/2026).
     * Se ficar vazio, o texto remete ao e-mail de contato da pagina do app na Google Play.
     */
    const val CONTATO = "cleber1387@gmail.com"

    private val formaDeContato: String
        get() = if (CONTATO.isBlank()) "pelo e-mail de contato informado na página do app na Google Play" else "pelo e-mail $CONTATO"

    data class Secao(val titulo: String, val texto: String)

    val secoes = listOf(
        Secao(
            "Resumo",
            "O Sua Palavra funciona inteiramente no seu aparelho. Nós não coletamos, não enviamos e não " +
                "compartilhamos nenhum dado pessoal. O app não usa a internet, não tem anúncios, não exige conta " +
                "e não usa ferramentas de análise ou rastreamento."
        ),
        Secao(
            "Informações que o app usa",
            "Para personalizar as mensagens, o app guarda no seu aparelho: o nome e o gênero que você informa, " +
                "as preferências de tema, tamanho do texto e música de fundo, o horário do lembrete diário (se você o ativar) e o histórico dos versículos e frases já mostrados, para não " +
                "repeti-los. Os sentimentos que você escolhe são usados só para montar a palavra do momento. " +
                "Tudo fica no armazenamento interno do aparelho, acessível apenas pelo próprio app."
        ),
        Secao(
            "O que não fazemos",
            "Não enviamos seus dados para servidores (o app nem tem permissão de acesso à internet), não vendemos " +
                "nem compartilhamos informações com terceiros, não usamos seus dados para publicidade e não incluímos " +
                "componentes de terceiros que coletem dados."
        ),
        Secao(
            "Narração",
            "A voz que lê a palavra é gerada no próprio aparelho, sem internet. Se essa voz não puder ser usada, o app " +
                "usa o leitor de voz instalado no Android; nesse caso, o texto é processado por esse serviço do sistema, " +
                "que segue a política de privacidade do respectivo fornecedor. O app prefere vozes que funcionam sem internet."
        ),
        Secao(
            "Ligação para o CVV",
            "O botão \"Ligar para o 188\" apenas abre o discador do seu telefone com o número preenchido. O app não faz " +
                "a ligação, não tem acesso a ela e não registra se você ligou."
        ),
        Secao(
            "Lembrete diário",
            "Se você ativar o lembrete nas Configurações, o app pede permissão para mostrar notificações e agenda " +
                "um aviso por dia, no horário escolhido, pelo próprio Android. Nada é enviado para fora do aparelho. " +
                "Você pode desligar o lembrete a qualquer momento nas Configurações do app ou nas do Android."
        ),
        Secao(
            "Compartilhar",
            "O botão \"Compartilhar\" cria uma imagem só com o versículo (sem o seu nome nem a mensagem personalizada) " +
                "e abre o compartilhamento do Android. Você escolhe se e com quem compartilhar; o app não envia nada sozinho."
        ),
        Secao(
            "Backup e exclusão dos dados",
            "O app não participa do backup automático em nuvem do Android. Você pode mudar seu nome e gênero em " +
                "\"Editar perfil\". Para apagar todos os dados, use Configurações do Android > Apps > Sua Palavra > " +
                "Armazenamento > Limpar dados, ou desinstale o app: os dados são removidos do aparelho."
        ),
        Secao(
            "Crianças",
            "O app não é direcionado a crianças e não coleta dados de ninguém, de nenhuma idade."
        ),
        Secao(
            "Saúde e bem-estar",
            "O Sua Palavra oferece conforto espiritual e reflexão. Ele não faz diagnósticos e não substitui " +
                "acompanhamento médico ou psicológico profissional."
        ),
        Secao(
            "Lei Geral de Proteção de Dados (LGPD)",
            "Como nenhum dado pessoal é coletado ou tratado pelo desenvolvedor, todas as informações permanecem sob " +
                "o seu controle, no seu aparelho, conforme a Lei nº 13.709/2018."
        ),
        Secao(
            "Alterações e contato",
            "Se esta política mudar, a nova versão será publicada no app e na página da política, com a data de " +
                "atualização. Dúvidas sobre privacidade: fale conosco $formaDeContato."
        )
    )
}
