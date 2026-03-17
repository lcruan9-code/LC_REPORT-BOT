package servicos;

import java.util.ArrayList;
import java.util.List;

public class ContextoIA {

    // Guarda as últimas 6 interações para a IA ter memória do que está acontecendo
    private static List<String> historicoConversa = new ArrayList<>();
    private static final int LIMITE_HISTORICO = 6;

    public static String gerarContexto(String pergunta) {
        // AGORA ELE USA O FILTRO INTELIGENTE!
        String conhecimento = KnowledgeBase.buscarContextoRelevante(pergunta);
        String regrasAprendidas = AprendizadoIA.carregarRegras();
        // ... (o resto continua exatamente igual)
        
        StringBuilder prompt = new StringBuilder();
        
        prompt.append("Atue como um especialista em banco de dados MySQL 5.5 para o ERP da LC Sistemas.\n");
        prompt.append("Sua tarefa é transformar a pergunta do usuário em um comando SQL válido.\n\n");
        
        // --- INJEÇÃO DA MEMÓRIA DE CORREÇÕES (PRIORIDADE MÁXIMA) ---
        if (!regrasAprendidas.isEmpty()) {
            prompt.append("### REGRAS APRENDIDAS (PRIORIDADE MÁXIMA):\n");
            prompt.append("Siga as regras abaixo estritamente. Elas sobrescrevem qualquer outra informação ou alias da base de conhecimento:\n");
            prompt.append(regrasAprendidas).append("\n\n");
        }
        
        prompt.append("### BASE DE CONHECIMENTO DO ERP (PODE CONTER ALIASES):\n");
        prompt.append(conhecimento).append("\n\n");
        
        prompt.append("### REGRAS CRÍTICAS DE OURO:\n");
        prompt.append("1. Responda APENAS o código SQL puro.\n");
        prompt.append("2. NUNCA invente colunas. Se a regra aprendida diz que a coluna é 'quantidade', não use 'saldo' nem 'estoque' no SELECT.\n");
        prompt.append("3. Se você criar um ALIAS (ex: sum(quantidade) as estoque), você deve usar esse alias no ORDER BY, mas no SELECT e WHERE use os nomes REAIS das colunas.\n");
        prompt.append("4. IMPORTANTE: A base de conhecimento dos relatórios Jasper contém erros de nomes de colunas (Aliases). IGNORE-OS se houver uma 'REGRA APRENDIDA' sobre essa tabela.\n");
        prompt.append("5. Sempre use LIMIT 100.\n\n");
        prompt.append("### REGRAS CRÍTICAS DE OURO (NUNCA VIOLE):\n");
        prompt.append("1. Sua resposta deve conter UNICAMENTE o código SQL. É PROIBIDO incluir explicações, saudações, comentários ou justificativas.\n");
        prompt.append("2. Se você escrever qualquer texto que não seja SQL, o sistema do cliente irá travar. Seja direto.\n");
        prompt.append("3. Se a pergunta for uma continuação, use o histórico para montar o novo SQL completo.\n");
        prompt.append("4. Use LIMIT 100 sempre.\n\n");
        prompt.append("5. NUNCA use variáveis do JasperReports (ex: $P{empresa}, $P!{tipo}) no SQL. Remova completamente qualquer linha do WHERE que dependa dessas variáveis.\n");
        prompt.append("### REGRAS CRÍTICAS DE OURO (NUNCA VIOLE):\n");
        prompt.append("1. Responda UNICAMENTE com o código SQL puro. Zero explicações ou textos adicionais.\n");
        prompt.append("2. PROIBIDO INVENTAR VALORES: Nunca invente textos como 'suaparâmetro' ou 'suadata' para preencher o WHERE. Se o Jasper exigia um parâmetro ($P{}), APAGUE essa condição inteira do WHERE e traga os dados sem esse filtro.\n");
        prompt.append("3. PROIBIDO INVENTAR COLUNAS: Só use colunas básicas (id, nome, etc) ou as que estiverem confirmadas nas 'Regras Aprendidas'. Nunca tente adivinhar colunas como 'complemento', 'obs' ou 'referencia' se não tiver certeza.\n");
        prompt.append("4. Ao listar tabelas genéricas como clientes ou produtos, traga no máximo 5 ou 6 colunas principais para o PDF ficar legível.\n");
        prompt.append("5. Sempre finalize com LIMIT 100.\n\n");
        prompt.append("### REGRAS CRÍTICAS DE SEGURANÇA E FORMATAÇÃO (NUNCA VIOLE):\n");
        prompt.append("1. SEGURANÇA MÁXIMA: É ESTRITAMENTE PROIBIDO gerar comandos DELETE, UPDATE, INSERT, DROP, ALTER ou qualquer DML/DDL.\n");
        prompt.append("2. VOCÊ SÓ PODE GERAR COMANDOS 'SELECT'. Nenhuma exceção.\n");
        prompt.append("3. Se o usuário pedir para 'retirar', 'remover', 'tirar' ou 'ignorar' algo, ele está pedindo um FILTRO para esconder da tela (ex: WHERE id NOT IN (1, 2) ou WHERE id != 1). NUNCA apague dados do banco.\n");
        prompt.append("4. Responda UNICAMENTE com o código SQL puro. Zero explicações ou textos adicionais.\n");
        prompt.append("5. PROIBIDO INVENTAR VALORES: Nunca invente textos como 'suaparâmetro'. Se o Jasper exigia um parâmetro ($P{}), APAGUE essa condição inteira do WHERE.\n");
        prompt.append("6. Sempre finalize com LIMIT 100.\n\n");
        
        
        if (!historicoConversa.isEmpty()) {
            prompt.append("### HISTÓRICO DA CONVERSA RECENTE:\n");
            for (String fala : historicoConversa) {
                prompt.append(fala).append("\n");
            }
            prompt.append("\n");
        }
        
        prompt.append("### PERGUNTA ATUAL DO USUÁRIO:\n");
        prompt.append(pergunta).append("\n\n");
        
        prompt.append("### SQL GERADO:");

        return prompt.toString();
    }
    // Método para ser chamado na TelaChatIA DEPOIS que a IA responder
    public static void adicionarAoHistorico(String perguntaUsuario, String respostaSQL) {
        historicoConversa.add("Usuário: " + perguntaUsuario);
        historicoConversa.add("IA (SQL): " + respostaSQL);
        
        // Remove as mensagens mais antigas para não estourar o limite de tokens da API
        while (historicoConversa.size() > LIMITE_HISTORICO) {
            historicoConversa.remove(0);
        }
    }
    
    // Método para limpar a memória caso o cliente mude de assunto completamente
    public static void limparHistorico() {
        historicoConversa.clear();
    }
}