package com.moon.client.render;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ThreadLocalRandom;
import lombok.Generated;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.util.freetype.FT_BBox;
import org.lwjgl.util.freetype.FT_Face;
import org.lwjgl.util.freetype.FT_Outline;
import org.lwjgl.util.freetype.FT_Vector;
import org.lwjgl.util.freetype.FreeType;

public class SlugFontFace implements AutoCloseable {
    private static final int Ko = 2048;
    private static final int Kp = 65536;
    private static final byte Kq = 0;
    private static final byte Kr = 1;
    private static final byte Ks = 2;
    private static final long FT_LIBRARY;
    private static final int FT_LOAD_FLAGS = FreeType.FT_LOAD_NO_SCALE | FreeType.FT_LOAD_NO_BITMAP;
    private final String Kt;
    private final boolean Ku;
    private final boolean Kv;
    private final ByteBuffer Kw;
    private final long Kz;
    private final int KA;
    private final int KB;
    private final int KC;
    private final int KD;
    private final int KE;
    private final int KF;
    private final int glyphCount;
    private final float KG;
    private final float KH;
    private final SlugGlyph[] KI;
    private final byte[] KJ = new byte[65536];
    private final Map<String, ShapedRun> KK = Collections.synchronizedMap(new LinkedHashMap<String, ShapedRun>(256, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(Entry<String, ShapedRun> eldest) {
            return this.size() > 2048;
        }
    });
    private volatile Map<Integer, int[]> KL;

    static {
        long library = 0L;
        try (MemoryStack stack = MemoryStack.stackPush()) {
            PointerBuffer pointer = stack.mallocPointer(1);
            if (FreeType.FT_Init_FreeType(pointer) == 0) {
                library = pointer.get(0);
            }
        }
        FT_LIBRARY = library;
        if (FT_LIBRARY == 0L) {
            throw new IllegalStateException("Failed to initialize FreeType");
        }
    }

