package net.minecraft.client.gui;

import com.moon.client.render.MoonClass_vi;
import com.ibm.icu.text.ArabicShaping;
import com.ibm.icu.text.ArabicShapingException;
import com.ibm.icu.text.Bidi;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Properties;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;
import net.optifine.CustomColors;
import net.optifine.render.GlBlendState;
import net.optifine.util.FontUtils;
import org.apache.commons.io.IOUtils;
import org.lwjgl.opengl.GL11;

public class FontRenderer implements IResourceManagerReloadListener {
    private static final String ahM = "ÀÁÂÈÊËÍÓÔÕÚßãõğİıŒœŞşŴŵžȇ\u0000\u0000\u0000\u0000\u0000\u0000\u0000 !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0000ÇüéâäàåçêëèïîìÄÅÉæÆôöòûùÿÖÜø£Ø×ƒáíóúñÑªº¿®¬½¼¡«»░▒▓│┤╡╢╖╕╣║╗╝╜╛┐└┴┬├─┼╞╟╚╔╩╦╠═╬╧╨╤╥╙╘╒╓╫╪┘┌█▄▌▐▀αβΓπΣσμτΦΘΩδ∞∅∈∩≡±≥≤⌠⌡÷≈°∙·√ⁿ²■\u0000";
    private static final short[] ahN = new short[65536];
    private static final byte[] ahO = new byte[65536];
    private static final ResourceLocation[] unicodePageLocations;
    private final int[] charWidth = new int[256];
    public int FONT_HEIGHT = 9;
    public Random fontRandom = new Random();
    private final byte[] glyphWidth = new byte[65536];
    private final int[] colorCode = new int[32];
    private ResourceLocation locationFontTexture;
    private final TextureManager renderEngine;
    private float posX;
    private float posY;
    private boolean unicodeFlag;
    private boolean bidiFlag;
    private float red;
    private float blue;
    private float green;
    private float alpha;
    private int textColor;
    private boolean randomStyle;
    private boolean boldStyle;
    private boolean italicStyle;
    private boolean underlineStyle;
    private boolean strikethroughStyle;
    public GameSettings gameSettings;
    public ResourceLocation locationFontTextureBase;
    public float offsetBold = 1.0F;
    private final float[] charWidthFloat = new float[256];
    private boolean blend = false;
    private final GlBlendState oldBlendState = new GlBlendState();
    private final HashMap<String, Integer> stringWidthCache = new HashMap<>();
    private boolean forceTextureBind;
    private static final int ahQ = 16;
    private static final int ahR = 512;
    private final ByteBuffer glyphBuffer = GLAllocation.createDirectByteBuffer(32768);
    private int glyphCount;
    private ResourceLocation glyphTexture;

    private static int c(char ch) {
        return ahN[ch];
    }

    public FontRenderer(GameSettings gameSettingsIn, ResourceLocation location, TextureManager textureManagerIn, boolean unicode) {
        this.gameSettings = gameSettingsIn;
        this.locationFontTextureBase = location;
        this.locationFontTexture = location;
        this.renderEngine = textureManagerIn;
        this.unicodeFlag = unicode;
        this.locationFontTexture = FontUtils.getHdFontLocation(this.locationFontTextureBase);
        this.bindTexture(this.locationFontTexture);

        for (int i = 0; i < 32; i++) {
            int j = (i >> 3 & 1) * 85;
            int k = (i >> 2 & 1) * 170 + j;
            int l = (i >> 1 & 1) * 170 + j;
            int i1 = (i & 1) * 170 + j;
            if (i == 6) {
                k += 85;
            }

            if (gameSettingsIn.anaglyph) {
                int j1 = (k * 30 + l * 59 + i1 * 11) / 100;
                int k1 = (k * 30 + l * 70) / 100;
                int l1 = (k * 30 + i1 * 70) / 100;
                k = j1;
                l = k1;
                i1 = l1;
            }

            if (i >= 16) {
                k /= 4;
                l /= 4;
                i1 /= 4;
            }

            this.colorCode[i] = (k & 0xFF) << 16 | (l & 0xFF) << 8 | i1 & 0xFF;
        }

        this.readGlyphSizes();
    }

    @Override
    public void onResourceManagerReload(IResourceManager resourceManager) {
        this.locationFontTexture = FontUtils.getHdFontLocation(this.locationFontTextureBase);
        Arrays.fill(unicodePageLocations, null);
        this.readFontTexture();
        this.readGlyphSizes();
    }

