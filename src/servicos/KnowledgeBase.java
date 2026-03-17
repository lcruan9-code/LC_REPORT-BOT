package servicos;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;

public class KnowledgeBase {
    
    public static String carregar() {
        String caminhoArquivo = System.getProperty("user.dir") + File.separator + "erp_ai_knowledge.txt";
        File file = new File(caminhoArquivo);
        
        // Se o arquivo não existe do lado de fora, extrai de dentro do .jar
        if (!file.exists()) {
            System.out.println("Arquivo de conhecimento não encontrado. Extraindo do sistema...");
            try (InputStream in = KnowledgeBase.class.getResourceAsStream("/erp_ai_knowledge.txt");
                 FileOutputStream out = new FileOutputStream(file)) {
                 
                if (in == null) {
                    System.err.println("ERRO: erp_ai_knowledge.txt não foi encontrado dentro da pasta src do projeto!");
                    return "Erro: Base de conhecimento não embutida no sistema.";
                }
                
                byte[] buffer = new byte[1024];
                int bytesRead;
                while ((bytesRead = in.read(buffer)) != -1) {
                    out.write(buffer, 0, bytesRead);
                }
                System.out.println("Arquivo extraído com sucesso para: " + caminhoArquivo);
                
            } catch (IOException e) {
                System.err.println("Erro ao extrair o arquivo: " + e.getMessage());
                return "Erro ao extrair base de conhecimento.";
            }
        }

        // Agora lê o arquivo normalmente
        StringBuilder content = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                content.append(line).append("\n");
            }
        } catch (IOException e) {
            System.err.println("Erro ao ler base de conhecimento: " + e.getMessage());
            return "Erro de leitura.";
        }
        
        return content.toString();
    }
    
    // NOVO MÉTODO: Filtra o TXT gigante e devolve só o que importa para a pergunta
    public static String buscarContextoRelevante(String pergunta) {
        String arquivoCompleto = carregar(); // Carrega tudo
        
        // Pega as palavras da pergunta (limpa pontuações)
        String[] palavrasPergunta = pergunta.toLowerCase().replace("?", "").replace(",", "").split(" ");
        
        StringBuilder contextoFiltrado = new StringBuilder();
        // Divide o texto pelos tracinhos que separam os relatórios
        String[] relatorios = arquivoCompleto.split("--------------------------------------------------");
        
        int adicionados = 0;
        for (String rel : relatorios) {
            String relLower = rel.toLowerCase();
            boolean temRelacao = false;
            
            // Verifica se alguma palavra da pergunta existe dentro deste relatório
            for (String p : palavrasPergunta) {
                // Ignora palavras curtas como "os", "de", "com"
                if (p.length() > 3 && relLower.contains(p)) {
                    temRelacao = true;
                    break;
                }
            }
            
            // Se o relatório fala do assunto da pergunta, adiciona no contexto da IA
            if (temRelacao) {
                contextoFiltrado.append(rel.trim()).append("\n--------------------------------------------------\n");
                adicionados++;
            }
            
            // TRAVA DE SEGURANÇA: Manda no máximo os 8 relatórios mais relevantes para nunca estourar o limite
            if (adicionados >= 8) {
                break;
            }
        }
        
        // Se a pessoa perguntou algo que não bateu com nenhuma palavra, manda só um pedaço pequeno
        if (contextoFiltrado.length() == 0) {
            return arquivoCompleto.substring(0, Math.min(arquivoCompleto.length(), 2000));
        }
        
        return contextoFiltrado.toString();
    }
}