    private static long createFace(ByteBuffer data) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            PointerBuffer pointer = stack.mallocPointer(1);
            int error = FreeType.FT_New_Memory_Face(FT_LIBRARY, data, 0L, pointer);
            return error == 0 ? pointer.get(0) : 0L;
        }
    }

    public SlugFontFace(String name, byte[] fontData, boolean bold) {
        this.Kt = name;
        this.Ku = bold;
        this.Kv = true;
        this.Kw = MemoryUtil.memAlloc(fontData.length);
        this.Kw.put(fontData).flip();
        this.Kz = createFace(this.Kw);
        if (this.Kz == 0L) {
            MemoryUtil.memFree(this.Kw);
            throw new SlugFontException(name);
        }

        FT_Face face = FT_Face.create(this.Kz);
        this.glyphCount = (int) face.num_glyphs();
        if (this.glyphCount <= 0) {
            FreeType.FT_Done_Face(face);
            MemoryUtil.memFree(this.Kw);
            throw new SlugFontException(name);
        }

        int unitsPerEm = face.units_per_EM() & 0xFFFF;
        this.KA = unitsPerEm > 0 ? unitsPerEm : 1000;
        int hheaOffset = a(fontData, "hhea");
        this.KB = hheaOffset < 0 ? Math.round(this.KA * 0.8F) : (short) a(fontData, hheaOffset + 4);
        this.KC = hheaOffset < 0 ? Math.round(this.KA * -0.2F) : (short) a(fontData, hheaOffset + 6);
        this.KD = hheaOffset < 0 ? 0 : (short) a(fontData, hheaOffset + 8);
        int postOffset = a(fontData, "post");
        short underlineThickness = postOffset < 0 ? 0 : (short) a(fontData, postOffset + 10);
        this.KF = postOffset < 0 ? Math.round(this.KA * -0.1F) : (short) a(fontData, postOffset + 8);
        this.KE = underlineThickness > 0 ? underlineThickness : Math.round(this.KA * 0.05F);
        this.KH = Math.max(this.KA * 0.06F, 32.0F);
        this.KI = new SlugGlyph[this.glyphCount];
        this.wQ();
        int os2Offset = a(fontData, "OS/2");
        boolean hasXHeight = os2Offset >= 0 && a(fontData, os2Offset) >= 2 && os2Offset + 90 <= fontData.length;
        short xHeight = hasXHeight ? (short) a(fontData, os2Offset + 86) : 0;
        this.KG = xHeight > 0 ? (float) xHeight / this.KA : this.wP();
    }

    private SlugFontFace(SlugFontFace parent, String name, String variations, boolean bold) {
        this.Kt = name;
        this.Ku = bold;
        this.Kv = false;
        this.Kw = parent.Kw;
        this.Kz = createFace(parent.Kw);
        if (this.Kz == 0L) {
            throw new SlugFontException(name);
        }

        this.glyphCount = parent.glyphCount;
        this.KA = parent.KA;
        this.KB = parent.KB;
        this.KC = parent.KC;
        this.KD = parent.KD;
        this.KE = parent.KE;
        this.KF = parent.KF;
        this.KH = parent.KH;
        this.KI = new SlugGlyph[this.glyphCount];
        this.wQ();
        this.KG = parent.KG;
    }

    public SlugFontFace a(String name, String variations, boolean bold) {
        return new SlugFontFace(this, name, variations, bold);
    }

    @Override
    public void close() {
        this.KK.clear();
        FreeType.FT_Done_Face(FT_Face.create(this.Kz));
        if (this.Kv) {
            MemoryUtil.memFree(this.Kw);
        }
    }

    long wH() {
        return this.Kz;
    }

    public boolean as(int codePoint) {
        if (!Character.isValidCodePoint(codePoint)) {
            return false;
        }

        if (codePoint >= 65536) {
            return this.au(codePoint) > 0;
        }

        byte cached = this.KJ[codePoint];
        if (cached != 0) {
            return cached == 1;
        }

        boolean supported = this.au(codePoint) > 0;
        this.KJ[codePoint] = (byte) (supported ? 1 : 2);
        return supported;
    }

    public float wI() {
        return (float) (this.KB - this.KC + this.KD) / this.KA;
    }

    public float wJ() {
        return (float) this.KB / this.KA;
    }

    public float wK() {
        return (float) this.KC / this.KA;
    }

    public float wL() {
        return (float) this.KE / this.KA;
    }

    public float wM() {
        return (this.KF - this.KE / 2.0F) / this.KA;
    }

    public float wN() {
        return this.wI() + this.wK() + this.wM() / 2.0F;
    }

    public GlyphMetrics aq(int codePoint) {
        if (!this.as(codePoint)) {
            return null;
        }

        int glyphId = this.au(codePoint);
        float advance = this.a(glyphId);
        SlugGlyph glyph = this.KI[glyphId];
        float invUpem = 1.0F / this.KA;
        return glyph.isEmpty()
            ? new GlyphMetrics(advance * invUpem, 0.0F, 0.0F, 0.0F, 0.0F, false)
            : new GlyphMetrics(
                advance * invUpem,
                (glyph.xj() + this.KH) * invUpem,
                (glyph.xk() + this.KH) * invUpem,
                (glyph.xl() - this.KH) * invUpem,
                (glyph.xm() - this.KH) * invUpem,
                true
            );
    }

    private float a(int glyphId) {
        FT_Face face = FT_Face.create(this.Kz);
        if (FreeType.FT_Load_Glyph(face, glyphId, FT_LOAD_FLAGS) == 0) {
            return face.glyph().metrics().horiAdvance();
        }
        return 0.0F;
    }

    public int at(int codePoint) {
        GlyphMetrics metrics = this.aq(codePoint);
        if (metrics != null && metrics.visible()) {
            int[] candidates = this.wO().get(Math.round(metrics.advance() * 100.0F));
            return candidates != null && candidates.length != 0 ? candidates[ThreadLocalRandom.current().nextInt(candidates.length)] : codePoint;
        } else {
            return codePoint;
        }
    }

    public ShapedRun aP(String text) {
        if (text.isEmpty()) {
            return ShapedRun.EMPTY;
        }

        ShapedRun cached = this.KK.get(text);
        if (cached != null) {
            return cached;
        }

        ShapedRun shaped = this.aQ(text);
        this.KK.put(text, shaped);
        return shaped;
    }

    private ShapedRun aQ(String text) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            FT_Face face = FT_Face.create(this.Kz);
            FT_Vector kerning = FT_Vector.malloc(stack);
            float invUpem = 1.0F / this.KA;
            List<ShapedGlyph> glyphs = new ArrayList<>();
            float cursorX = 0.0F;
            int previousGlyph = 0;

            for (int i = 0; i < text.length(); ) {
                int codePoint = text.codePointAt(i);
                i += Character.charCount(codePoint);
                int glyphId = this.au(codePoint);
                if (previousGlyph != 0
                    && glyphId != 0
                    && FreeType.FT_Get_Kerning(face, previousGlyph, glyphId, FreeType.FT_KERNING_UNSCALED, kerning) == 0) {
                    cursorX += kerning.x() * invUpem;
                }

                float advance = this.a(glyphId) * invUpem;
                SlugGlyph glyph = glyphId >= 0 && glyphId < this.KI.length ? this.KI[glyphId] : null;
                if (glyph != null && !glyph.isEmpty()) {
                    glyphs.add(
                        new ShapedGlyph(
                            glyph,
                            cursorX + glyph.xj() * invUpem,
                            -glyph.xm() * invUpem,
                            glyph.width() * invUpem,
                            glyph.height() * invUpem,
                            advance,
                            new SlugGlyphAtlas.GlyphCache()
                        )
                    );
                }

                cursorX += advance;
                previousGlyph = glyphId;
            }

            return new ShapedRun(cursorX, List.copyOf(glyphs));
        }
    }

    private Map<Integer, int[]> wO() {
        Map<Integer, int[]> table = this.KL;
        if (table != null) {
            return table;
        }

        Map<Integer, List<Integer>> byAdvance = new HashMap<>();

        for (int cp = 33; cp < 65536; cp++) {
            if (cp != 167 && !Character.isSurrogate((char) cp)) {
                GlyphMetrics metrics = this.aq(cp);
                if (metrics != null && metrics.visible()) {
                    byAdvance.computeIfAbsent(Math.round(metrics.advance() * 100.0F), key -> new ArrayList<>()).add(cp);
                }
            }
        }

        Map<Integer, int[]> result = new HashMap<>();
        byAdvance.forEach((adv, list) -> result.put(adv, list.stream().mapToInt(Integer::intValue).toArray()));
        this.KL = result;
        return result;
    }

    private int au(int codePoint) {
        return FreeType.FT_Get_Char_Index(FT_Face.create(this.Kz), codePoint);
    }

    private float wP() {
        int glyphId = this.au(120);
        SlugGlyph glyph = this.KI[glyphId];
        return glyphId != 0 && !glyph.isEmpty() ? (glyph.xm() - this.KH) / this.KA : 0.5F;
    }

    private void wQ() {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            FT_Face face = FT_Face.create(this.Kz);
            FT_BBox box = FT_BBox.malloc(stack);

            for (int glyphId = 0; glyphId < this.glyphCount; glyphId++) {
                if (FreeType.FT_Load_Glyph(face, glyphId, FT_LOAD_FLAGS) == 0) {
                    FT_Outline outline = face.glyph().outline();
                    if (outline != null && outline.n_points() > 0 && outline.n_contours() > 0) {
                        FreeType.FT_Outline_Get_CBox(outline, box);
                        float minX = box.xMin();
                        float minY = box.yMin();
                        float maxX = box.xMax();
                        float maxY = box.yMax();
                        if (maxX != minX && maxY != minY) {
                            this.KI[glyphId] = new SlugGlyph(glyphId, minX - this.KH, minY - this.KH, maxX + this.KH, maxY + this.KH);
                            continue;
                        }
                    }
                }

                this.KI[glyphId] = new SlugGlyph(glyphId, 0.0F, 0.0F, 0.0F, 0.0F);
            }
        }
    }

    private static int a(byte[] data, String tag) {
        if (data.length < 12) {
            return -1;
        }

        int numTables = a(data, 4);

        for (int i = 0; i < numTables; i++) {
            int recordOffset = 12 + i * 16;
            if (recordOffset + 16 > data.length) {
                break;
            }

            boolean matches = true;

            for (int j = 0; j < 4; j++) {
                matches &= data[recordOffset + j] == tag.charAt(j);
            }

            if (matches) {
                int tableOffset = b(data, recordOffset + 8);
                return tableOffset >= 0 && tableOffset + 12 <= data.length ? tableOffset : -1;
            }
        }

        return -1;
    }

    private static int a(byte[] data, int offset) {
        return (data[offset] & 0xFF) << 8 | data[offset + 1] & 0xFF;
    }

    private static int b(byte[] data, int offset) {
        return a(data, offset) << 16 | a(data, offset + 2);
    }

    @Generated
    public String name() {
        return this.Kt;
    }

    @Generated
    public boolean bold() {
        return this.Ku;
    }

    @Generated
    public int wR() {
        return this.KA;
    }

    @Generated
    public int wS() {
        return this.KB;
    }

    @Generated
    public int wT() {
        return this.KC;
    }

    @Generated
    public int wU() {
        return this.KD;
    }

    @Generated
    public int wV() {
        return this.KE;
    }

    @Generated
    public int wW() {
        return this.KF;
    }

    @Generated
    public int wX() {
        return this.glyphCount;
    }

    @Generated
    public float wY() {
        return this.KG;
    }

    @Generated
    public float qR() {
        return this.KH;
    }

    @Generated
    public SlugGlyph[] wZ() {
        return this.KI;
    }
}