    private void readFontTexture() {
        BufferedImage bufferedimage;
        try {
            bufferedimage = TextureUtil.readBufferedImage(this.getResourceInputStream(this.locationFontTexture));
        } catch (IOException ioexception) {
            throw new RuntimeException(ioexception);
        }

        Properties properties = FontUtils.readFontProperties(this.locationFontTexture);
        this.blend = FontUtils.readBoolean(properties, "blend", false);
        int i = bufferedimage.getWidth();
        int j = bufferedimage.getHeight();
        int k = i / 16;
        int l = j / 16;
        float f = i / 128.0F;
        float scaleFactor = Config.limit(f, 1.0F, 2.0F);
        this.offsetBold = 1.0F / scaleFactor;
        float customOffsetBold = FontUtils.readFloat(properties, "offsetBold", -1.0F);
        if (customOffsetBold >= 0.0F) {
            this.offsetBold = customOffsetBold;
        }

        int[] aint = new int[i * j];
        bufferedimage.getRGB(0, 0, i, j, aint, 0, i);

        for (int j1 = 0; j1 < 256; j1++) {
            int k1 = j1 % 16;
            int l1 = j1 / 16;
            int i2 = 0;

            for (i2 = k - 1; i2 >= 0; i2--) {
                int j2 = k1 * k + i2;
                boolean flag = true;

                for (int k2 = 0; k2 < l && flag; k2++) {
                    int l2 = (l1 * l + k2) * i;
                    int i1 = aint[j2 + l2];
                    int alphaValue = i1 >> 24 & 0xFF;
                    if (alphaValue > 16) {
                        flag = false;
                        break;
                    }
                }

                if (!flag) {
                    break;
                }
            }

            if (j1 == 65) {
            }

            if (j1 == 32) {
                if (k <= 8) {
                    i2 = (int)(2.0F * f);
                } else {
                    i2 = (int)(1.5F * f);
                }
            }

            this.charWidthFloat[j1] = (i2 + 1) / f + 1.0F;
        }

        FontUtils.readCustomCharWidths(properties, this.charWidthFloat);

        for (int index = 0; index < this.charWidth.length; index++) {
            this.charWidth[index] = Math.round(this.charWidthFloat[index]);
        }
    }

    private void readGlyphSizes() {
        InputStream inputstream = null;

        try {
            inputstream = this.getResourceInputStream(new ResourceLocation("font/glyph_sizes.bin"));
            inputstream.read(this.glyphWidth);
        } catch (IOException ioexception) {
            throw new RuntimeException(ioexception);
        } finally {
            IOUtils.closeQuietly(inputstream);
        }
    }

    private float renderChar(char ch, boolean italic) {
        if (ch != ' ' && ch != 160) {
            int i = c(ch);
            return i != -1 && !this.unicodeFlag ? this.renderDefaultChar(i, italic) : this.renderUnicodeChar(ch, italic);
        } else {
            return !this.unicodeFlag ? this.charWidthFloat[ch] : 4.0F;
        }
    }

    private float renderDefaultChar(int ch, boolean italic) {
        int i = ch % 16 * 8;
        int j = ch / 16 * 8;
        int k = italic ? 1 : 0;
        this.e(this.locationFontTexture);
        float f = this.charWidthFloat[ch];
        float f1 = 7.99F;
        this.a(i / 128.0F, j / 128.0F, (i + f1 - 1.0F) / 128.0F, (j + 7.99F) / 128.0F, this.posX, this.posY, f1 - 1.0F, 7.99F, k);
        return f;
    }

    private ResourceLocation getUnicodePageLocation(int page) {
        if (unicodePageLocations[page] == null) {
            unicodePageLocations[page] = new ResourceLocation(String.format("textures/font/unicode_page_%02x.png", page));
            unicodePageLocations[page] = FontUtils.getHdFontLocation(unicodePageLocations[page]);
        }

        return unicodePageLocations[page];
    }

    private void loadGlyphTexture(int page) {
        this.e(this.getUnicodePageLocation(page));
    }

    private void e(ResourceLocation location) {
        if (this.glyphCount > 0 && location != this.glyphTexture) {
            this.resetStyles();
        }

        this.bindTexture(location);
        this.glyphTexture = location;
    }

