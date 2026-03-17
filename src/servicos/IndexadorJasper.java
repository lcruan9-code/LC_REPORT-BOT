package servicos;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class IndexadorJasper {

    // Pega o diretório atual de execução (onde fica o .jar ou a raiz do NetBeans)
    private static final String DIRETORIO_RAIZ = System.getProperty("user.dir");
    
    // Procura os relatórios dentro da pasta "rel" na raiz do projeto
    private static final String PASTA_RELATORIOS = DIRETORIO_RAIZ + File.separator + "rel";
    
    // Salva o arquivo de texto na mesma pasta raiz
    private static final String ARQUIVO_SAIDA = DIRETORIO_RAIZ + File.separator + "erp_ai_knowledge.txt";

    public static void indexar() {
        File pasta = new File(PASTA_RELATORIOS);
        
        if (!pasta.exists() || !pasta.isDirectory()) {
            System.out.println("ERRO: A pasta de relatorios não foi encontrada em: " + PASTA_RELATORIOS);
            System.out.println("Por favor, extraia o seu arquivo rel.rar criando uma pasta 'rel' neste local.");
            return;
        }

        File[] arquivos = pasta.listFiles((dir, name) -> name.endsWith(".jrxml"));

        if (arquivos == null || arquivos.length == 0) {
            System.out.println("Nenhum arquivo .jrxml (código fonte do Jasper) encontrado na pasta " + PASTA_RELATORIOS);
            System.out.println("Atenção: O sistema precisa dos arquivos .jrxml, e não dos .jasper (que são compilados).");
            return;
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ARQUIVO_SAIDA))) {
            writer.write("=== BASE DE CONHECIMENTO EXTRAÍDA DOS RELATÓRIOS JASPER ===\n\n");

            Pattern pattern = Pattern.compile("<queryString>.*?<!\\[CDATA\\[(.*?)\\]\\]>.*?</queryString>", Pattern.DOTALL);

            int count = 0;
            for (File arquivo : arquivos) {
                String conteudo = lerArquivo(arquivo);
                Matcher matcher = pattern.matcher(conteudo);

                if (matcher.find()) {
                    String sql = matcher.group(1).trim();
                    
                    writer.write("Relatório: " + arquivo.getName() + "\n");
                    writer.write("SQL Utilizado:\n" + sql + "\n");
                    writer.write("--------------------------------------------------\n");
                    count++;
                }
            }
            System.out.println("Indexação concluída com sucesso! " + count + " relatórios processados.");
            System.out.println("Arquivo de conhecimento gerado em: " + ARQUIVO_SAIDA);

        } catch (IOException e) {
            System.err.println("Erro ao tentar salvar o arquivo: " + e.getMessage());
        }
    }

    private static String lerArquivo(File arquivo) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader(arquivo))) {
            String linha;
            while ((linha = br.readLine()) != null) {
                sb.append(linha).append("\n");
            }
        }
        return sb.toString();
    }

    public static void main(String[] args) {
        indexar();
    }
}