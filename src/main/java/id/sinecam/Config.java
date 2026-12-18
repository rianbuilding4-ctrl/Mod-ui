package id.sinecam;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    public boolean aktif = true;
    public float kehalusan = 7.0f;
    public float goyangTangan = 1.0f;
    public float goyangJalan = 1.0f;
    public float miring = 1.0f;
    public float menoleh = 1.0f;
    public float naikTurun = 1.0f;
    public float getaran = 1.0f;

    public static final Config I = load();

    private static Config load() {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        Path path = FabricLoader.getInstance().getConfigDir().resolve("sinecam.json");
        try {
            if (Files.exists(path)) {
                Config c = gson.fromJson(Files.readString(path), Config.class);
                if (c != null) return c;
            }
            Files.writeString(path, gson.toJson(new Config()));
        } catch (Exception e) {
            System.err.println("[SineCam] config: " + e.getMessage());
        }
        return new Config();
    }

    public void simpan() {
        Path path = FabricLoader.getInstance().getConfigDir().resolve("sinecam.json");
        try {
            Files.writeString(path, new GsonBuilder().setPrettyPrinting().create().toJson(this));
        } catch (Exception e) {
            System.err.println("[SineCam] config: " + e.getMessage());
        }
    }
}