    private void a(float u0, float v0, float u1, float v1, float x, float y, float width, float height, float italicOffset) {
        if (this.glyphCount >= 512) {
            this.resetStyles();
        }

        ByteBuffer buffer = this.glyphBuffer;
        int offset = this.glyphCount * 4 * 16;
        buffer.putFloat(offset, x + italicOffset).putFloat(offset + 4, y).putFloat(offset + 8, u0).putFloat(offset + 12, v0);
        buffer.putFloat(offset + 16, x - italicOffset).putFloat(offset + 20, y + height).putFloat(offset + 24, u0).putFloat(offset + 28, v1);
        buffer.putFloat(offset + 32, x + width - italicOffset).putFloat(offset + 36, y + height).putFloat(offset + 40, u1).putFloat(offset + 44, v1);
        buffer.putFloat(offset + 48, x + width + italicOffset).putFloat(offset + 52, y).putFloat(offset + 56, u1).putFloat(offset + 60, v0);
        this.glyphCount++;
    }

    private void resetStyles() {
        if (this.glyphCount != 0) {
            ByteBuffer buffer = this.glyphBuffer;
            buffer.position(0);
            GL11.glVertexPointer(2, 5126, 16, buffer);
            buffer.position(8);
            GL11.glTexCoordPointer(2, 5126, 16, buffer);
            buffer.position(0);
            GL11.glEnableClientState(32884);
            GL11.glEnableClientState(32888);
            GL11.glDrawArrays(MoonClass_vi.isEsContext() ? 5 : 7, 0, this.glyphCount * 4);
            GL11.glDisableClientState(32888);
            GL11.glDisableClientState(32884);
            this.glyphCount = 0;
        }
    }

    private float renderUnicodeChar(char ch, boolean italic) {
        if (this.glyphWidth[ch] == 0) {
            return 0.0F;
        }

        int i = ch / 256;
        this.loadGlyphTexture(i);
        int j = this.glyphWidth[ch] >>> 4;
        int k = this.glyphWidth[ch] & 15;
        float f = j;
        float f1 = k + 1;
        float f2 = ch % 16 * 16 + f;
        float f3 = (ch & 255) / 16 * 16;
        float f4 = f1 - f - 0.02F;
        float f5 = italic ? 1.0F : 0.0F;
        this.a(f2 / 256.0F, f3 / 256.0F, (f2 + f4) / 256.0F, (f3 + 15.98F) / 256.0F, this.posX, this.posY, f4 / 2.0F, 7.99F, f5);
        return (f1 - f) / 2.0F + 1.0F;
    }

    public int drawStringWithShadow(String text, float x, float y, int color) {
        return this.drawString(text, x, y, color, true);
    }

    public int b(String text, float x, float y, int color) {
        return this.drawString(text, x, y, color, false);
    }

    public int drawString(String text, float x, float y, int color, boolean dropShadow) {
        this.forceTextureBind = true;
        this.enableAlpha();
        if (this.blend) {
            GlStateManager.getBlendState(this.oldBlendState);
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(770, 771);
        }

        this.LE();
        int i;
        if (dropShadow) {
            i = this.renderString(text, x + 1.0F, y + 1.0F, color, true);
            i = Math.max(i, this.renderString(text, x, y, color, false));
        } else {
            i = this.renderString(text, x, y, color, false);
        }

        if (this.blend) {
            GlStateManager.setBlendState(this.oldBlendState);
        }

        return i;
    }

    private String bidiReorder(String text) {
        try {
            Bidi bidi = new Bidi(new ArabicShaping(8).shape(text), 127);
            bidi.setReorderingMode(0);
            return bidi.writeReordered(2);
        } catch (ArabicShapingException arabicshapingexception) {
            return text;
        }
    }

    private void LE() {
        this.randomStyle = false;
        this.boldStyle = false;
        this.italicStyle = false;
        this.underlineStyle = false;
        this.strikethroughStyle = false;
    }

