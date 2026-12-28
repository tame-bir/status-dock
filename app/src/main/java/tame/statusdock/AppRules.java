package et.tame.statusdock;

import java.util.LinkedHashMap;
import java.util.Map;

public final class AppRules {
    private AppRules() {
    }

    public static Map<String, int[]> parse(String value) {
        LinkedHashMap<String, int[]> rules = new LinkedHashMap<>();
        if (value == null || value.trim().isEmpty()) {
            return rules;
        }

        for (String line : value.split("\\n")) {
            String[] fields = line.split("\\|");
            if (fields.length != 3) {
                continue;
            }
            try {
                String packageName = fields[0].trim();
                int mode = Integer.parseInt(fields[1].trim());
                int color = Integer.parseInt(fields[2].trim());
                if (!packageName.isEmpty() && mode >= 0 && mode <= 2
                        && color >= 0 && color <= 0xFFFFFF) {
                    rules.put(packageName, new int[]{mode, color});
                }
            } catch (NumberFormatException ignored) {
            }
        }
        return rules;
    }

    public static String serialize(Map<String, int[]> rules) {
        if (rules == null || rules.isEmpty()) {
            return "";
        }
        StringBuilder output = new StringBuilder();
        for (Map.Entry<String, int[]> entry : rules.entrySet()) {
            int[] rule = entry.getValue();
            if (entry.getKey() == null || entry.getKey().trim().isEmpty()
                    || rule == null || rule.length != 2
                    || rule[0] < 0 || rule[0] > 2
                    || rule[1] < 0 || rule[1] > 0xFFFFFF) {
                continue;
            }
            if (output.length() > 0) {
                output.append('\n');
            }
            output.append(entry.getKey().trim())
                    .append('|').append(rule[0])
                    .append('|').append(rule[1]);
        }
        return output.toString();
    }
}
