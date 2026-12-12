package com.moon.client.render;

import java.util.ArrayList;
import java.util.List;
import org.lwjgl.util.freetype.FT_Face;
import org.lwjgl.util.freetype.FT_Outline;
import org.lwjgl.util.freetype.FT_Outline_CubicToFunc;
import org.lwjgl.util.freetype.FT_Outline_ConicToFunc;
import org.lwjgl.util.freetype.FT_Outline_Funcs;
import org.lwjgl.util.freetype.FT_Outline_LineToFunc;
import org.lwjgl.util.freetype.FT_Outline_MoveToFunc;
import org.lwjgl.util.freetype.FT_Vector;
import org.lwjgl.util.freetype.FreeType;

public class SlugGlyphOutlineExtractor implements AutoCloseable {
    private static final int FT_LOAD_FLAGS = FreeType.FT_LOAD_NO_SCALE | FreeType.FT_LOAD_NO_BITMAP;
    private final FT_Outline_Funcs funcs;
    private final FT_Outline_MoveToFunc moveTo;
    private final FT_Outline_LineToFunc lineTo;
    private final FT_Outline_ConicToFunc conicTo;
    private final FT_Outline_CubicToFunc cubicTo;
    private List<SlugQuadraticCurve> LR;
    private float LS;
    private float LT;
    private float width;
    private float height;
    private float LU;
    private float LV;

    public SlugGlyphOutlineExtractor() {
        this.moveTo = FT_Outline_MoveToFunc.create((to, user) -> {
            FT_Vector point = FT_Vector.create(to);
            this.j((float)point.x(), (float)point.y());
            return 0;
        });
        this.lineTo = FT_Outline_LineToFunc.create((to, user) -> {
            FT_Vector point = FT_Vector.create(to);
            this.k((float)point.x(), (float)point.y());
            return 0;
        });
        this.conicTo = FT_Outline_ConicToFunc.create((control, to, user) -> {
            FT_Vector controlPoint = FT_Vector.create(control);
            FT_Vector endPoint = FT_Vector.create(to);
            this.f((float)controlPoint.x(), (float)controlPoint.y(), (float)endPoint.x(), (float)endPoint.y());
            return 0;
        });
        this.cubicTo = FT_Outline_CubicToFunc.create((control1, control2, to, user) -> {
            FT_Vector first = FT_Vector.create(control1);
            FT_Vector second = FT_Vector.create(control2);
            FT_Vector endPoint = FT_Vector.create(to);
            this.b(
                (float)first.x(),
                (float)first.y(),
                (float)second.x(),
                (float)second.y(),
                (float)endPoint.x(),
                (float)endPoint.y()
            );
            return 0;
        });
        this.funcs = FT_Outline_Funcs.create();
        this.funcs.move_to(this.moveTo).line_to(this.lineTo).conic_to(this.conicTo).cubic_to(this.cubicTo).shift(0).delta(0L);
    }

    public synchronized List<SlugQuadraticCurve> b(SlugFontFace face, SlugGlyph glyph) {
        if (glyph.width() <= 0.0F || glyph.height() <= 0.0F) {
            return List.of();
        }

        FT_Face ftFace = FT_Face.create(face.wH());
        if (FreeType.FT_Load_Glyph(ftFace, glyph.xi(), FT_LOAD_FLAGS) != 0) {
            return List.of();
        }

        FT_Outline outline = ftFace.glyph().outline();
        if (outline == null) {
            return List.of();
        }

        List<SlugQuadraticCurve> curves = new ArrayList<>();
        this.LR = curves;
        this.LS = glyph.xj();
        this.LT = glyph.xm();
        this.width = glyph.width();
        this.height = glyph.height();
        FreeType.FT_Outline_Decompose(outline, this.funcs, 0L);
        this.LR = null;
        return curves;
    }

    @Override
    public void close() {
        this.funcs.free();
        this.moveTo.free();
        this.lineTo.free();
        this.conicTo.free();
        this.cubicTo.free();
    }

    private void j(float x, float y) {
        this.LU = x;
        this.LV = y;
    }

    private void k(float x, float y) {
        this.c(this.LU, this.LV, (this.LU + x) * 0.5F, (this.LV + y) * 0.5F, x, y);
        this.j(x, y);
    }

    private void f(float cx, float cy, float x, float y) {
        this.c(this.LU, this.LV, cx, cy, x, y);
        this.j(x, y);
    }

    private void b(float c1x, float c1y, float c2x, float c2y, float x, float y) {
        float m01x = (this.LU + c1x) * 0.5F;
        float m01y = (this.LV + c1y) * 0.5F;
        float m12x = (c1x + c2x) * 0.5F;
        float m12y = (c1y + c2y) * 0.5F;
        float m23x = (c2x + x) * 0.5F;
        float m23y = (c2y + y) * 0.5F;
        float m012x = (m01x + m12x) * 0.5F;
        float m012y = (m01y + m12y) * 0.5F;
        float m123x = (m12x + m23x) * 0.5F;
        float m123y = (m12y + m23y) * 0.5F;
        float midX = (m012x + m123x) * 0.5F;
        float midY = (m012y + m123y) * 0.5F;
        this.c(this.LU, this.LV, (3.0F * m01x - this.LU) * 0.5F, (3.0F * m01y - this.LV) * 0.5F, midX, midY);
        this.c(midX, midY, (3.0F * m23x - x) * 0.5F, (3.0F * m23y - y) * 0.5F, x, y);
        this.j(x, y);
    }

    private void c(float x0, float y0, float x1, float y1, float x2, float y2) {
        float ny0 = (this.LT - y0) / this.height;
        float ny1 = (this.LT - y1) / this.height;
        float ny2 = (this.LT - y2) / this.height;
        this.LR.add(
            new SlugQuadraticCurve(
                (x0 - this.LS) / this.width,
                ny0,
                (x1 - this.LS) / this.width,
                ny1,
                (x2 - this.LS) / this.width,
                ny2,
                Math.min(ny0, Math.min(ny1, ny2)),
                Math.max(ny0, Math.max(ny1, ny2))
            )
        );
    }
}
