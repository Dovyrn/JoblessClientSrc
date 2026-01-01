package dev.dov.jobless.client.render.shader.api;

import org.joml.Matrix4f;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL43;
import org.lwjgl.system.MemoryStack;

import java.nio.FloatBuffer;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class GLShaderUniforms {

    private static final Map<String, Integer> LOCATION_CACHE = new ConcurrentHashMap<>();

    private static int getLocation(final int programId, final String name) {
        String key = programId + ":" + name;
        return LOCATION_CACHE.computeIfAbsent(key, k -> GL20.glGetUniformLocation(programId, name));
    }

    public static void uniformFB(final int programId, final String name, final FloatBuffer floatBuffer) {
        GL20.glUniform1fv(getLocation(programId, name), floatBuffer);
    }

    public static void uniform1i(final int programId, final String name, final int i) {
        GL20.glUniform1i(getLocation(programId, name), i);
    }

    public static void uniform1ui(final int programId, final String name, final int i) {
        GL43.glUniform1ui(getLocation(programId,name),i);
    }

    public static void uniform2i(final int programId, final String name, final int i, final int j) {
        GL20.glUniform2i(getLocation(programId, name), i, j);
    }

    public static void uniform1f(final int programId, final String name, final float f) {
        GL20.glUniform1f(getLocation(programId, name), f);
    }

    public static void uniform2f(final int programId, final String name, final float f, final float g) {
        GL20.glUniform2f(getLocation(programId, name), f, g);
    }

    public static void uniform3f(final int programId, final String name, final float f, final float g, final float h) {
        GL20.glUniform3f(getLocation(programId, name), f, g, h);
    }
    public static void uniform3i(final int programId, final String name, final int f, final int g, final int h){
        GL20.glUniform3i(getLocation(programId,name),f,h,g);
    }

    public static void uniform4f(final int programId, final String name, final float f, final float g, final float h, final float i) {
        GL20.glUniform4f(getLocation(programId, name), f, g, h, i);
    }

    public static void uniformMatrix4f(final int programId, final String name, final Matrix4f matrix) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            FloatBuffer buffer = stack.mallocFloat(16);
            matrix.get(buffer);
            GL20.glUniformMatrix4fv(getLocation(programId, name), false, buffer);
        }
    }
}