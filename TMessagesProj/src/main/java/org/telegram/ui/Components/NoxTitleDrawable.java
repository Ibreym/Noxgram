package org.telegram.ui.Components;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.text.TextPaint;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.telegram.messenger.AndroidUtilities;

/** Noxgram: a bold white word drawn as a drawable, used in place of the Telegram wordmark (tinted by a color filter). */
public class NoxTitleDrawable extends Drawable {

    private final TextPaint paint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final String text;
    private final int width, height;

    public NoxTitleDrawable(String text, float textSizeDp) {
        this.text = text == null ? "" : text;
        paint.setColor(0xFFFFFFFF);
        paint.setTypeface(AndroidUtilities.bold());
        paint.setTextSize(AndroidUtilities.dp(textSizeDp));
        width = (int) Math.ceil(paint.measureText(this.text));
        height = AndroidUtilities.dp(textSizeDp + 4);
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        final Paint.FontMetrics fm = paint.getFontMetrics();
        final float y = getBounds().centerY() - (fm.ascent + fm.descent) / 2f;
        final float x = getBounds().left + (getBounds().width() - width) / 2f;
        canvas.drawText(text, x, y, paint);
    }

    @Override
    public int getIntrinsicWidth() {
        return width;
    }

    @Override
    public int getIntrinsicHeight() {
        return height;
    }

    @Override
    public void setAlpha(int alpha) {
        paint.setAlpha(alpha);
    }

    @Override
    public void setColorFilter(@Nullable ColorFilter colorFilter) {
        paint.setColorFilter(colorFilter);
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
