package dev.dov.jobless.client.font;




import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.dov.jobless.client.Client;
import dev.dov.jobless.client.render.shader.api.GLShaders;
import dev.dov.jobless.client.util.impl.smoothing.Interpolation;
import dev.dov.jobless.client.util.impl.useful.Pair;
import lombok.Setter;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.render.*;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.resource.ResourceManager;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.ColorHelper;
import org.joml.Matrix4f;

import java.awt.Color;
import java.util.List;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.ArrayList;
// from Remnant
public class FontAtlas {

    private final static String letters = "0123456789abcdefklmnor";
    private final static int[][] colorPalette = new int[32][3];

    private final int[] textColor = new int[3];
    private float textX;

    private final int width;
    private final int height;

    @Setter
    private float size = 9;

    @Setter
    private float letterSpacing = 1.05f;

    @Setter
    private float verticalScale = 1f;

    private final Glyph[] glyphs = new Glyph[2048 * 2048];
    private final FontConfigs fontConfigs;

    private final NativeImageBackedTexture tex;

    public FontAtlas(final ResourceManager manager, final String name) throws IOException {
        this(
                new InputStreamReader(manager.open(Identifier.of(Client.MOD_ID, "fonts/" + name + ".json"))),
                manager.open(Identifier.of(Client.MOD_ID, "fonts/" + name + ".png"))
        );
    }

    public FontAtlas(final Reader meta, final InputStream texture) throws IOException {
        this.tex = new NativeImageBackedTexture(NativeImage.read(texture));

        final JsonObject atlasJson = JsonParser.parseReader(meta).getAsJsonObject();

        if ("msdf".equals(atlasJson.getAsJsonObject("atlas").get("width").getAsString())) {
            throw new RuntimeException("Unsupported atlas-type");
        }

        this.width = atlasJson.getAsJsonObject("atlas").get("width").getAsInt();
        this.height = atlasJson.getAsJsonObject("atlas").get("height").getAsInt();
        this.fontConfigs = FontConfigs.parse(atlasJson.getAsJsonObject("metrics"));

        for (final JsonElement glyphElement : atlasJson.getAsJsonArray("glyphs")) {
            final JsonObject glyphObject = glyphElement.getAsJsonObject();
            final Glyph glyph = Glyph.parse(glyphObject);

            this.glyphs[glyph.getUnicode()] = glyph;
        }
    }



    public String[] wrap(String text, float size, float maxWidth) {
        List<String> wrappedLines = new ArrayList<>();
        String[] inputLines = text.split("\n");
        final float spaceWidth = getWidth(" ", size);

        for (String line : inputLines) {
            if (getWidth(line, size) <= maxWidth) {
                wrappedLines.add(line);
                continue;
            }

            String[] words = line.trim().split(" ");
            StringBuilder curLine = new StringBuilder();
            float curWidth = 0;

            for (String word : words) {
                if (word.isEmpty()) continue;

                float wordWidth = getWidth(word, size);

                if (curLine.isEmpty()) {
                    curLine.append(word);
                    curWidth = wordWidth;
                } else {
                    float width = curWidth + spaceWidth + wordWidth;
                    if (width <= maxWidth) {
                        curLine.append(" ").append(word);
                        curWidth = width;
                    } else {
                        wrappedLines.add(curLine.toString());
                        curLine = new StringBuilder(word);
                        curWidth = wordWidth;
                    }
                }
            }

            if (!curLine.isEmpty()) {
                wrappedLines.add(curLine.toString());
            }
        }

        return wrappedLines.toArray(new String[0]);
    }
    public void render(final MatrixStack matrixStack, final String text, final float x, final float y, final int color) {
        this.render(matrixStack, text, x, y, size, color);
    }

    public void render(final MatrixStack matrixStack, final Object text, final float x, final float y, final int color) {
        this.render(matrixStack, text.toString(), x, y, size, color);
    }
    public void render(final MatrixStack matrixStack, final Object text, final float x, final float y, final float size,final int color) {
        this.render(matrixStack, text.toString(), x, y, size, color);
    }


