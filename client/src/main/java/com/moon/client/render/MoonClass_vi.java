package com.moon.client.render;
import lombok.Getter;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.StringReader;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.SneakyThrows;
import org.apache.commons.io.IOUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import org.tinylog.Logger;
import org.tinylog.TaggedLogger;

public class MoonClass_vi {
    public static boolean ES_FALLBACK = false;
    private static boolean ES_DETECTED = false;
    private static final Pattern Km = Pattern.compile("#include <(?<path>.*)>");
    private static final TaggedLogger Kn = Logger.tag("engine/shaders");
    @Getter
    private int Ko;

    public MoonClass_vi(String vertexPath, String fragmentPath, boolean secondaryColor) {
        MoonClass_rw backend = MoonClass_rx.uy();
        int vertexShader = this.a(vertexPath, 35633, backend.a(35633, this.aS(vertexPath)));
        int fragmentShader = this.a(fragmentPath, 35632, backend.a(35632, this.aS(fragmentPath)));
        if (vertexShader != -1 && fragmentShader != -1) {
            this.Ko = GL20.glCreateProgram();
            GL20.glAttachShader(this.Ko, vertexShader);
            GL20.glAttachShader(this.Ko, fragmentShader);
            if (secondaryColor) {
                Kn.info("Enabling optional / secondary color for " + vertexPath + " and " + fragmentPath);
            }

            backend.a(this.Ko, secondaryColor);
            GL20.glLinkProgram(this.Ko);
            if (GL20.glGetProgrami(this.Ko, 35714) != 1) {
                Kn.error(
                    "Failed to link shaders with vertex path: {} and fragment path: {} ({}): {}",
                    vertexPath,
                    fragmentPath,
                    backend.name(),
                    GL20.glGetProgramInfoLog(this.Ko, 2048)
                );
                return;
            }

            Kn.info("Successfully linked shaders with vertex path: {} and fragment path: {}", vertexPath, fragmentPath);
        }
    }

    public void xH() {
        GL20.glUseProgram(this.Ko);
    }

    private static void ensureEsDetected() {
        if (!ES_DETECTED) {
            ES_DETECTED = true;
            ES_FALLBACK = detectEsContext();
        }
    }

    public static boolean isEsContext() {
        ensureEsDetected();
        return ES_FALLBACK;
    }

    private static Boolean zink;

    public static boolean isZink() {
        if (zink == null) {
            try {
                String renderer = GL11.glGetString(GL11.GL_RENDERER);
                zink = renderer != null && renderer.toLowerCase(java.util.Locale.ROOT).contains("zink");
            } catch (Throwable throwable) {
                zink = false;
            }
        }

        return zink;
    }

    private static boolean detectEsContext() {
        if (Boolean.getBoolean("moon.renderer.es")) {
            return true;
        }

        try {
            String version = GL11.glGetString(GL11.GL_VERSION);
            String renderer = GL11.glGetString(GL11.GL_RENDERER);
            String shadingLanguage = GL11.glGetString(0x8B8C);
            return containsIgnoreCase(version, "MobileGlues")
                || containsIgnoreCase(version, "OpenGL ES")
                || containsIgnoreCase(renderer, "OpenGL ES")
                || containsIgnoreCase(shadingLanguage, "OpenGL ES");
        } catch (Throwable throwable) {
            return false;
        }
    }

    private static boolean containsIgnoreCase(String value, String needle) {
        return value != null && value.toLowerCase(java.util.Locale.ROOT).contains(needle.toLowerCase(java.util.Locale.ROOT));
    }

    private int a(String path, int type, String source) {
        ensureEsDetected();
        boolean es = ES_FALLBACK;
        String shaderSource = es && source != null ? aV(source) : source;
        int shaderId = GL20.glCreateShader(type);
        GL20.glShaderSource(shaderId, shaderSource);
        GL20.glCompileShader(shaderId);
        if (GL20.glGetShaderi(shaderId, 35713) == 1) {
            return shaderId;
        }

        String desktopLog = GL20.glGetShaderInfoLog(shaderId, 2048);
        GL20.glDeleteShader(shaderId);

        if (!es && source != null && source.contains("#version 330")) {
            String esSource = aV(source);
            int esShaderId = GL20.glCreateShader(type);
            GL20.glShaderSource(esShaderId, esSource);
            GL20.glCompileShader(esShaderId);
            if (GL20.glGetShaderi(esShaderId, 35713) == 1) {
                ES_FALLBACK = true;
                Kn.info("Compiled shader {} using GLSL ES fallback", path);
                return esShaderId;
            }

            Kn.error(
                "Failed to compile shader {} with desktop GLSL ({}) and GLSL ES fallback ({})",
                path,
                desktopLog,
                GL20.glGetShaderInfoLog(esShaderId, 2048)
            );
            GL20.glDeleteShader(esShaderId);
            return -1;
        }

        Kn.error("Failed to compile shader {} ({}): {}", path, MoonClass_rx.uy().name(), desktopLog);
        return -1;
    }

    private static String aV(String source) {
        StringBuilder result = new StringBuilder(source.length() + 256);
        result.append("#version 320 es\n");
        result.append("precision highp float;\n");
        result.append("precision highp int;\n");
        result.append("precision highp sampler2D;\n");

        for (String line : source.split("\\r?\\n", -1)) {
            String trimmed = line.trim();
            if (trimmed.startsWith("#version")) {
                continue;
            }

            if (trimmed.matches("out\\s+vec4\\s+fragColor\\s*;")) {
                line = "layout(location = 0) out vec4 fragColor;";
            } else if (trimmed.matches("out\\s+vec4\\s+optionalColor\\s*;")) {
                line = "layout(location = 1) out vec4 optionalColor;";
            }

            line = line.replace("texture2D(", "texture(");
            line = line.replace("textureCube(", "texture(");
            result.append(line).append('\n');
        }

        return result.toString();
    }

    @SneakyThrows
    private String aS(String path) {
        InputStream inputStream = this.getClass().getResourceAsStream(String.format("/engine/shaders/%s", path));
        if (inputStream == null) {
            Kn.error("Could not find input shader file {}", new Object[]{path});
            return null;
        } else {
            byte[] bytes = IOUtils.toByteArray(inputStream);
            return this.aT(new String(bytes));
        }
    }

    private String aT(String source) {
        StringBuilder result = new StringBuilder();

        String line;
        try (BufferedReader reader = new BufferedReader(new StringReader(source))) {
            while ((line = reader.readLine()) != null) {
                result.append(line.startsWith("#include") ? this.aU(line) : line).append("\n");
            }
        } catch (Exception exception) {
            exception.printStackTrace();
        }

        return result.toString();
    }

    private String aU(String line) {
        Matcher matcher = Km.matcher(line);
        if (!matcher.matches()) {
            Kn.error("Invalid import statement: {}", new Object[]{line});
            return line;
        } else {
            String includePath = matcher.group("path");
            return this.aS(includePath);
        }
    }
}
