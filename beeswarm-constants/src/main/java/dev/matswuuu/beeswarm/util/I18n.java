package dev.matswuuu.beeswarm.util;

import lombok.experimental.UtilityClass;

@UtilityClass
public class I18n {

    public String of(String key, Object... args) {
        if (key == null) {
            return "null";
        } else {
            StringBuilder builder = new StringBuilder();
            if (key.startsWith("i18n.")) {
                builder.append(key);
            } else {
                builder.append("i18n.").append(key);
            }

            for (Object arg : args) {
                arg = arg == null ? "null" : arg;
                String objectInString = String.valueOf(arg);
                if (objectInString.startsWith("i18n.")) {
                    builder.append("|!|").append('(').append(objectInString).append(')');
                } else {
                    builder.append("|!|").append(objectInString);
                }
            }

            return builder.toString();
        }
    }

}
