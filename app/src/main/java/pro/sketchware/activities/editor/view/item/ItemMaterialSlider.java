package pro.sketchware.activities.editor.view.item;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;

import com.google.android.material.slider.Slider;

import pro.sketchware.activities.editor.view.ItemView;
import pro.sketchware.beans.ViewBean;
import pro.sketchware.util.ViewUtil;

public class ItemMaterialSlider extends Slider implements ItemView {

    private ViewBean viewBean;
    private final Paint selectionPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float density;
    private boolean selected;
    private boolean fixed;

    public ItemMaterialSlider(Context context) {
        super(context);
        density = ViewUtil.dpToPx(context, 1f);
        selectionPaint.setColor(0x9599d5d0);
        setFocusable(false);
    }

    @Override
    public ViewBean getBean() {
        return viewBean;
    }

    @Override
    public void setBean(ViewBean viewBean) {
        this.viewBean = viewBean;
    }

    @Override
    public boolean getFixed() {
        return fixed;
    }

    @Override
    public void setFixed(boolean fixed) {
        this.fixed = fixed;
    }

    @Override
    public void setSelection(boolean selected) {
        this.selected = selected;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (selected) {
            canvas.drawRect(0, 0, getMeasuredWidth(), getMeasuredHeight(), selectionPaint);
        }
        super.onDraw(canvas);
    }

    @Override
    public void setPadding(int left, int top, int right, int bottom) {
        float factor = Math.max(1f, density);
        super.setPadding(Math.round(left * factor), Math.round(top * factor),
                Math.round(right * factor), Math.round(bottom * factor));
    }
}