    private void renderStringAtPos(String text, boolean shadow) {
        for (int i = 0; i < text.length(); i++) {
            char c0 = text.charAt(i);
            if (c0 == 167 && i + 1 < text.length()) {
                int formatIndex = ahO[text.charAt(i + 1)];
                if (formatIndex < 16) {
                    this.randomStyle = false;
                    this.boldStyle = false;
                    this.strikethroughStyle = false;
                    this.underlineStyle = false;
                    this.italicStyle = false;
                    if (formatIndex < 0 || formatIndex > 15) {
                        formatIndex = 15;
                    }

                    if (shadow) {
                        formatIndex += 16;
                    }

                    int i1 = this.colorCode[formatIndex];
                    if (Config.isAnimatedTerrain()) {
                        i1 = CustomColors.getTextColor(formatIndex, i1);
                    }

                    this.textColor = i1;
                    this.resetStyles();
                    this.setColor((i1 >> 16) / 255.0F, (i1 >> 8 & 0xFF) / 255.0F, (i1 & 0xFF) / 255.0F, this.alpha);
                } else if (formatIndex == 16) {
                    this.randomStyle = true;
                } else if (formatIndex == 17) {
                    this.boldStyle = true;
                } else if (formatIndex == 18) {
                    this.strikethroughStyle = true;
                } else if (formatIndex == 19) {
                    this.underlineStyle = true;
                } else if (formatIndex == 20) {
                    this.italicStyle = true;
                } else if (formatIndex == 21) {
                    this.randomStyle = false;
                    this.boldStyle = false;
                    this.strikethroughStyle = false;
                    this.underlineStyle = false;
                    this.italicStyle = false;
                    this.resetStyles();
                    this.setColor(this.red, this.blue, this.green, this.alpha);
                }

                i++;
            } else {
                int j1 = c(c0);
                if (this.randomStyle && j1 != -1) {
                    int k = this.getCharWidth(c0);

                    char c1;
                    do {
                        j1 = this.fontRandom
                            .nextInt(
                                "ÀÁÂÈÊËÍÓÔÕÚßãõğİıŒœŞşŴŵžȇ\u0000\u0000\u0000\u0000\u0000\u0000\u0000 !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0000ÇüéâäàåçêëèïîìÄÅÉæÆôöòûùÿÖÜø£Ø×ƒáíóúñÑªº¿®¬½¼¡«»░▒▓│┤╡╢╖╕╣║╗╝╜╛┐└┴┬├─┼╞╟╚╔╩╦╠═╬╧╨╤╥╙╘╒╓╫╪┘┌█▄▌▐▀αβΓπΣσμτΦΘΩδ∞∅∈∩≡±≥≤⌠⌡÷≈°∙·√ⁿ²■\u0000"
                                    .length()
                            );
                        c1 = "ÀÁÂÈÊËÍÓÔÕÚßãõğİıŒœŞşŴŵžȇ\u0000\u0000\u0000\u0000\u0000\u0000\u0000 !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0000ÇüéâäàåçêëèïîìÄÅÉæÆôöòûùÿÖÜø£Ø×ƒáíóúñÑªº¿®¬½¼¡«»░▒▓│┤╡╢╖╕╣║╗╝╜╛┐└┴┬├─┼╞╟╚╔╩╦╠═╬╧╨╤╥╙╘╒╓╫╪┘┌█▄▌▐▀αβΓπΣσμτΦΘΩδ∞∅∈∩≡±≥≤⌠⌡÷≈°∙·√ⁿ²■\u0000"
                            .charAt(j1);
                    } while (k != this.getCharWidth(c1));

                    c0 = c1;
                }

                float f1 = j1 != -1 && !this.unicodeFlag ? this.offsetBold : 0.5F;
                boolean flag = (c0 == 0 || j1 == -1 || this.unicodeFlag) && shadow;
                if (flag) {
                    this.posX -= f1;
                    this.posY -= f1;
                }

                float f = this.renderChar(c0, this.italicStyle);
                if (flag) {
                    this.posX += f1;
                    this.posY += f1;
                }

                if (this.boldStyle) {
                    this.posX += f1;
                    if (flag) {
                        this.posX -= f1;
                        this.posY -= f1;
                    }

                    this.renderChar(c0, this.italicStyle);
                    this.posX -= f1;
                    if (flag) {
                        this.posX += f1;
                        this.posY += f1;
                    }

                    f += f1;
                }

                this.doDraw(f);
            }
        }

        this.resetStyles();
    }

