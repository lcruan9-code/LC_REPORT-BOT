package servicos;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;

public class AprendizadoIA {

// Isso pega a pasta onde o .jar está executando no cliente
private static final String RAIZ = System.getProperty("user.dir");
private static final String ARQUIVO = RAIZ + File.separator + "regras_aprendidas.txt";
    public static String carregarRegras() {
        File file = new File(ARQUIVO);
        if (!file.exists()) {
            return "";
        }

        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String linha;
            while ((linha = br.readLine()) != null) {
                sb.append("- ").append(linha).append("\n");
            }
        } catch (Exception e) {
            System.err.println("Erro ao carregar regras aprendidas: " + e.getMessage());
        }
        return sb.toString();
    }

    public static void salvarRegra(String regra) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(ARQUIVO, true))) {
            bw.write(regra);
            bw.newLine();
        } catch (Exception e) {
            System.err.println("Erro ao salvar regra: " + e.getMessage());
        }
    }
}