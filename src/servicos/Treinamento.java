package servicos;

import java.util.HashMap;
import java.util.Map;

public class Treinamento {

    private static final Map<String, String> conhecimentoMapeado = new HashMap<>();

    static {
        
        
        //AJUSTE DE PRODUTOS
        conhecimentoMapeado.put("produto", "CONTEXTO PRODUTO: Tabela 'produto' (p). "
            + "REGRAS DE LIGAÇÃO (JOINs): "
            + "- Para Grupo Tributação: JOIN grupotributacao gt ON p.id_grupotributacao = gt.id (Pegar gt.nome). "
            + "- Para Unidade: JOIN unidade u ON p.id_unidade = u.id (Pegar u.descricao). "
            + "- Para fabricante: JOIN fabricante m ON p.id_fabricante = m.id (Pegar m.nome). "
            + "- Para Grupo: JOIN categoria g ON p.id_categoria = g.id (Pegar g.nome). "
            + "IMPORTANTE: Nunca exiba id_grupotributacao ou id_unidade. Exiba sempre o NOME ou DESCRIÇÃO das tabelas relacionadas.");
                // --- Ajuste no Contexto de Vendas ---
        conhecimentoMapeado.put("venda", "CONTEXTO VENDAS: Tabela 'venda' (v). "
                + "COLUNAS PRINCIPAIS: v.id, v.data_venda, c.nome AS cliente, v.total_venda, v.status. " // IA focará nestas
                + "JOINS: v.id_cliente = c.id. "
                + "STATUS: VN=Normal, VF=Fiscal, VC=Cancelada.");

        // --- Ajuste no Contexto de Estoque ---
        conhecimentoMapeado.put("estoque", "CONTEXTO ESTOQUE: Tabela 'produto' (p). "
                + "COLUNAS PRINCIPAIS: p.id, p.nome, p.preco_venda, e.quantidade AS estoque, u.descricao AS un. "
                + "JOINS: p.id = e.id_produto JOIN unidade u ON p.id_unidade = u.id.");

        conhecimentoMapeado.put("empresa", "CONTEXTO EMPRESA: Tabela 'empresa' (emp). "
        + "CAMPOS: id, fantasia, cnpj, fone, endereco. "
        + "DICA: O id_empresa das tabelas de venda/saida liga no id da tabela empresa.");
        
        // --- 1. VENDAS (Transação Comercial - Tabela: venda) ---
        conhecimentoMapeado.put("venda", "CONTEXTO VENDAS: Tabela 'venda' (v) e 'vendadet' (vd). "
                + "STATUS: 'VN'(Normal), 'VF'(Fiscal), 'VC'(Cancelada), 'VCT'(Cancelada Tela). "
                + "JOINS: v.id = vd.id_venda JOIN cliente c ON v.id_cliente = c.id. "
                + "IMPORTANTE: Use 'venda' apenas para pedidos e transações comerciais.");

        // --- 2. SAÍDAS (Movimentação Física - Tabela: saida) ---
        conhecimentoMapeado.put("saida", "CONTEXTO SAÍDAS: Tabela 'saida' (s) e 'saidadet' (sd). "
                + "DIFERENÇA: Saída é remessa, transferência ou baixa, NÃO é a venda comercial. "
                + "JOINS: s.id = sd.id_saida. Pode ter id_cliente ou id_fornecedor.");

        // --- 3. CLIENTES E FORNECEDORES (Tabelas Distintas) ---
        conhecimentoMapeado.put("cliente", "TABELA: cliente (cli). Campos: id, nome, cpf_cnpj, telefone.");
        conhecimentoMapeado.put("fornecedor", "TABELA: fornecedor (for). Campos: id, razao, cnpj_cpf, fone.");

        // --- 4. ESTOQUE E PRODUTOS ---
        conhecimentoMapeado.put("estoque", "TABELAS: produto (p), estoque (e), unidade (u). "
                + "REGRA: Saldo atual em e.quantidade. Join p.id = e.id_produto.");

        // --- 5. FINANCEIRO ---
        conhecimentoMapeado.put("financeiro", "TABELAS: receber (r), pagar (p), caixa (cx). "
                + "STATUS: 'AB'(Aberto), 'QU'(Quitado).");
    }

    public static String obterPromptSistema(String perguntaUsuario) {
        String p = perguntaUsuario.toLowerCase();
        StringBuilder prompt = new StringBuilder();
        prompt.append("- Ao listar produtos ou vendas, substitua IDs de tabelas estrangeiras pelos seus respectivos NOME, FANTASIA ou DESCRIÇÃO.\n")
        .append("- Exemplo: Em vez de id_grupotributacao, faça join e traga o nome do grupo tributário.\n");
        // COMANDO CRÍTICO: FORÇAR APENAS SQL
        prompt.append("SISTEMA: Você é um gerador de SQL para MySQL 5.5.\n")
              .append("ORDEM SUPREMA: Responda UNICAMENTE o código SQL. ")
              .append("É PROIBIDO escrever qualquer texto, saudação, explicação ou comentário. ")
              .append("Se você escrever qualquer palavra que não seja SQL, o sistema irá travar.\n\n")
              .append("REGRAS TÉCNICAS:\n")
              .append("- Use LIMIT 100 sempre.\n")
              .append("- Use LIKE '%...%' para nomes.\n")
              .append("- Diferencie 'venda' (comercial) de 'saida' (estoque).\n")
              .append("- Clientes estão na tabela 'cliente' e fornecedores na tabela 'fornecedor'.\n\n")
              .append("CONHECIMENTO ADICIONAL:\n");

        boolean encontrou = false;
        for (Map.Entry<String, String> entry : conhecimentoMapeado.entrySet()) {
            if (p.contains(entry.getKey())) {
                prompt.append("### ").append(entry.getValue()).append("\n");
                encontrou = true;
            }
        }

        if (!encontrou) {
            prompt.append("### Use as tabelas: venda, cliente, produto.\n");
        }

        return prompt.toString();
    }
}