package industries.angelic.depensurer.core;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Reads a boolean from a Forge config file as plain text: the coremod runs before Forge loads any config. Categories
 * are matched ignoring case, as Forge writes them lower case.
 */
public final class ConfigSwitch {

    private ConfigSwitch() {}

    /**
     * @param gate {@code "<file in configDir>:<category>[.<subcategory>...].<key>"}
     * @return whether the key is a true boolean; false when the file or key is missing or the gate is malformed
     */
    public static boolean isOn(File configDir, String gate) {
        int colon = gate.indexOf(':');
        int dot = gate.lastIndexOf('.');
        if (colon <= 0 || dot <= colon + 1 || dot == gate.length() - 1) {
            return false;
        }
        File file = new File(configDir, gate.substring(0, colon));
        String category = gate.substring(colon + 1, dot)
            .toLowerCase(Locale.ROOT);
        String key = gate.substring(dot + 1);
        if (!file.isFile()) {
            return false;
        }
        List<String> path = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
            new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                if (line.endsWith("{")) {
                    path.add(
                        unquote(
                            line.substring(0, line.length() - 1)
                                .trim()).toLowerCase(Locale.ROOT));
                } else if (line.equals("}")) {
                    if (!path.isEmpty()) {
                        path.remove(path.size() - 1);
                    }
                } else if (line.startsWith("B:")) {
                    int equals = line.indexOf('=');
                    if (equals > 2 && unquote(
                        line.substring(2, equals)
                            .trim()).equals(key)
                        && String.join(".", path)
                            .equals(category)) {
                        return line.substring(equals + 1)
                            .trim()
                            .equalsIgnoreCase("true");
                    }
                }
            }
        } catch (IOException e) {
            return false;
        }
        return false;
    }

    private static String unquote(String text) {
        return text.length() >= 2 && text.startsWith("\"") && text.endsWith("\"") ? text.substring(1, text.length() - 1)
            : text;
    }
}