    protected void doDraw(float advance) {
        if (this.strikethroughStyle || this.underlineStyle) {
            this.resetStyles();
        }

        if (this.strikethroughStyle) {
            Tessellator tessellator = Tessellator.getInstance();
            WorldRenderer worldrenderer = tessellator.getWorldRenderer();
            GlStateManager.disableLighting();
            worldrenderer.begin(7, DefaultVertexFormats.aqD);
            worldrenderer.pos(this.posX, this.posY + this.FONT_HEIGHT / 2, 0.0).endVertex();
            worldrenderer.pos(this.posX + advance, this.posY + this.FONT_HEIGHT / 2, 0.0).endVertex();
            worldrenderer.pos(this.posX + advance, this.posY + this.FONT_HEIGHT / 2 - 1.0F, 0.0).endVertex();
            worldrenderer.pos(this.posX, this.posY + this.FONT_HEIGHT / 2 - 1.0F, 0.0).endVertex();
            tessellator.draw();
            GlStateManager.enableLighting();
        }

        if (this.underlineStyle) {
            Tessellator underlineTessellator = Tessellator.getInstance();
            WorldRenderer underlineRenderer = underlineTessellator.getWorldRenderer();
            GlStateManager.disableLighting();
            underlineRenderer.begin(7, DefaultVertexFormats.aqD);
            int i = this.underlineStyle ? -1 : 0;
            underlineRenderer.pos(this.posX + i, this.posY + this.FONT_HEIGHT, 0.0).endVertex();
            underlineRenderer.pos(this.posX + advance, this.posY + this.FONT_HEIGHT, 0.0).endVertex();
            underlineRenderer.pos(this.posX + advance, this.posY + this.FONT_HEIGHT - 1.0F, 0.0).endVertex();
            underlineRenderer.pos(this.posX + i, this.posY + this.FONT_HEIGHT - 1.0F, 0.0).endVertex();
            underlineTessellator.draw();
            GlStateManager.enableLighting();
        }

        this.posX += advance;
    }

    private int renderStringAligned(String text, int x, int y, int width, int color, boolean dropShadow) {
        if (this.bidiFlag) {
            int i = this.getStringWidth(this.bidiReorder(text));
            x = x + width - i;
        }

        return this.renderString(text, x, y, color, dropShadow);
    }

    private int renderString(String text, float x, float y, int color, boolean dropShadow) {
        if (text == null) {
            return 0;
        }

        if (this.bidiFlag) {
            text = this.bidiReorder(text);
        }

        if ((color & -67108864) == 0) {
            color |= -16777216;
        }

        if (dropShadow) {
            color = (color & 16579836) >> 2 | color & 0xFF000000;
        }

        this.red = (color >> 16 & 0xFF) / 255.0F;
        this.blue = (color >> 8 & 0xFF) / 255.0F;
        this.green = (color & 0xFF) / 255.0F;
        this.alpha = (color >> 24 & 0xFF) / 255.0F;
        this.setColor(this.red, this.blue, this.green, this.alpha);
        this.posX = x;
        this.posY = y;
        this.renderStringAtPos(text, dropShadow);
        return (int)this.posX;
    }

    public int getStringWidth(String text) {
        if (this.stringWidthCache.containsKey(text)) {
            return this.stringWidthCache.get(text);
        }

        if (text == null) {
            return 0;
        }

        float f = 0.0F;
        boolean flag = false;

        for (int j = 0; j < text.length(); j++) {
            char c0 = text.charAt(j);
            float f1 = this.getCharWidthFloat(c0);
            if (f1 < 0.0F && j < text.length() - 1) {
                c0 = text.charAt(++j);
                if (c0 == 'l' || c0 == 'L') {
                    flag = true;
                } else if (c0 == 'r' || c0 == 'R') {
                    flag = false;
                }

                f1 = 0.0F;
            }

            f += f1;
            if (flag && f1 > 0.0F) {
                f += this.unicodeFlag ? 1.0F : this.offsetBold;
            }
        }

        this.stringWidthCache.put(text, Math.round(f));
        return Math.round(f);
    }

    public int getCharWidth(char character) {
        return Math.round(this.getCharWidthFloat(character));
    }

    private float getCharWidthFloat(char character) {
        if (character == 167) {
            return -1.0F;
        }

        if (character != ' ' && character != 160) {
            int i = c(character);
            if (character > 0 && i != -1 && !this.unicodeFlag) {
                return this.charWidthFloat[i];
            }

            if (this.glyphWidth[character] != 0) {
                int j = this.glyphWidth[character] >>> 4;
                int k = this.glyphWidth[character] & 15;
                if (k > 7) {
                    k = 15;
                    j = 0;
                }

                k++;
                return (k - j) / 2 + 1;
            } else {
                return 0.0F;
            }
        } else {
            return this.charWidthFloat[32];
        }
    }

