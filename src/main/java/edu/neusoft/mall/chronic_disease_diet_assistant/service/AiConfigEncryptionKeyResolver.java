package edu.neusoft.mall.chronic_disease_diet_assistant.service;

import org.springframework.util.StringUtils;

import java.io.IOException;
import java.nio.charset.Charset;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Resolves the local encryption key without placing it in application configuration. */
class AiConfigEncryptionKeyResolver {

    private final Function<String, String> windowsUserEnvironmentReader;

    AiConfigEncryptionKeyResolver() {
        this(AiConfigEncryptionKeyResolver::readWindowsUserEnvironment);
    }

    AiConfigEncryptionKeyResolver(Function<String, String> windowsUserEnvironmentReader) {
        this.windowsUserEnvironmentReader = windowsUserEnvironmentReader;
    }

    String resolve(String configuredValue, String variableName) {
        if (StringUtils.hasText(configuredValue)) {
            return configuredValue.trim();
        }
        String processValue = System.getenv(variableName);
        if (StringUtils.hasText(processValue)) {
            return processValue.trim();
        }
        return windowsUserEnvironmentReader.apply(variableName);
    }

    private static String readWindowsUserEnvironment(String variableName) {
        if (!System.getProperty("os.name", "").toLowerCase().contains("win")) {
            return "";
        }
        try {
            Process process = new ProcessBuilder("reg.exe", "query", "HKCU\\Environment", "/v", variableName)
                    .redirectErrorStream(true)
                    .start();
            if (!process.waitFor(3, TimeUnit.SECONDS) || process.exitValue() != 0) {
                return "";
            }
            String output = new String(process.getInputStream().readAllBytes(), Charset.defaultCharset());
            Pattern valueLine = Pattern.compile("(?im)^\\s*" + Pattern.quote(variableName) + "\\s+REG_\\w+\\s+(.+?)\\s*$");
            Matcher matcher = valueLine.matcher(output);
            return matcher.find() ? matcher.group(1).trim() : "";
        } catch (IOException | InterruptedException exception) {
            if (exception instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            return "";
        }
    }
}
