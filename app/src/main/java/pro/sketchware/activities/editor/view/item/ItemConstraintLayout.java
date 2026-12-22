package pro.sketchware.activities.editor.view.item;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;


import pro.sketchware.activities.editor.view.EditorChildren;


import pro.sketchware.beans.ViewBean;
import pro.sketchware.activities.editor.view.ItemView;
import pro.sketchware.activities.editor.view.ScrollContainer;


import pro.sketchware.util.ViewUtil;

/** ConstraintLayout in the layout editor; its children get ConstraintLayout.LayoutParams from ViewPane. */
public class ItemConstraintLayout extends ConstraintLayout implements ItemView, ScrollContainer {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private ViewBean viewBean;
    private boolean isSelected;
    private boolean isFixed;

    public ItemConstraintLayout(Context context) {
        super(context);
        setWillNotDraw(false);
        setMinimumWidth((int) ViewUtil.dpToPx(context, 32.0F));
        setMinimumHeight((int) ViewUtil.dpToPx(context, 32.0F));
        paint.setStrokeWidth(ViewUtil.dpToPx(context, 2.0F));
    }

    @Override
    public void reindexChildren() {
        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            if (child instanceof ItemView editorItem) {
                editorItem.getBean().index = i;
            }
        }
    }

    @Override
    public void addView(View child, int index) {
        int childCount = getChildCount();
        if (index > childCount) {
            super.addView(child);
            return;
        }
        int insertIdx = 0;
        while (insertIdx < childCount && getChildAt(insertIdx).getVisibility() != View.GONE) {
            insertIdx++;
        }
        super.addView(child, index);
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
        return isFixed;
    }

    @Override
    public void setFixed(boolean fixed) {
        isFixed = fixed;
    }

    @Override
    public void setSelection(boolean selection) {
        isSelected = selection;
        invalidate();
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        if (!isFixed) {
            int width = getMeasuredWidth();
            int height = getMeasuredHeight();
            if (isSelected) {
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(0x9599d5d0);
                canvas.drawRect(0, 0, width, height, paint);
            }
            paint.setStyle(Paint.Style.STROKE);
            paint.setColor(0x60000000);
            canvas.drawRect(0, 0, width, height, paint);
        }
        super.onDraw(canvas);
    }

    @Override
    public void setChildScrollEnabled(boolean scrollEnabled) {
        for (int i = 0; i < getChildCount(); ++i) {
            View child = getChildAt(i);
            if (child instanceof ScrollContainer) {
                ((ScrollContainer) child).setChildScrollEnabled(scrollEnabled);
            }

            if (child instanceof ItemHorizontalScrollView) {
                ((ItemHorizontalScrollView) child).setScrollEnabled(scrollEnabled);
            }

            if (child instanceof ItemVerticalScrollView) {
                ((ItemVerticalScrollView) child).setScrollEnabled(scrollEnabled);
            }
        }
    }

    @Override
    public void setPadding(int left, int top, int right, int bottom) {
        super.setPadding((int) ViewUtil.dpToPx(getContext(), (float) left), (int) ViewUtil.dpToPx(getContext(), (float) top),
                (int) ViewUtil.dpToPx(getContext(), (float) right), (int) ViewUtil.dpToPx(getContext(), (float) bottom));
    }
}