    public String trimStringToWidth(String text, int width) {
        return this.trimStringToWidth(text, width, false);
    }

    public String trimStringToWidth(String text, int width, boolean reverse) {
        StringBuilder stringbuilder = new StringBuilder();
        float f = 0.0F;
        int i = reverse ? text.length() - 1 : 0;
        int j = reverse ? -1 : 1;
        boolean flag = false;
        boolean flag1 = false;

        for (int l = i; l >= 0 && l < text.length() && f < width; l += j) {
            char c0 = text.charAt(l);
            float f1 = this.getCharWidthFloat(c0);
            if (flag) {
                flag = false;
                if (c0 == 'l' || c0 == 'L') {
                    flag1 = true;
                } else if (c0 == 'r' || c0 == 'R') {
                    flag1 = false;
                }
            } else if (f1 < 0.0F) {
                flag = true;
            } else {
                f += f1;
                if (flag1) {
                    f++;
                }
            }

            if (f > width) {
                break;
            }

            if (reverse) {
                stringbuilder.insert(0, c0);
            } else {
                stringbuilder.append(c0);
            }
        }

        return stringbuilder.toString();
    }

    private String trimStringNewline(String text) {
        while (text != null && text.endsWith("\n")) {
            text = text.substring(0, text.length() - 1);
        }

        return text;
    }

    public void drawSplitString(String str, int x, int y, int wrapWidth, int textColor) {
        if (this.blend) {
            GlStateManager.getBlendState(this.oldBlendState);
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(770, 771);
        }

        this.LE();
        this.textColor = textColor;
        str = this.trimStringNewline(str);
        this.renderSplitString(str, x, y, wrapWidth, false);
        if (this.blend) {
            GlStateManager.setBlendState(this.oldBlendState);
        }
    }

    private void renderSplitString(String str, int x, int y, int wrapWidth, boolean addShadow) {
        for (String s : this.listFormattedStringToWidth(str, wrapWidth)) {
            this.renderStringAligned(s, x, y, wrapWidth, this.textColor, addShadow);
            y += this.FONT_HEIGHT;
        }
    }

    public int splitStringWidth(String str, int maxLength) {
        return this.FONT_HEIGHT * this.listFormattedStringToWidth(str, maxLength).size();
    }

    public void setUnicodeFlag(boolean unicodeFlagIn) {
        this.unicodeFlag = unicodeFlagIn;
    }

    public boolean getUnicodeFlag() {
        return this.unicodeFlag;
    }

    public void setBidiFlag(boolean bidiFlagIn) {
        this.bidiFlag = bidiFlagIn;
    }

    public List<String> listFormattedStringToWidth(String str, int wrapWidth) {
        return Arrays.asList(this.b(str, wrapWidth, 0).split("\n"));
    }

    String b(String str, int wrapWidth, int depth) {
        if (depth > 100) {
            return str;
        }

        if (str.length() <= 1) {
            return str;
        }

        int i = this.sizeStringToWidth(str, wrapWidth);
        if (str.length() <= i) {
            return str;
        }

        String s = str.substring(0, i);
        char c0 = str.charAt(i);
        boolean flag = c0 == ' ' || c0 == '\n';
        String s1 = getFormatFromString(s) + str.substring(i + (flag ? 1 : 0));
        return s + "\n" + this.b(s1, wrapWidth, depth + 1);
    }

    private int sizeStringToWidth(String str, int wrapWidth) {
        int i = str.length();
        float f = 0.0F;
        int j = 0;
        int l = -1;
        boolean flag = false;

        while (j < i) {
            char c0 = str.charAt(j);
            switch (c0) {
                case '\n':
                    j--;
                    break;
                case ' ':
                    l = j;
                default:
                    f += this.getCharWidth(c0);
                    if (flag) {
                        f++;
                    }
                    break;
                case '§':
                    if (j < i - 1) {
                        char c1 = str.charAt(++j);
                        if (c1 == 'l' || c1 == 'L') {
                            flag = true;
                        } else if (c1 == 'r' || c1 == 'R' || isFormatColor(c1)) {
                            flag = false;
                        }
                    }
            }

            if (c0 == '\n') {
                l = ++j;
                break;
            }

            if (Math.round(f) > wrapWidth) {
                break;
            }

            j++;
        }

        return j != i && l != -1 && l < j ? l : j;
    }

