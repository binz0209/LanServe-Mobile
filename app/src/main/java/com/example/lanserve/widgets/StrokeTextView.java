package com.example.lanserve.widgets;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.text.TextPaint;
import android.util.AttributeSet;
import androidx.appcompat.widget.AppCompatTextView;

public class StrokeTextView extends AppCompatTextView {

    private TextPaint strokePaint;

    public StrokeTextView(Context context) {
        super(context);
        init();
    }

    public StrokeTextView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public StrokeTextView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        init();
    }

    private void init() {
        strokePaint = new TextPaint();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        TextPaint paint = getPaint();
        
        // Copy paint properties for stroke
        strokePaint.set(paint);
        strokePaint.setColor(0xFF000000);
        strokePaint.setStyle(Paint.Style.FILL);
        
        String text = getText().toString();
        if (text != null && !text.isEmpty() && getLayout() != null) {
            float x = getPaddingLeft();
            float y = getBaseline();
            float strokeWidth = 3f;
            
            // Draw stroke in 8 directions and corners for better performance
            float[] offsets = {
                -strokeWidth, 0,          // left
                strokeWidth, 0,           // right
                0, -strokeWidth,          // top
                0, strokeWidth,           // bottom
                -strokeWidth, -strokeWidth, // top-left
                strokeWidth, -strokeWidth,  // top-right
                -strokeWidth, strokeWidth,  // bottom-left
                strokeWidth, strokeWidth,   // bottom-right
                -strokeWidth * 0.7f, -strokeWidth * 0.7f, // intermediate
                strokeWidth * 0.7f, -strokeWidth * 0.7f,
                -strokeWidth * 0.7f, strokeWidth * 0.7f,
                strokeWidth * 0.7f, strokeWidth * 0.7f
            };
            
            for (int i = 0; i < offsets.length; i += 2) {
                canvas.drawText(text, x + offsets[i], y + offsets[i + 1], strokePaint);
            }
            
            // Draw text on top
            canvas.drawText(text, x, y, paint);
        } else {
            super.onDraw(canvas);
        }
    }
}

