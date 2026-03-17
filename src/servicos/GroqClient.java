package servicos;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.squareup.okhttp.*;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

public class GroqClient {
    // COLOQUE SUA CHAVE AQUI
    private static final String API_KEY = ""; 
    private static final String URL = "https://api.groq.com/openai/v1/chat/completions";

    // 1. Criamos um "Arsenal" de modelos disponíveis no Groq
    private static final String[] MODELOS = {
        "llama-3.1-8b-instant",
        "mixtral-8x7b-32768",
        "gemma2-9b-it",
        "llama-3.3-70b-versatile"
    };
    
    // Variável que lembra qual modelo estamos usando no momento
    private static int indiceModelo = 0;

    public static String enviar(String prompt) {
        OkHttpClient client = new OkHttpClient();
        client.setConnectTimeout(30, TimeUnit.SECONDS);
        client.setReadTimeout(30, TimeUnit.SECONDS);
        
        int tentativas = 0;
        int maxTentativas = MODELOS.length; // Tenta o número máximo de modelos que temos

        // Loop de Retry Automático
        while (tentativas < maxTentativas) {
            String modeloAtual = MODELOS[indiceModelo];
            System.out.println("Tentando enviar para a IA usando o modelo: " + modeloAtual);
            
            JsonObject message = new JsonObject();
            message.addProperty("role", "user");
            message.addProperty("content", prompt);
            
            com.google.gson.JsonArray messages = new com.google.gson.JsonArray();
            messages.add(message);
            
            JsonObject json = new JsonObject();
            json.addProperty("model", modeloAtual); // Injeta o modelo atual do loop
            json.add("messages", messages);

            RequestBody body = RequestBody.create(
                MediaType.parse("application/json"), json.toString());
            
            Request request = new Request.Builder()
                .url(URL)
                .addHeader("Authorization", "Bearer " + API_KEY)
                .post(body)
                .build();

            try {
                Response response = client.newCall(request).execute();
                String respBody = response.body().string();
                
                // SE DEU CERTO: Retorna o SQL e encerra o loop
                if (response.isSuccessful()) {
                    JsonObject jsonResp = new JsonParser().parse(respBody).getAsJsonObject();
                    return jsonResp.getAsJsonArray("choices")
                                   .get(0).getAsJsonObject()
                                   .get("message").getAsJsonObject()
                                   .get("content").getAsString();
                } 
                // SE DEU ERRO 429 (Limite) ou 400 (Modelo desativado): Troca de modelo!
                else if (response.code() == 429 || response.code() == 400 || response.code() == 413) {
                    System.err.println("O modelo " + modeloAtual + " falhou (Código " + response.code() + "). Pulando para o próximo...");
                    
                    // Pula para o próximo índice. Se chegar no último, volta pro 0 (Rodízio)
                    indiceModelo = (indiceModelo + 1) % MODELOS.length;
                    tentativas++; // Conta como uma tentativa falha
                    
                    // O loop 'while' vai rodar novamente imediatamente com o novo modelo!
                } 
                // OUTROS ERROS REAIS (Ex: Chave inválida)
                else {
                    System.err.println("ERRO NA API DO GROQ: CÓDIGO " + response.code());
                    System.err.println("DETALHES: " + respBody);
                    return "Erro na IA: " + response.code() + " (Veja o terminal para detalhes).";
                }
                
            } catch (Exception e) {
                System.err.println("FALHA DE COMUNICAÇÃO: " + e.getMessage());
                return "Erro interno no Java ao conectar com a IA.";
            }
        }
        
        // Se o loop acabou e todas as tentativas falharam
        return "Erro na IA: Todos os modelos do arsenal esgotaram seus limites. Aguarde um tempo para voltar a usar.";
    }
}