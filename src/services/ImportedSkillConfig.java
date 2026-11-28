package services;

import java.io.FileReader;
import java.util.HashMap;
import java.util.Map;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import utils.Logger;

public class ImportedSkillConfig {

    private static final String CONFIG_PATH = "data/config/imported_skills.json";
    private static final Map<Integer, ImportedSkillConfig> CONFIGS = new HashMap<>();
    private static boolean loaded;

    public int templateId;
    public int effectId;
    public int range;
    public int damagePercent;
    public int visualSkillId;
    public byte layer;
    public byte loop;
    public short loopCount;
    public byte stand;
    public boolean active;

    public static ImportedSkillConfig get(int templateId) {
        load();
        ImportedSkillConfig config = CONFIGS.get(templateId);
        return config != null && config.active ? config : null;
    }

    private static synchronized void load() {
        if (loaded) {
            return;
        }
        loaded = true;
        try (FileReader reader = new FileReader(CONFIG_PATH)) {
            JSONArray array = (JSONArray) new JSONParser().parse(reader);
            for (Object value : array) {
                if (!(value instanceof JSONObject)) {
                    continue;
                }
                JSONObject obj = (JSONObject) value;
                ImportedSkillConfig config = new ImportedSkillConfig();
                config.templateId = intValue(obj, "templateId", -1);
                config.effectId = intValue(obj, "effectId", -1);
                config.range = intValue(obj, "range", 120);
                config.damagePercent = intValue(obj, "damagePercent", 100);
                config.visualSkillId = intValue(obj, "visualSkillId", 0);
                config.layer = (byte) intValue(obj, "layer", 3);
                config.loop = (byte) intValue(obj, "loop", 1);
                config.loopCount = (short) intValue(obj, "loopCount", 1);
                config.stand = (byte) intValue(obj, "stand", 0);
                config.active = boolValue(obj, "active", true);
                if (config.templateId >= 0) {
                    CONFIGS.put(config.templateId, config);
                }
            }
            Logger.success("Loaded imported skill configs: " + CONFIGS.size() + "\n");
        } catch (Exception ignored) {
            Logger.warning("No imported skill config loaded from " + CONFIG_PATH + "\n");
        }
    }

    private static int intValue(JSONObject obj, String key, int defaultValue) {
        Object value = obj.get(key);
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        if (value != null) {
            try {
                return Integer.parseInt(String.valueOf(value));
            } catch (NumberFormatException ignored) {
            }
        }
        return defaultValue;
    }

    private static boolean boolValue(JSONObject obj, String key, boolean defaultValue) {
        Object value = obj.get(key);
        if (value instanceof Boolean) {
            return (Boolean) value;
        }
        if (value != null) {
            return Boolean.parseBoolean(String.valueOf(value));
        }
        return defaultValue;
    }
}
