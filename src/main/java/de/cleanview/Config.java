package de.cleanview;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("cleanview.json");
    private static Map<String, Boolean> flags = new LinkedHashMap<>();

    public static boolean on(String key) {
        return flags.getOrDefault(key, false);
    }

    public static void flip(String key) {
        flags.put(key, !on(key));
    }

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                Map<String, Boolean> m = GSON.fromJson(Files.readString(FILE),
                        new TypeToken<LinkedHashMap<String, Boolean>>() {}.getType());
                if (m != null) flags = m;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(flags));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /** Partikel, die gerade ausgeblendet werden sollen. */
    public static boolean blocksParticle(ParticleType<?> t) {
        if (on("explosion") && (t == ParticleTypes.EXPLOSION || t == ParticleTypes.EXPLOSION_EMITTER)) return true;
        if (on("potion") && (t == ParticleTypes.ENTITY_EFFECT || t == ParticleTypes.EFFECT
                || t == ParticleTypes.INSTANT_EFFECT || t == ParticleTypes.WITCH)) return true;
        if (on("smoke") && (t == ParticleTypes.SMOKE || t == ParticleTypes.LARGE_SMOKE)) return true;
        if (on("totem") && t == ParticleTypes.TOTEM_OF_UNDYING) return true;
        if (on("blockbreak") && t == ParticleTypes.BLOCK) return true;
        return false;
    }

    /**
     * Setzt die Vanilla-Optionen. Eingeschaltete Features werden erzwungen;
     * ausgeschaltete werden nur zurückgesetzt, wenn restore=true (beim Klick im Menü).
     */
    public static void applyOptions(Options o, boolean restore) {
        set(o.damageTiltStrength(), on("tilt"), 0.0, 1.0, restore);
        set(o.screenEffectScale(), on("distortion"), 0.0, 1.0, restore);
        set(o.fovEffectScale(), on("fov"), 0.0, 1.0, restore);
        set(o.bobView(), on("bob"), false, true, restore);
        set(o.hideLightningFlash(), on("lightning"), true, false, restore);
        set(o.darknessEffectScale(), on("darkness"), 0.0, 1.0, restore);
        set(o.glintStrength(), on("glint"), 0.0, 0.75, restore);
        set(o.entityShadows(), on("shadows"), false, true, restore);
    }

    private static <T> void set(OptionInstance<T> opt, boolean enabled, T clean, T vanilla, boolean restore) {
        if (enabled) {
            if (!opt.get().equals(clean)) opt.set(clean);
        } else if (restore && !opt.get().equals(vanilla)) {
            opt.set(vanilla);
        }
    }
}