    public Pair<Matrix4f, ShaderProgram> setup(MatrixStack matrices) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        ShaderProgram lastShader = RenderSystem.getShader();
        RenderSystem.setShaderTexture(0, tex.getGlId());
        RenderSystem.setShader(GLShaders.Core.msdf.getProgram());
        return new Pair<>(matrices.peek().getPositionMatrix(), lastShader);
    }

    public void renderHorizontalGradient(MatrixStack matrices, String text, float x, float y, float size, Color primaryColor, Color secondaryColor) {

        Pair<Matrix4f, ShaderProgram> pair = setup(matrices);
        final Matrix4f model = pair.getFirst();
        ShaderProgram lastShader = pair.getSecond();
        int alpha = primaryColor.getAlpha();

        final BufferBuilder bufferBuilder = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        boolean hasContent = false;

        float currentX = x;
        float textWidth = getWidth(text, size);

        for (int i = 0; i < text.length(); i++) {
            int unicode = text.codePointAt(i);

            if (unicode == '§' && i + 1 < text.length()) {
                i++;
            } else {
                final Glyph glyph = this.glyphs[unicode];

                if (glyph == null)
                    continue;

                if (glyph.getPlaneRight() - glyph.getPlaneLeft() != 0) {
                    float ratio = textWidth > 0 ? (currentX - x) / textWidth : 0;

                    Color charColor = Interpolation.interpolate(primaryColor, secondaryColor, ratio);

                    float x0 = currentX + glyph.getPlaneLeft() * size;
                    float x1 = currentX + glyph.getPlaneRight() * size;
                    float y0 = y + fontConfigs.getAscender() * size * verticalScale - glyph.getPlaneTop() * size * verticalScale;
                    float y1 = y + fontConfigs.getAscender() * size * verticalScale - glyph.getPlaneBottom() * size * verticalScale;
                    float u0 = glyph.getAtlasLeft() / width;
                    float u1 = glyph.getAtlasRight() / width;
                    float v0 = glyph.getAtlasTop() / height;
                    float v1 = glyph.getAtlasBottom() / height;

                    bufferBuilder.vertex(model, x0, y0, 0).texture(u0, 1 - v0).color(charColor.getRed(), charColor.getGreen(), charColor.getBlue(), alpha);
                    bufferBuilder.vertex(model, x0, y1, 0).texture(u0, 1 - v1).color(charColor.getRed(), charColor.getGreen(), charColor.getBlue(), alpha);
                    bufferBuilder.vertex(model, x1, y1, 0).texture(u1, 1 - v1).color(charColor.getRed(), charColor.getGreen(), charColor.getBlue(), alpha);
                    bufferBuilder.vertex(model, x1, y0, 0).texture(u1, 1 - v0).color(charColor.getRed(), charColor.getGreen(), charColor.getBlue(), alpha);
                    hasContent = true;
                }
                currentX += size * glyph.getAdvance() * letterSpacing;
            }
        }

        if (hasContent) {
            BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
        }

        RenderSystem.setShader(lastShader);
        RenderSystem.disableBlend();
    }

   


    public void render(final MatrixStack matrices, final OrderedText text, final float x, final float y, final float size, final int color) {
        Pair<Matrix4f, ShaderProgram> pair = setup(matrices);
        final Matrix4f model = pair.getFirst();
        ShaderProgram lastShader = pair.getSecond();

        this.textX = x;

        final int alpha = ColorHelper.getAlpha(color);
        final int red = ColorHelper.getRed(color);
        final int green = ColorHelper.getGreen(color);
        final int blue = ColorHelper.getBlue(color);

        this.textColor[0] = red;
        this.textColor[1] = green;
        this.textColor[2] = blue;

        final BufferBuilder bufferBuilder = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);

        text.accept((index, style, codePoint) -> {
            final Glyph glyph = this.glyphs[codePoint];

            if (glyph == null)
                return true;
            if (style.getColor() == null) {
                this.textColor[0] = red;
                this.textColor[1] = green;
                this.textColor[2] = blue;
            } else {
                final int rgb = style.getColor().getRgb();
                this.textColor[0] = ColorHelper.getRed(rgb);
                this.textColor[1] = ColorHelper.getGreen(rgb);
                this.textColor[2] = ColorHelper.getBlue(rgb);
            }
            this.textX += this.visit(model, bufferBuilder, glyph, textX, y, size, alpha);
            return true;
        });

        BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());

        RenderSystem.setShader(lastShader);
        RenderSystem.disableBlend();
    }

    public void render(MatrixStack matrices, String text, float x, float y, float size, int color) {
        Pair<Matrix4f, ShaderProgram> pair = setup(matrices);
        final Matrix4f model = pair.getFirst();
        ShaderProgram lastShader = pair.getSecond();

        int alpha = ColorHelper.getAlpha(color);
        int red = ColorHelper.getRed(color);
        int green = ColorHelper.getGreen(color);
        int blue = ColorHelper.getBlue(color);

        this.textColor[0] = red;
        this.textColor[1] = green;
        this.textColor[2] = blue;

        final BufferBuilder bufferBuilder = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
        boolean hasContent = false;

        for (int i = 0; i < text.length(); i++) {
            int unicode = text.codePointAt(i);

            if (unicode == '§' && i + 1 < text.length()) {
                final int colorIndex = letters.indexOf(Character.toLowerCase(text.charAt(i + 1)));
                if (colorIndex >= 0 && colorIndex < 16) {
                    System.arraycopy(colorPalette[colorIndex], 0, textColor, 0, 3);
                } else if (colorIndex == 21) {
                    textColor[0] = red;
                    textColor[1] = green;
                    textColor[2] = blue;
                }
                i++;
            } else {
                final Glyph glyph = this.glyphs[unicode];

                if (glyph == null) {
                    continue;
                }
                if (glyph.getPlaneRight() - glyph.getPlaneLeft() != 0) {
                    float x0 = x + glyph.getPlaneLeft() * size;
                    float x1 = x + glyph.getPlaneRight() * size;
                    float y0 = y + fontConfigs.getAscender() * size * verticalScale - glyph.getPlaneTop() * size * verticalScale;
                    float y1 = y + fontConfigs.getAscender() * size * verticalScale - glyph.getPlaneBottom() * size * verticalScale;
                    float u0 = glyph.getAtlasLeft() / width;
                    float u1 = glyph.getAtlasRight() / width;
                    float v0 = glyph.getAtlasTop() / height;
                    float v1 = glyph.getAtlasBottom() / height;

                    bufferBuilder.vertex(model, x0, y0, 0).texture(u0, 1 - v0).color(textColor[0], textColor[1], textColor[2], alpha);
                    bufferBuilder.vertex(model, x0, y1, 0).texture(u0, 1 - v1).color(textColor[0], textColor[1], textColor[2], alpha);
                    bufferBuilder.vertex(model, x1, y1, 0).texture(u1, 1 - v1).color(textColor[0], textColor[1], textColor[2], alpha);
                    bufferBuilder.vertex(model, x1, y0, 0).texture(u1, 1 - v0).color(textColor[0], textColor[1], textColor[2], alpha);
                    hasContent = true;
                }
                x += size * glyph.getAdvance() * letterSpacing;
            }
        }

        if (hasContent) {
            BufferRenderer.drawWithGlobalProgram(bufferBuilder.end());
        }

        RenderSystem.setShader(lastShader);
        RenderSystem.disableBlend();
    }



    private float visit(final Matrix4f model, final BufferBuilder bufferBuilder, final Glyph glyph, final float x, final float y, final float size, final int alpha) {
        if (glyph.getPlaneRight() - glyph.getPlaneLeft() != 0) {
            float x0 = x + glyph.getPlaneLeft() * size;
            float x1 = x + glyph.getPlaneRight() * size;
            float y0 = y + fontConfigs.getAscender() * size * verticalScale - glyph.getPlaneTop() * size * verticalScale;
            float y1 = y + fontConfigs.getAscender() * size * verticalScale - glyph.getPlaneBottom() * size * verticalScale;
            float u0 = glyph.getAtlasLeft() / width;
            float u1 = glyph.getAtlasRight() / width;
            float v0 = glyph.getAtlasTop() / height;
            float v1 = glyph.getAtlasBottom() / height;

            bufferBuilder.vertex(model, x0, y0, 0).texture(u0, 1 - v0).color(textColor[0], textColor[1], textColor[2], alpha);
            bufferBuilder.vertex(model, x0, y1, 0).texture(u0, 1 - v1).color(textColor[0], textColor[1], textColor[2], alpha);
            bufferBuilder.vertex(model, x1, y1, 0).texture(u1, 1 - v1).color(textColor[0], textColor[1], textColor[2], alpha);
            bufferBuilder.vertex(model, x1, y0, 0).texture(u1, 1 - v0).color(textColor[0], textColor[1], textColor[2], alpha);
        }
        return size * glyph.getAdvance() * letterSpacing;
    }

    public final float getSize() {
        return this.size;
    }

    public final float getWidth(final Text text) {
        return this.getWidth(text, size);
    }

    public final float getWidth(final Text text, final float size) {
        return this.getWidth(text.asOrderedText(), size);
    }

    public final float getWidth(final OrderedText text) {
        return this.getWidth(text, size);
    }

    public final float getWidth(final OrderedText text, final float size) {
        final float[] sum = new float[1];

        text.accept((index, style, codePoint) -> {
            final Glyph glyph = this.glyphs[codePoint];

            if (glyph == null)
                return true;
            if (glyph.getPlaneRight() - glyph.getPlaneLeft() != 0) {
                sum[0] += size * glyph.getAdvance() * letterSpacing;
            }
            return true;
        });
        return sum[0];
    }

    public final float getWidth(final String text) {
        return this.getWidth(text, size);
    }
    public final float getWidth(final Object obj) { return this.getWidth(obj.toString(),size);}

    public float getWidth(String text, float size) {
        float sum = 0;
        for (int i = 0; i < text.length(); i++) {
            final int unicode = text.codePointAt(i);

            if (unicode == '§' && i + 1 < text.length()) {
                i++;
            } else {
                final Glyph glyph = glyphs[unicode];
                if (glyph != null) {
                    sum += size * glyph.getAdvance() * letterSpacing;
                }
            }
        }
        return sum;
    }

    public final float getLineHeight() {
        return this.getLineHeight(size);
    }

    public final float getLineHeight(final float size) {
        return this.fontConfigs.getLineHeight() * size * verticalScale;
    }

    static {
        for (int i = 0; i < 32; ++i) {
            int j = (i >> 3 & 1) * 85;
            int k = (i >> 2 & 1) * 170 + j;
            int l = (i >> 1 & 1) * 170 + j;
            int i1 = (i & 1) * 170 + j;

            if (i == 6) {
                k += 85;
            }


            if (i >= 16) {
                k /= 4;
                l /= 4;
                i1 /= 4;
            }

            colorPalette[i][0] = k;
            colorPalette[i][1] = l;
            colorPalette[i][2] = i1;
        }
    }
}