package util;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ArquivoUtil {

    private static final String PASTA = "dados/";

    public static void inicializar() {
        new File(PASTA).mkdirs();
    }

    public static void gravar(String nomeArquivo, List<String> linhas) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(PASTA + nomeArquivo))) {
            for (String linha : linhas) {
                writer.write(linha);
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Erro ao gravar " + nomeArquivo + ": " + e.getMessage());
        }
    }

    public static List<String> ler(String nomeArquivo) {
        List<String> linhas = new ArrayList<>();
        File arquivo = new File(PASTA + nomeArquivo);
        if (!arquivo.exists()) return linhas;

        try (BufferedReader reader = new BufferedReader(new FileReader(arquivo))) {
            String linha;
            while ((linha = reader.readLine()) != null) {
                if (!linha.isBlank()) linhas.add(linha.trim());
            }
        } catch (IOException e) {
            System.err.println("Erro ao ler " + nomeArquivo + ": " + e.getMessage());
        }
        return linhas;
    }
}
