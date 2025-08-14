package utils;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import model.Jogo;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class JsonUtils {
    private static final String DIR_PATH = "data";
    private static final String FILE_PATH = DIR_PATH + "/save.json";
    private static final Gson gson = new Gson();

    public static List<Jogo> carregarJogos() {
        try {
            File file = new File(FILE_PATH);
            if (!file.exists()) return new ArrayList<>();

            Type listType = new TypeToken<ArrayList<Jogo>>() {}.getType();
            return gson.fromJson(new FileReader(file), listType);
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public static void salvarJogos(List<Jogo> jogos) {
        try {
            File dir = new File(DIR_PATH);
            if (!dir.exists()) dir.mkdirs();

            try (FileWriter writer = new FileWriter(FILE_PATH)) {
                gson.toJson(jogos, writer);
            }

            System.out.println("Jogos salvos em: " + new File(FILE_PATH).getAbsolutePath());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