    private static boolean isFormatColor(char colorChar) {
        return colorChar >= '0' && colorChar <= '9' || colorChar >= 'a' && colorChar <= 'f' || colorChar >= 'A' && colorChar <= 'F';
    }

    private static boolean isFormatSpecial(char formatChar) {
        return formatChar >= 'k' && formatChar <= 'o' || formatChar >= 'K' && formatChar <= 'O' || formatChar == 'r' || formatChar == 'R';
    }

    public static String getFormatFromString(String text) {
        StringBuilder stringbuilder = new StringBuilder();
        int i = -1;
        int j = text.length();

        while ((i = text.indexOf(167, i + 1)) != -1) {
            if (i < j - 1) {
                char c0 = text.charAt(i + 1);
                if (isFormatColor(c0)) {
                    stringbuilder = new StringBuilder("§" + c0);
                } else if (isFormatSpecial(c0)) {
                    stringbuilder.append("§").append(c0);
                }
            }
        }

        return stringbuilder.toString();
    }

    public boolean getBidiFlag() {
        return this.bidiFlag;
    }

    public int getColorCode(char character) {
        int i = "0123456789abcdef".indexOf(character);
        if (i >= 0 && i < this.colorCode.length) {
            int j = this.colorCode[i];
            if (Config.isAnimatedTerrain()) {
                j = CustomColors.getTextColor(i, j);
            }

            return j;
        } else {
            return 16777215;
        }
    }

    protected void setColor(float r, float color, float b, float a) {
        GlStateManager.clearColor(r, color, b, a);
    }

    protected void enableAlpha() {
        GlStateManager.enableAlpha();
    }

    protected void bindTexture(ResourceLocation location) {
        if (this.renderEngine.getBoundTextureLocation() != location || this.forceTextureBind) {
            this.renderEngine.bindTexture(location);
            this.forceTextureBind = false;
        }
    }

    public void LI() {
        this.stringWidthCache.clear();
    }

    protected InputStream getResourceInputStream(ResourceLocation location) throws IOException {
        return Minecraft.getMinecraft().getResourceManager().getResource(location).getInputStream();
    }

    static {
        Arrays.fill(ahN, (short)-1);

        for (int i = "ÀÁÂÈÊËÍÓÔÕÚßãõğİıŒœŞşŴŵžȇ\u0000\u0000\u0000\u0000\u0000\u0000\u0000 !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0000ÇüéâäàåçêëèïîìÄÅÉæÆôöòûùÿÖÜø£Ø×ƒáíóúñÑªº¿®¬½¼¡«»░▒▓│┤╡╢╖╕╣║╗╝╜╛┐└┴┬├─┼╞╟╚╔╩╦╠═╬╧╨╤╥╙╘╒╓╫╪┘┌█▄▌▐▀αβΓπΣσμτΦΘΩδ∞∅∈∩≡±≥≤⌠⌡÷≈°∙·√ⁿ²■\u0000"
                    .length()
                - 1;
            i >= 0;
            i--
        ) {
            ahN["ÀÁÂÈÊËÍÓÔÕÚßãõğİıŒœŞşŴŵžȇ\u0000\u0000\u0000\u0000\u0000\u0000\u0000 !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0000ÇüéâäàåçêëèïîìÄÅÉæÆôöòûùÿÖÜø£Ø×ƒáíóúñÑªº¿®¬½¼¡«»░▒▓│┤╡╢╖╕╣║╗╝╜╛┐└┴┬├─┼╞╟╚╔╩╦╠═╬╧╨╤╥╙╘╒╓╫╪┘┌█▄▌▐▀αβΓπΣσμτΦΘΩδ∞∅∈∩≡±≥≤⌠⌡÷≈°∙·√ⁿ²■\u0000"
                .charAt(i)] = (short)i;
        }

        Arrays.fill(ahO, (byte)-1);
        String formatChars = "0123456789abcdefklmnor";

        for (int j = 0; j < formatChars.length(); j++) {
            char ch = formatChars.charAt(j);
            ahO[ch] = (byte)j;
            ahO[Character.toUpperCase(ch)] = (byte)j;
        }

        for (int k = 128; k < 65536; k++) {
            char lowerChar = Character.toLowerCase((char)k);
            if (lowerChar < 128 && ahO[lowerChar] >= 0) {
                ahO[k] = ahO[lowerChar];
            }
        }

        unicodePageLocations = new ResourceLocation[256];
    }
}
