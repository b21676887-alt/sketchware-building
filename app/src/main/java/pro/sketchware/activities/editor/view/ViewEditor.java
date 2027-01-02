package pro.sketchware.activities.editor.view;

import android.animation.ObjectAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.graphics.PointF;
import android.graphics.Typeface;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.util.AttributeSet;
import android.text.InputType;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.EditText;
import android.widget.CheckBox;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.StringRes;
import androidx.annotation.NonNull;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.core.content.ContextCompat;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.slider.Slider;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Objects;
import java.util.function.Consumer;

import pro.sketchware.R;
import pro.sketchware.activities.design.DesignActivity;
import pro.sketchware.activities.editor.view.item.ItemFrameLayout;
import pro.sketchware.activities.editor.view.item.ItemHorizontalScrollView;
import pro.sketchware.activities.editor.view.item.ItemVerticalScrollView;
import pro.sketchware.activities.editor.view.palette.IconAdView;
import pro.sketchware.activities.editor.view.palette.IconBase;
import pro.sketchware.activities.editor.view.palette.IconLinearHorizontal;
import pro.sketchware.activities.editor.view.palette.IconLinearVertical;
import pro.sketchware.activities.editor.view.palette.IconMapView;
import pro.sketchware.activities.editor.view.palette.IconPreset;
import pro.sketchware.activities.editor.view.palette.PaletteFavorite;
import pro.sketchware.activities.editor.view.palette.PaletteWidget;
import pro.sketchware.activities.editor.view.palette.WidgetPaletteIcon;
import pro.sketchware.activities.editor.view.palette.WidgetsCreatorManager;
import pro.sketchware.beans.EventBean;
import pro.sketchware.beans.ProjectFileBean;
import pro.sketchware.beans.ProjectResourceBean;
import pro.sketchware.beans.ViewBean;
import pro.sketchware.beans.ViewBeans;
import pro.sketchware.beans.WidgetCollectionBean;
import pro.sketchware.core.callback.BuildCallback;
import pro.sketchware.core.callback.SimpleCallback;
import pro.sketchware.core.project.ImageCollectionManager;
import pro.sketchware.core.project.ProjectDataManager;
import pro.sketchware.core.project.SketchwarePaths;
import pro.sketchware.core.project.ViewHistoryManager;
import pro.sketchware.core.project.WidgetCollectionManager;
import pro.sketchware.util.DeviceUtil;
import pro.sketchware.util.Helper;
import pro.sketchware.util.IncludedViews;
import pro.sketchware.util.InjectAttributes;
import pro.sketchware.util.LogUtil;
import pro.sketchware.util.ProjectFile;
import pro.sketchware.util.ProjectStrings;
import pro.sketchware.util.SketchToast;
import pro.sketchware.util.ThemeUtils;
import pro.sketchware.util.UI;
import pro.sketchware.util.ViewHierarchy;
import pro.sketchware.util.ViewUtil;
import pro.sketchware.util.io.EncryptedFileUtil;
import pro.sketchware.util.io.SharedPrefsHelper;
import pro.sketchware.util.library.Material3LibraryManager;
import pro.sketchware.widgets.IconCustomWidget;

@SuppressLint({"ClickableViewAccessibility", "SetTextI18n"})
public class ViewEditor extends RelativeLayout implements View.OnTouchListener {
    private final Handler handler = new Handler(Looper.getMainLooper());
    public boolean isLayoutChanged = true;
    public PaletteWidget paletteWidget;
    public WidgetsCreatorManager widgetsCreatorManager;
    private ObjectAnimator deleteViewHideAnimator;
    private boolean isAnimating = false;
    private boolean isPaletteVisible = false;
    private boolean isDeleteActive = false;
    private ItemView selectedItem;
    private int defaultIconWidth = 50;
    private int defaultIconHeight = 30;
    private boolean useVibrate;
    private BuildCallback widgetSelectedListener;
    private DraggingListener draggingListener;
    private SimpleCallback historyChangeListener;
    private ProjectFileBean projectFileBean;
    private boolean hasToolbar = true;
    private boolean isFullscreen = false;
    private LinearLayout paletteGroup;
    private String scId;
    private LinearLayout screenContainer;
    private String xmlName;
    private int screenType;
    private int[] countItems = new int[99];
    private final HashMap<String, Integer> presetCounts = new HashMap<>();
    private float dip = 0;
    private int displayWidth;
    private int displayHeight;
    private PaletteFavorite paletteFavorite;
    private LinearLayout bgStatus;
    private TextView fileName;
    private ImageView imgPhoneTopBg;
    private LinearLayout toolbar;
    private ViewPane viewPane;
    private Vibrator vibrator;
    private View currentTouchedView = null;
    private boolean isDragged = false;
    private float posInitX = 0;
    private float posInitY = 0;
    private int minDist = 0;
    private ViewDummy dummyView;
    private ImageView deleteIcon;
    private TextView deleteText;
    private MaterialCardView deleteView;
    private ObjectAnimator deleteViewShowAnimator;
    private int colorSurfaceContainerHighest;
    private int colorCoolGreenContainer;
    private int colorCoolGreen;
    private int colorError;
    private final Runnable longPressRunnable = this::handleDragStart;
    private int colorErrorContainer;
    private boolean freeMoving;
    private float freeMoveBaseX;
    private float freeMoveBaseY;
    private FrameLayout previewSurface;
    private ScaleGestureDetector previewScaleDetector;
    private float previewZoom = 1f;
    private float previewPanX;
    private float previewPanY;
    private float previewBaseX;
    private float previewBaseY;
    private int previewWidthDp = 360;
    private int previewHeightDp = 800;
    private boolean previewFrameEnabled;
    private int previewFrameStyle = DeviceFrameDrawable.CLASSIC;
    private int frameSidePx;
    private int frameTopPx;
    private int frameBottomPx;
    private float frameScale = 1f;
    private boolean previewGridEnabled = true;
    private int previewTheme;
    private boolean previewFullscreen;
    private boolean previewPaletteVisibleBeforeFullscreen;
    private boolean previewPanning;
    private boolean previewPinching;
    private boolean previewGestureStarted;
    private float previewLastPanX;
    private float previewLastPanY;
    private int previewBaseWidth;
    private int previewBaseHeight;
    private View previewTools;
    private TextView zoomPercentView;
    private ImageButton togglePalette;
    private boolean paletteHidden;
    private boolean zoomLocked;

    public ViewEditor(Context context) {
        this(context, null);
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN && isOnTogglePalette(event)) {
            previewPinching = false;
            previewPanning = false;
            previewGestureStarted = false;
            return super.dispatchTouchEvent(event);
        }
        if (action == MotionEvent.ACTION_DOWN) {
            previewPinching = false;
            boolean blockedByControls = isInsidePreviewTools(event) || isOnTogglePalette(event);
            previewGestureStarted = isWithinPreviewSurface(event) && !blockedByControls;
            previewPanning = isWithinPreviewSurface(event) && isOutsideDeviceFrame(event)
                    && !blockedByControls;
            previewLastPanX = event.getRawX();
            previewLastPanY = event.getRawY();
            if (previewPanning && getParent() != null) {
                getParent().requestDisallowInterceptTouchEvent(true);
            }
        }

        if (previewGestureStarted && !zoomLocked && previewScaleDetector != null) {
            previewScaleDetector.onTouchEvent(event);
        }
        if (previewGestureStarted && !zoomLocked && action == MotionEvent.ACTION_POINTER_DOWN
                && event.getPointerCount() > 1) {
            previewPinching = true;
            previewPanning = false;
            MotionEvent cancel = MotionEvent.obtain(event);
            cancel.setAction(MotionEvent.ACTION_CANCEL);
            super.dispatchTouchEvent(cancel);
            cancel.recycle();
            if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
        }

        if (previewPinching) {
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                previewPinching = false;
                previewGestureStarted = false;
            }
            return true;
        }

        if (previewPanning) {
            if (action == MotionEvent.ACTION_MOVE) {
                updateCanvasPan(event.getRawX() - previewLastPanX, event.getRawY() - previewLastPanY);
                previewLastPanX = event.getRawX();
                previewLastPanY = event.getRawY();
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                previewPanning = false;
                previewGestureStarted = false;
            }
            return true;
        }
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            previewGestureStarted = false;
        }
        return super.dispatchTouchEvent(event);
    }

    private boolean isWithinPreviewSurface(MotionEvent event) {
        if (previewSurface == null || previewSurface.getVisibility() != View.VISIBLE) return false;
        int[] location = new int[2];
        previewSurface.getLocationOnScreen(location);
        float x = event.getRawX();
        float y = event.getRawY();
        return x >= location[0] && x <= location[0] + previewSurface.getWidth()
                && y >= location[1] && y <= location[1] + previewSurface.getHeight();
    }

    private boolean isInsidePreviewTools(MotionEvent event) {
        if (previewTools == null || previewTools.getVisibility() != View.VISIBLE) return false;
        int[] location = new int[2];
        previewTools.getLocationOnScreen(location);
        float x = event.getRawX();
        float y = event.getRawY();
        return x >= location[0] && x <= location[0] + previewTools.getWidth()
                && y >= location[1] && y <= location[1] + previewTools.getHeight();
    }

    private boolean isOnTogglePalette(MotionEvent event) {
        if (togglePalette == null || togglePalette.getVisibility() != View.VISIBLE) return false;
        int[] location = new int[2];
        togglePalette.getLocationOnScreen(location);
        float x = event.getRawX();
        float y = event.getRawY();
        return x >= location[0] && x <= location[0] + togglePalette.getWidth()
                && y >= location[1] && y <= location[1] + togglePalette.getHeight();
    }

    public ViewEditor(Context context, AttributeSet attrs) {
        super(context, attrs);
        initialize(context);
    }

    public static void shakeView(View view) {
        ObjectAnimator
                .ofFloat(view, "translationX", 0, 35, -35, 35, -35, 25, -25, 12, -12, 0)
                .setDuration(200)
                .start();
    }

    private void animateUpDown() {
        deleteViewShowAnimator = ObjectAnimator.ofFloat(deleteView, "TranslationY", 0.0f);
        deleteViewShowAnimator.setDuration(500L);
        deleteViewShowAnimator.setInterpolator(new OvershootInterpolator());
        deleteViewHideAnimator = ObjectAnimator.ofFloat(deleteView, "TranslationY", deleteView.getHeight() * 2);
        deleteViewHideAnimator.setDuration(500L);
        deleteViewHideAnimator.setInterpolator(new OvershootInterpolator());
        isAnimating = true;
    }

    private void addPaletteGroupItems() {
        LinearLayout.LayoutParams paletteLayoutParams =
                new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT);
        paletteLayoutParams.weight = 1f;

        PaletteGroupItem basicPalette = new PaletteGroupItem(getContext());
        basicPalette.setLayoutParams(paletteLayoutParams);
        basicPalette.setPaletteGroup(PaletteGroup.BASIC);
        basicPalette.setSelected(true);

        PaletteGroupItem favoritePalette = new PaletteGroupItem(getContext());
        favoritePalette.setLayoutParams(paletteLayoutParams);
        favoritePalette.setPaletteGroup(PaletteGroup.FAVORITE);
        favoritePalette.setSelected(false);
        favoritePalette.animate().scaleX(0.9f).scaleY(0.9f).alpha(0.6f).start();

        basicPalette.setOnClickListener(v -> {
            showPaletteWidget();
            basicPalette.animate().scaleX(1).scaleY(1).alpha(1).start();
            favoritePalette.animate().scaleX(0.9f).scaleY(0.9f).alpha(0.6f).start();
            basicPalette.setSelected(true);
            favoritePalette.setSelected(false);
        });

        favoritePalette.setOnClickListener(v -> {
            showPaletteFavorite();
            basicPalette.animate().scaleX(0.9f).scaleY(0.9f).alpha(0.6f).start();
            favoritePalette.animate().scaleX(1).scaleY(1).alpha(1).start();
            basicPalette.setSelected(false);
            favoritePalette.setSelected(true);
        });

        paletteGroup.addView(basicPalette);
        paletteGroup.addView(favoritePalette);
    }

    public ProjectFileBean getProjectFile() {
        return projectFileBean;
    }

    public void refreshResourceManager() {
        viewPane.setResourceManager(ProjectDataManager.getResourceManager(scId));
    }

    public void invalidateXmlStringCache() {
        viewPane.invalidateXmlStringCache();
    }

    public void clearSelection() {
        if (selectedItem != null) {
            selectedItem.setSelection(false);
            selectedItem = null;
        }
        onSelectionChanged();
        if (widgetSelectedListener != null) widgetSelectedListener.onViewSelectedWithProperty(false, "");
    }

    public void resetViewPane() {
        viewPane.updateRootLayout(scId, projectFileBean.getXmlName());
        viewPane.clearViewPane();
        resetItemCounters();
        clearSelection();
    }

    public void removeFab() {
        viewPane.removeFabView();
    }

    public void resetItemCounters() {
        countItems = new int[99];
        presetCounts.clear();
    }

    private boolean applyRelationChange(ViewBean bean, Consumer<ViewBean> change) {
        ViewBean before = bean.clone();
        change.accept(bean);
        if (LayoutRelations.isRelative(bean.parentType)) {
            ArrayList<ViewBean> siblingsBefore = new ArrayList<>();
            ArrayList<ViewBean> siblingsAfter = new ArrayList<>();
            for (ViewBean view : ProjectDataManager.getProjectDataManager(scId).getViews(xmlName)) {
                if (!Objects.equals(view.parent, bean.parent)) continue;
                boolean self = Objects.equals(view.id, bean.id);
                siblingsBefore.add(self ? before : view);
                siblingsAfter.add(self ? bean : view);
            }
            if (!LayoutRelations.cyclicRules(siblingsBefore).containsAll(LayoutRelations.cyclicRules(siblingsAfter))) {
                bean.copy(before);
                SketchToast.warning(getContext(), getString(R.string.design_relations_circular), SketchToast.TOAST_NORMAL).show();
                viewPane.getRelationsOverlay().invalidate();
                return false;
            }
        }
        ViewHistoryManager.getInstance(scId).recordChange(xmlName, before, bean.clone());
        if (historyChangeListener != null) historyChangeListener.onCallback();
        selectView(bean);
        onSelectionChanged();
        return true;
    }

    private boolean canFreeMove(View view) {
        return view instanceof ItemView item && item == selectedItem && !item.getFixed()
                && (LayoutRelations.supports(item.getBean()) || view.getParent() instanceof ItemFrameLayout)
                && view.getParent() instanceof ViewGroup;
    }

    private void updateFreeMove(View view, MotionEvent event) {
        float scale = viewPane.getScaleX() <= 0 ? 1f : viewPane.getScaleX();
        view.setTranslationX(freeMoveBaseX);
        view.setTranslationY(freeMoveBaseY);
        PointF snapped = viewPane.getRelationsOverlay().snapMove(view,
                (event.getRawX() - posInitX) / scale, (event.getRawY() - posInitY) / scale);
        view.setTranslationX(freeMoveBaseX + snapped.x);
        view.setTranslationY(freeMoveBaseY + snapped.y);
    }

    private void finishFreeMove(View view, MotionEvent event) {
        freeMoving = false;
        float movedX = view.getTranslationX() - freeMoveBaseX;
        float movedY = view.getTranslationY() - freeMoveBaseY;
        view.setTranslationX(freeMoveBaseX);
        view.setTranslationY(freeMoveBaseY);
        viewPane.getRelationsOverlay().clearGuides();
        viewPane.getRelationsOverlay().setDropTarget(null, -1);
        if (!(view instanceof ItemView item) || !(view.getParent() instanceof ViewGroup parent)) return;
        float density = getResources().getDisplayMetrics().density;
        int dx = Math.round(movedX / density);
        int dy = Math.round(movedY / density);
        if (dx == 0 && dy == 0) return;
        if (parent instanceof ItemFrameLayout) {
            int contentLeft = parent.getPaddingLeft();
            int contentTop = parent.getPaddingTop();
            int contentW = Math.max(1, parent.getWidth() - contentLeft - parent.getPaddingRight());
            int contentH = Math.max(1, parent.getHeight() - contentTop - parent.getPaddingBottom());
            float newLeftPx = view.getLeft() + movedX - contentLeft;
            float newTopPx = view.getTop() + movedY - contentTop;
            int horizontal = LayoutRelationsOverlay.third(newLeftPx + view.getWidth() / 2f, contentW, Gravity.LEFT, Gravity.CENTER_HORIZONTAL, Gravity.RIGHT);
            int vertical = LayoutRelationsOverlay.third(newTopPx + view.getHeight() / 2f, contentH, Gravity.TOP, Gravity.CENTER_VERTICAL, Gravity.BOTTOM);
            int gravity = horizontal | vertical;
            int mLeft = snapFrameMarginDp(newLeftPx / density);
            int mTop = snapFrameMarginDp(newTopPx / density);
            int mRight = snapFrameMarginDp((contentW - (newLeftPx + view.getWidth())) / density);
            int mBottom = snapFrameMarginDp((contentH - (newTopPx + view.getHeight())) / density);
            applyRelationChange(item.getBean(), bean -> LayoutRelations.placeInFrame(bean, gravity, mLeft, mTop, mRight, mBottom));
            return;
        }
        int left = Math.round((view.getLeft() - parent.getPaddingLeft()) / density);
        int top = Math.round((view.getTop() - parent.getPaddingTop()) / density);
        int freeX = Math.round((parent.getWidth() - parent.getPaddingLeft() - parent.getPaddingRight() - view.getWidth()) / density);
        int freeY = Math.round((parent.getHeight() - parent.getPaddingTop() - parent.getPaddingBottom() - view.getHeight()) / density);
        applyRelationChange(item.getBean(), bean -> LayoutRelations.moveBy(bean, dx, dy, left, top, freeX, freeY));
    }

    private static int snapFrameMarginDp(float marginDp) {
        int rounded = Math.max(0, Math.round(marginDp));
        return rounded <= 8 ? 0 : rounded;
    }

    private void onSelectionChanged() {
        viewPane.getRelationsOverlay().setSelected(selectedItem);
    }

    public boolean isShowingAllRelations() {
        return viewPane.getRelationsOverlay().isShowingAllRelations();
    }

    public void setShowAllRelations(boolean showAll) {
        viewPane.getRelationsOverlay().setShowAllRelations(showAll);
    }

    public boolean canEditSelectionRelations() {
        return selectedItem != null && LayoutRelations.supports(selectedItem.getBean());
    }

    public void centerSelection(boolean horizontal) {
        applyToSelection(bean -> LayoutRelations.center(bean, horizontal));
    }

    public void clearSelectionRelations() {
        applyToSelection(LayoutRelations::clearAll);
    }

    private void applyToSelection(Consumer<ViewBean> change) {
        if (selectedItem == null || !LayoutRelations.supports(selectedItem.getBean())) {
            SketchToast.warning(getContext(), getString(R.string.design_relations_select_child), SketchToast.TOAST_NORMAL).show();
            return;
        }
        applyRelationChange(selectedItem.getBean(), change);
    }

    public void refreshStringTexts() {
        if (scId == null || xmlName == null || viewPane == null) return;
        ArrayList<ViewBean> views = ProjectDataManager.getProjectDataManager(scId).getViews(xmlName);
        if (views == null) return;
        for (ViewBean bean : views) {
            if (bean == null || bean.text == null) continue;
            if (ProjectStrings.isReference(bean.text.text) || ProjectStrings.isReference(bean.text.hint)) {
                if (viewPane.findItemViewByTag(bean.id) != null) viewPane.updateView(bean);
            }
        }
    }

    private void showPaletteFavorite() {
        paletteWidget.animate().alpha(0f).setDuration(100).withEndAction(() -> {
            paletteWidget.setVisibility(View.GONE);
            paletteFavorite.setAlpha(0f);
            paletteFavorite.setVisibility(View.VISIBLE);
            paletteFavorite.animate().alpha(1f).setDuration(100).start();
        }).start();
    }

    private void showPaletteWidget() {
        paletteFavorite.animate().alpha(0f).setDuration(100).withEndAction(() -> {
            paletteFavorite.setVisibility(View.GONE);
            paletteWidget.setAlpha(0f);
            paletteWidget.setVisibility(View.VISIBLE);
            paletteWidget.animate().alpha(1f).setDuration(100).start();
        }).start();
    }

    @Override
    public void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
        if (isLayoutChanged && previewSurface != null) {
            if (previewSurface.getWidth() > 0 && previewSurface.getHeight() > 0) {
                isLayoutChanged = false;
                previewSurface.post(this::updateLayoutPreview);
            } else {
                previewSurface.post(() -> {
                    if (previewSurface.getWidth() > 0 && previewSurface.getHeight() > 0) {
                        isLayoutChanged = false;
                        updateLayoutPreview();
                    }
                });
            }
        }
    }

    @Override
    public boolean onTouch(View view, MotionEvent motionEvent) {
        String parentId;
        int actionMasked = motionEvent.getActionMasked();
        if (motionEvent.getPointerId(motionEvent.getActionIndex()) > 0) return true;
        if (view == viewPane) {
            if (actionMasked == MotionEvent.ACTION_DOWN) {
                clearSelection();
                currentTouchedView = null;
            }
            return true;
        } else if (actionMasked == MotionEvent.ACTION_DOWN) {
            isDragged = false;
            freeMoving = false;
            posInitX = motionEvent.getRawX();
            posInitY = motionEvent.getRawY();
            currentTouchedView = view;
            freeMoveBaseX = view.getTranslationX();
            freeMoveBaseY = view.getTranslationY();
            if (view instanceof ItemView bean && bean.getFixed()) return true;
            if (isInsideItemScrollView(view) && draggingListener != null) draggingListener.onDragStarted();
            handler.postDelayed(longPressRunnable, ViewConfiguration.getLongPressTimeout() / 2);
            return true;
        } else if (actionMasked != MotionEvent.ACTION_UP) {
            if (actionMasked != MotionEvent.ACTION_MOVE) {
                if (actionMasked == MotionEvent.ACTION_CANCEL || actionMasked == MotionEvent.ACTION_SCROLL) {
                    if (freeMoving) {
                        freeMoving = false;
                        view.setTranslationX(freeMoveBaseX);
                        view.setTranslationY(freeMoveBaseY);
                        viewPane.getRelationsOverlay().clearGuides();
                        viewPane.getRelationsOverlay().setDropTarget(null, -1);
                    }
                    if (isDragged && currentTouchedView instanceof ItemView) currentTouchedView.setVisibility(View.VISIBLE);
                    paletteWidget.setScrollEnabled(true);
                    paletteFavorite.setScrollEnabled(true);
                    if (draggingListener != null) draggingListener.onDragEnded();
                    showDeleteView(false, false);
                    dummyView.setDummyVisibility(View.GONE);
                    viewPane.clearViews();
                    handler.removeCallbacks(longPressRunnable);
                    isDragged = false;
                    return true;
                }
                return true;
            } else if (!isDragged) {
                if (freeMoving) {
                    updateFreeMove(view, motionEvent);
                    return true;
                }
                if (Math.abs(posInitX - motionEvent.getRawX()) >= minDist || Math.abs(posInitY - motionEvent.getRawY()) >= minDist) {
                    handler.removeCallbacks(longPressRunnable);
                    if (canFreeMove(view)) {
                        freeMoving = true;
                        if (view.getParent() != null) view.getParent().requestDisallowInterceptTouchEvent(true);
                        updateFreeMove(view, motionEvent);
                        return true;
                    }
                    currentTouchedView = null;
                    return true;
                }
                return true;
            } else {
                handler.removeCallbacks(longPressRunnable);
                dummyView.updateDummyPosition(view, motionEvent.getRawX(), motionEvent.getRawY(), posInitX, posInitY);
                if (hitTestIconDelete(motionEvent.getRawX(), motionEvent.getRawY())) {
                    dummyView.setAllow(true);
                    updateDeleteIcon(true, currentTouchedView instanceof IconCustomWidget);
                    return true;
                }
                if (isDeleteActive) updateDeleteIcon(false, currentTouchedView instanceof IconCustomWidget);
                if (hitTestToPane(motionEvent.getRawX(), motionEvent.getRawY())) {
                    dummyView.setAllow(true);
                    boolean isNotIcon = !isViewAnIconBase(currentTouchedView);
                    int width = isNotIcon ? currentTouchedView.getWidth() : currentTouchedView instanceof IconLinearHorizontal ? ViewGroup.LayoutParams.MATCH_PARENT : defaultIconWidth;
                    int height = isNotIcon ? currentTouchedView.getHeight() : currentTouchedView instanceof IconLinearVertical ? ViewGroup.LayoutParams.MATCH_PARENT : defaultIconHeight;
                    viewPane.updateView((int) motionEvent.getRawX(), (int) motionEvent.getRawY(), width, height);
                } else {
                    dummyView.setAllow(false);
                    viewPane.resetView(true);
                }
                return true;
            }
        } else if (!isDragged) {
            if (freeMoving) {
                finishFreeMove(view, motionEvent);
                currentTouchedView = null;
                handler.removeCallbacks(longPressRunnable);
                if (draggingListener != null) draggingListener.onDragEnded();
                return true;
            }
            if (currentTouchedView instanceof ItemView sy) setSelectedItem(sy, true);
            if (draggingListener != null) draggingListener.onDragEnded();
            dummyView.setDummyVisibility(View.GONE);
            currentTouchedView = null;
            viewPane.clearViews();
            handler.removeCallbacks(longPressRunnable);
            return true;
        } else {
            if (dummyView.getAllow()) {
                if (isDeleteActive && currentTouchedView instanceof ItemView widget) {
                    deleteWidget(widget.getBean());
                } else if (isDeleteActive && currentTouchedView instanceof WidgetPaletteIcon collectionWidget) {
                    deleteWidgetFromCollection(collectionWidget.getName());
                } else if (isDeleteActive && currentTouchedView instanceof IconCustomWidget) {
                    Object tag = view.getTag();
                    if (tag instanceof Integer) widgetsCreatorManager.showActionsDialog((int) tag);
                } else {
                    viewPane.resetView(false);
                    if (currentTouchedView instanceof WidgetPaletteIcon uyVar) {
                        ArrayList<ViewBean> widgetViews = new ArrayList<>();
                        EncryptedFileUtil fileUtil = new EncryptedFileUtil();
                        boolean areImagesAdded = false;
                        for (int idx = 0; idx < uyVar.getData().size(); idx++) {
                            ViewBean viewBean = uyVar.getData().get(idx);
                            widgetViews.add(viewBean.clone());
                            String backgroundResource = viewBean.layout.backgroundResource;
                            String resName = viewBean.image.resName;
                            if (!ProjectDataManager.getResourceManager(scId).hasImage(backgroundResource) && ImageCollectionManager.getInstance().hasResource(backgroundResource)) {
                                ProjectResourceBean bgResource = ImageCollectionManager.getInstance().getResourceByName(backgroundResource);
                                try {
                                    fileUtil.copyFile(SketchwarePaths.getCollectionPath() + File.separator + "image" + File.separator + "data" + File.separator + bgResource.resFullName, SketchwarePaths.getImagesPath() + File.separator + scId + File.separator + bgResource.resFullName);
                                } catch (Exception e) {
                                    LogUtil.e("ViewEditor", "", e);
                                }
                                ProjectDataManager.getResourceManager(scId).images.add(bgResource);
                                areImagesAdded = true;
                            }
                            if (!ProjectDataManager.getResourceManager(scId).hasImage(resName) && ImageCollectionManager.getInstance().hasResource(resName)) {
                                ProjectResourceBean imgResource = ImageCollectionManager.getInstance().getResourceByName(resName);
                                try {
                                    fileUtil.copyFile(SketchwarePaths.getCollectionPath() + File.separator + "image" + File.separator + "data" + File.separator + imgResource.resFullName, SketchwarePaths.getImagesPath() + File.separator + scId + File.separator + imgResource.resFullName);
                                } catch (Exception ex) {
                                    LogUtil.e("ViewEditor", "", ex);
                                }
                                ProjectDataManager.getResourceManager(scId).images.add(imgResource);
                                areImagesAdded = true;
                            }
                        }
                        if (areImagesAdded) {
                            SketchToast.toast(getContext(), Helper.getResString(R.string.view_widget_favorites_image_auto_added), SketchToast.TOAST_NORMAL).show();
                        }
                        if (!widgetViews.isEmpty() && viewPane.updateViewBeanProperties(widgetViews.get(0), (int) motionEvent.getRawX(), (int) motionEvent.getRawY())) {
                            HashMap<String, String> idMappings = new HashMap<>();
                            for (ViewBean next : widgetViews) {
                                idMappings.put(next.id, ProjectDataManager.getProjectDataManager(scId).hasView(projectFileBean.getXmlName(), next.id) ? generateWidgetId(next) : next.id);
                                next.id = idMappings.get(next.id);
                                if (widgetViews.indexOf(next) != 0 && (parentId = next.parent) != null && !parentId.isEmpty()) {
                                    String mappedParent = idMappings.get(next.parent);
                                    if (mappedParent != null) next.parent = mappedParent;
                                }
                                ProjectStrings.externalize(scId, next);
                                ProjectDataManager.getProjectDataManager(scId).addView(xmlName, next);
                            }
                            setSelectedItem(addViews(widgetViews, true), true);
                        }
                    } else if (currentTouchedView instanceof IconBase icon) {
                        ViewBean bean = icon.getBean();
                        bean.id = icon instanceof IconPreset preset ? generateWidgetId(preset.getPreset().idPrefix) : generateWidgetId(bean);
                        if (viewPane.updateViewBeanProperties(bean, (int) motionEvent.getRawX(), (int) motionEvent.getRawY())) {
                            ProjectStrings.externalize(scId, bean);
                            ProjectDataManager.getProjectDataManager(scId).addView(xmlName, bean);
                            if (bean.type == ViewBean.VIEW_TYPE_WIDGET_BUTTON && projectFileBean.fileType == ProjectFileBean.PROJECT_FILE_TYPE_ACTIVITY) {
                                ProjectDataManager.getProjectDataManager(scId).addEvent(projectFileBean.getJavaName(), EventBean.EVENT_TYPE_VIEW, bean.type, bean.id, "onClick");
                            }
                            setSelectedItem(addView(bean, true), true);
                            if (bean.type == ViewBeans.VIEW_TYPE_LAYOUT_INCLUDE) {
                                showIncludeLayoutPicker(bean);
                            }
                        }
                    } else if (currentTouchedView instanceof ItemView sy) {
                        ViewBean bean = sy.getBean();
                        if (viewPane.updateViewBeanProperties(bean, (int) motionEvent.getRawX(), (int) motionEvent.getRawY())) {
                            setSelectedItem(moveView(bean, true), true);
                        } else {
                            currentTouchedView.setVisibility(View.VISIBLE);
                        }
                    }
                }
            } else if (currentTouchedView instanceof ItemView) {
                currentTouchedView.setVisibility(View.VISIBLE);
            }
            paletteWidget.setScrollEnabled(true);
            paletteFavorite.setScrollEnabled(true);
            if (draggingListener != null) draggingListener.onDragEnded();
            showDeleteView(false, false);
            dummyView.setDummyVisibility(View.GONE);
            currentTouchedView = null;
            viewPane.clearViews();
            handler.removeCallbacks(longPressRunnable);
            isDragged = false;
            return true;
        }
    }

    public void deleteWidget(ViewBean viewBean) {
        var projectDataStore = ProjectDataManager.getProjectDataManager(scId);
        ArrayList<ViewBean> viewsToRemove = ViewHierarchy.withDescendants(projectDataStore.getViews(xmlName), viewBean);
        IncludedViews.forgetLogicReachedThrough(projectDataStore, scId, xmlName, viewsToRemove);
        for (int size = viewsToRemove.size() - 1; size >= 0; size--) {
            projectDataStore.removeView(projectFileBean, viewsToRemove.get(size));
        }
        removeViews(viewsToRemove, true);
    }

    public void setFavoriteData(ArrayList<WidgetCollectionBean> collections) {
        clearCollectionWidget();
        for (WidgetCollectionBean next : collections) addFavoriteViews(next.name, next.widgets);
    }

    public void setOnDraggingListener(DraggingListener dragListener) { draggingListener = dragListener; }
    public void setOnHistoryChangeListener(SimpleCallback listener) { historyChangeListener = listener; }
    public void setOnWidgetSelectedListener(BuildCallback listener) { widgetSelectedListener = listener; }
    public void setPaletteLayoutVisible(int i) { paletteWidget.setLayoutVisible(i); }
    public void setScreenType(int i) { screenType = (i == 1) ? 0 : 1; }

    private void initialize(Context context) {
        ViewUtil.inflateLayoutInto(context, this, R.layout.view_editor);

        paletteWidget = findViewById(R.id.palette_widget);
        paletteFavorite = findViewById(R.id.palette_favorite);
        dummyView = findViewById(R.id.dummy);
        deleteIcon = findViewById(R.id.icon_delete);
        deleteText = findViewById(R.id.text_delete);
        deleteView = findViewById(R.id.delete_view);
        previewSurface = findViewById(R.id.shape);
        previewSurface.setVisibility(View.INVISIBLE);
        findViewById(R.id.layout_palette).setVisibility(View.GONE);
        togglePalette = findViewById(R.id.toggle_palette);
        if (togglePalette != null) {
            togglePalette.setClickable(true);
            togglePalette.setEnabled(true);
            togglePalette.setOnClickListener(v -> setPaletteHidden(!paletteHidden));
        }
        paletteGroup = findViewById(R.id.palette_group);
        previewTools = findViewById(R.id.preview_tools);
        zoomPercentView = findViewById(R.id.preview_zoom_percent);
        previewScaleDetector = new ScaleGestureDetector(context,
                new ScaleGestureDetector.SimpleOnScaleGestureListener() {
                    @Override
                    public boolean onScale(ScaleGestureDetector detector) {
                        adjustPreviewZoom(detector.getScaleFactor());
                        return true;
                    }
                });
        findViewById(R.id.preview_zoom_out).setOnClickListener(v -> stepPreviewZoom(-0.1f));
        findViewById(R.id.preview_zoom_in).setOnClickListener(v -> stepPreviewZoom(0.1f));
        zoomPercentView.setOnClickListener(v -> resetPreviewZoom());
        zoomPercentView.setOnLongClickListener(v -> {
            showPreviewZoomDialog();
            return true;
        });
        findViewById(R.id.preview_canvas_settings).setOnClickListener(v -> showCanvasSettings());

        addPaletteGroupItems();

        dip = ViewUtil.dpToPx(context, 1.0f);
        defaultIconWidth = (int) (defaultIconWidth * dip);
        defaultIconHeight = (int) (defaultIconHeight * dip);
        displayWidth = getResources().getDisplayMetrics().widthPixels;
        displayHeight = getResources().getDisplayMetrics().heightPixels;

        screenContainer = new LinearLayout(context);
        screenContainer.setOrientation(LinearLayout.VERTICAL);
        screenContainer.setGravity(Gravity.CENTER);
        screenContainer.setLayoutParams(new FrameLayout.LayoutParams(displayWidth, displayHeight));
        previewSurface.addView(screenContainer);

        bgStatus = new LinearLayout(context);
        bgStatus.setBackgroundColor(ContextCompat.getColor(context, R.color.editor_statusbar_bg));
        bgStatus.setOrientation(LinearLayout.HORIZONTAL);
        bgStatus.setGravity(Gravity.CENTER_VERTICAL);
        bgStatus.setLayoutParams(new FrameLayout.LayoutParams(displayWidth, (int) (dip * 25f)));

        fileName = new TextView(context);
        fileName.setTextColor(Color.WHITE);
        fileName.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        fileName.setPadding((int) (dip * 8f), 0, 0, 0);
        fileName.setGravity(Gravity.CENTER_VERTICAL);
        bgStatus.addView(fileName);

        imgPhoneTopBg = new ImageView(context);
        imgPhoneTopBg.setImageResource(R.drawable.phone_bg_top);
        imgPhoneTopBg.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        imgPhoneTopBg.setScaleType(ImageView.ScaleType.FIT_END);
        bgStatus.addView(imgPhoneTopBg);
        previewSurface.addView(bgStatus);

        toolbar = new LinearLayout(context);
        toolbar.setBackgroundColor(ContextCompat.getColor(context, R.color.editor_toolbar_bg));
        toolbar.setOrientation(LinearLayout.HORIZONTAL);
        toolbar.setGravity(Gravity.CENTER_VERTICAL);
        toolbar.setLayoutParams(new FrameLayout.LayoutParams(displayWidth, (int) (dip * 48f)));

        TextView tvToolbar = new TextView(context);
        tvToolbar.setTextColor(Color.WHITE);
        tvToolbar.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        tvToolbar.setPadding((int) (dip * 16f), 0, 0, 0);
        tvToolbar.setGravity(Gravity.CENTER_VERTICAL);
        tvToolbar.setTextSize(15f);
        tvToolbar.setText(Helper.getResString(R.string.editor_preview_toolbar));
        tvToolbar.setTypeface(null, Typeface.BOLD);
        toolbar.addView(tvToolbar);
        previewSurface.addView(toolbar);

        viewPane = new ViewPane(getContext());
        viewPane.setLayoutParams(new FrameLayout.LayoutParams(displayWidth, displayHeight));
        viewPane.setOnTouchListener(this);
        previewSurface.addView(viewPane);
        viewPane.getRelationsOverlay().setCallback(this::applyRelationChange);

        vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
        useVibrate = new SharedPrefsHelper(context, "P12").getBoolean("P12I0", true);
        minDist = ViewConfiguration.get(context).getScaledTouchSlop();

        paletteWidget.cardView.setOnClickListener(view -> widgetsCreatorManager.showWidgetsCreatorDialog(-1));
        paletteWidget.aicardView.setOnClickListener(view -> {
            if (view.getContext() instanceof DesignActivity) ((DesignActivity) view.getContext()).launchAiGenerateLayout();
        });

        colorSurfaceContainerHighest = ThemeUtils.getColor(deleteView, R.attr.colorSurfaceContainerHighest);
        colorCoolGreenContainer = ThemeUtils.getColor(deleteView, R.attr.colorCoolGreenContainer);
        colorCoolGreen = ThemeUtils.getColor(deleteView, R.attr.colorCoolGreen);
        colorErrorContainer = ThemeUtils.getColor(deleteView, R.attr.colorErrorContainer);
        colorError = ThemeUtils.getColor(deleteView, R.attr.colorOnErrorContainer);

        loadPreviewSettings(context);
        applyPaletteState(paletteHidden, false);
        initialDeleteViewUi();
        previewSurface.post(() -> {
            if (previewSurface.getWidth() > 0 && previewSurface.getHeight() > 0) {
                isLayoutChanged = false;
                updateLayoutPreview();
            }
        });
    }

    public void removeViews(ArrayList<ViewBean> views, boolean recordHistory) {
        if (recordHistory) {
            ViewHistoryManager.getInstance(scId).recordRemove(projectFileBean.getXmlName(), views);
            if (historyChangeListener != null) historyChangeListener.onCallback();
        }
        for (int size = views.size() - 1; size >= 0; size--) removeView(views.get(size));
    }

    private void clearCollectionWidget() { paletteFavorite.removeAllWidgets(); }
    public void removeWidgetsAndLayouts() { paletteWidget.removeWidgetLayouts(); paletteWidget.removeWidgets(); }

    public ItemView selectView(ViewBean viewBean) {
        ItemView g = viewPane.updateView(viewBean);
        if (widgetSelectedListener != null) {
            widgetSelectedListener.onSelectionChanged();
            widgetSelectedListener.onViewSelected(viewBean.id);
        }
        return g;
    }

    public void removeView(ViewBean viewBean) { viewPane.removeView(viewBean); }

    private void handleDragStart() {
        if (currentTouchedView == null) return;
        if (isViewAnIconBase(currentTouchedView)) {
            boolean isAppCompatEnabled = ProjectDataManager.getLibraryManager(scId).getCompat().isEnabled();
            if (currentTouchedView instanceof WidgetPaletteIcon collectionWidget) {
                var collectionData = collectionWidget.getData();
                boolean isAdViewUsed = false;
                for (ViewBean view : collectionData) {
                    if (view.type == ViewBean.VIEW_TYPE_WIDGET_ADVIEW) { isAdViewUsed = true; break; }
                }
                if (isAdViewUsed && draggingListener != null && !draggingListener.isAdmobEnabled()) {
                    SketchToast.warning(getContext(), Helper.getResString(R.string.design_library_guide_setup_first), SketchToast.TOAST_NORMAL).show();
                    return;
                }
                boolean isMapViewUsed = false;
                for (ViewBean view : collectionData) {
                    if (view.type == ViewBean.VIEW_TYPE_WIDGET_MAPVIEW) { isMapViewUsed = true; break; }
                }
                if (isMapViewUsed && draggingListener != null && !draggingListener.isGoogleMapEnabled()) {
                    SketchToast.warning(getContext(), Helper.getResString(R.string.design_library_guide_setup_first), SketchToast.TOAST_NORMAL).show();
                    return;
                }
                boolean isAppCompatViewUsed = false;
                for (ViewBean view : collectionData) {
                    switch (view.type) {
                        case ViewBeans.VIEW_TYPE_WIDGET_MATERIALBUTTON, ViewBeans.VIEW_TYPE_WIDGET_RECYCLERVIEW,
                             ViewBeans.VIEW_TYPE_LAYOUT_BOTTOMNAVIGATIONVIEW, ViewBeans.VIEW_TYPE_LAYOUT_TABLAYOUT,
                             ViewBeans.VIEW_TYPE_LAYOUT_VIEWPAGER, ViewBeans.VIEW_TYPE_LAYOUT_COLLAPSINGTOOLBARLAYOUT,
                             ViewBeans.VIEW_TYPE_LAYOUT_TEXTINPUTLAYOUT, ViewBeans.VIEW_TYPE_LAYOUT_SWIPEREFRESHLAYOUT,
                             ViewBeans.VIEW_TYPE_LAYOUT_CARDVIEW -> isAppCompatViewUsed = true;
                    }
                    if (isAppCompatViewUsed) break;
                }
                if (isAppCompatViewUsed && !isAppCompatEnabled) {
                    SketchToast.warning(getContext(), Helper.getResString(R.string.design_library_guide_setup_first), SketchToast.TOAST_NORMAL).show();
                    return;
                }
            } else if (currentTouchedView instanceof IconAdView && draggingListener != null && !draggingListener.isAdmobEnabled()) {
                SketchToast.warning(getContext(), Helper.getResString(R.string.design_library_guide_setup_first), SketchToast.TOAST_NORMAL).show();
                return;
            } else if (currentTouchedView instanceof IconMapView && draggingListener != null && !draggingListener.isGoogleMapEnabled()) {
                SketchToast.warning(getContext(), Helper.getResString(R.string.design_library_guide_setup_first), SketchToast.TOAST_NORMAL).show();
                return;
            } else if (currentTouchedView instanceof AndroidxOrMaterialView && !isAppCompatEnabled) {
                SketchToast.warning(getContext(), Helper.getResString(R.string.design_library_guide_setup_first), SketchToast.TOAST_NORMAL).show();
                return;
            } else if (currentTouchedView instanceof IconPreset presetIcon) {
                BuiltInWidgets.Preset preset = presetIcon.getPreset();
                boolean material3 = new Material3LibraryManager(getContext(), scId).isMaterial3Enabled();
                if (!preset.isAvailable(isAppCompatEnabled, material3)) {
                    SketchToast.warning(getContext(), Helper.getResString(preset.requirement == BuiltInWidgets.Requirement.MATERIAL3
                            ? R.string.design_preset_needs_material3 : R.string.design_library_guide_setup_first), SketchToast.TOAST_NORMAL).show();
                    return;
                }
            }
        }
        paletteWidget.setScrollEnabled(false);
        paletteFavorite.setScrollEnabled(false);
        if (draggingListener != null) draggingListener.onDragStarted();
        if (useVibrate) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(100, VibrationEffect.DEFAULT_AMPLITUDE));
            } else {
                vibrator.vibrate(100L);
            }
        }
        isDragged = true;
        dummyView.captureViewBitmap(currentTouchedView);
        dummyView.bringToFront();
        clearSelection();
        dummyView.updateDummyPosition(currentTouchedView, posInitX, posInitY, posInitX, posInitY);
        if (isViewAnIconBase(currentTouchedView)) {
            showDeleteView(currentTouchedView instanceof WidgetPaletteIcon || currentTouchedView instanceof IconCustomWidget, currentTouchedView instanceof IconCustomWidget);
            viewPane.addRootLayout(null);
        } else {
            currentTouchedView.setVisibility(View.GONE);
            showDeleteView(true, currentTouchedView instanceof IconCustomWidget);
            viewPane.addRootLayout(((ItemView) currentTouchedView).getBean());
        }
        if (hitTestToPane(posInitX, posInitY)) {
            dummyView.setAllow(true);
            boolean isNotIcon = !isViewAnIconBase(currentTouchedView);
            int width = isNotIcon ? currentTouchedView.getWidth() : currentTouchedView instanceof IconLinearHorizontal ? ViewGroup.LayoutParams.MATCH_PARENT : defaultIconWidth;
            int height = isNotIcon ? currentTouchedView.getHeight() : currentTouchedView instanceof IconLinearVertical ? ViewGroup.LayoutParams.MATCH_PARENT : defaultIconHeight;
            viewPane.updateView((int) posInitX, (int) posInitY, width, height);
            return;
        }
        dummyView.setAllow(false);
        viewPane.resetView(true);
    }

    public ItemView moveView(ViewBean viewBean, boolean recordHistory) {
        if (recordHistory) {
            ViewHistoryManager.getInstance(scId).recordMove(projectFileBean.getXmlName(), viewBean);
            if (historyChangeListener != null) historyChangeListener.onCallback();
        }
        return viewPane.moveView(viewBean);
    }

    public ItemView createAndAddView(ViewBean viewBean) {
        View itemView = viewPane.createItemView(viewBean);
        viewPane.addViewAndUpdateIndex(itemView);
        String generatedId = SketchwarePaths.getWidgetTypeName(viewBean.type);
        if (viewBean.id.indexOf(generatedId) == 0 && viewBean.id.length() > generatedId.length()) {
            try {
                int intValue = Integer.parseInt(viewBean.id.substring(generatedId.length()));
                if (viewBean.type >= 0 && viewBean.type < countItems.length && countItems[viewBean.type] < intValue) countItems[viewBean.type] = intValue;
            } catch (NumberFormatException ignored) {}
        }
        itemView.setOnTouchListener(this);
        return (ItemView) itemView;
    }

    private boolean isInsideItemScrollView(View view) {
        for (ViewParent parent = view.getParent(); parent != null && parent != this; parent = parent.getParent()) {
            if (parent instanceof ItemVerticalScrollView || parent instanceof ItemHorizontalScrollView) return true;
        }
        return false;
    }

    private boolean hitTestToPane(float x, float y) {
        int[] locationOnScreen = new int[2];
        viewPane.getLocationOnScreen(locationOnScreen);
        return x > locationOnScreen[0]
                && x < locationOnScreen[0] + viewPane.getWidth() * viewPane.getScaleX()
                && y > locationOnScreen[1]
                && y < locationOnScreen[1] + viewPane.getHeight() * viewPane.getScaleY();
    }

    private void deleteWidgetFromCollection(String widgetName) {
        MaterialAlertDialogBuilder dialog = new MaterialAlertDialogBuilder(getContext());
        dialog.setTitle(Helper.getResString(R.string.view_widget_favorites_delete_title));
        dialog.setIcon(R.drawable.ic_mtrl_delete);
        dialog.setMessage(Helper.getResString(R.string.view_widget_favorites_delete_message));
        dialog.setPositiveButton(Helper.getResString(R.string.common_word_delete), (v, which) -> {
            WidgetCollectionManager.getInstance().removeWidget(widgetName, true);
            setFavoriteData(WidgetCollectionManager.getInstance().getWidgets());
            v.dismiss();
        });
        dialog.setNegativeButton(Helper.getResString(R.string.common_word_cancel), null);
        dialog.show();
    }

    private String getString(@StringRes int res) { return getContext().getString(res); }

    private void cancelAnimation() {
        if (deleteViewShowAnimator.isRunning()) deleteViewShowAnimator.cancel();
        if (deleteViewHideAnimator.isRunning()) deleteViewHideAnimator.cancel();
    }

    private void setPreviewColors(String scId) {
        bgStatus.setBackgroundColor(ProjectFile.getColor(scId, ProjectFile.COLOR_PRIMARY_DARK));
        imgPhoneTopBg.setBackgroundColor(ProjectFile.getColor(scId, ProjectFile.COLOR_PRIMARY_DARK));
        toolbar.setBackgroundColor(ProjectFile.getColor(scId, ProjectFile.COLOR_PRIMARY));
    }

    private void showDeleteView(boolean show, boolean isCustomWidget) {
        if (isCustomWidget) {
            deleteIcon.setImageDrawable(AppCompatResources.getDrawable(getContext(), R.drawable.ic_mtrl_edit));
            deleteText.setText(Helper.getResString(R.string.editor_drag_to_actions));
            setDeleteViewIconAndTextUi(true);
        } else if (show) {
            deleteIcon.setImageDrawable(AppCompatResources.getDrawable(getContext(), R.drawable.ic_mtrl_delete));
            deleteText.setText(Helper.getResString(R.string.editor_drag_to_delete));
            setDeleteViewIconAndTextUi(false);
        }
        deleteView.bringToFront();
        if (!isAnimating) animateUpDown();
        if (isPaletteVisible == show) return;
        isPaletteVisible = show;
        cancelAnimation();
        if (show) deleteViewShowAnimator.start();
        else deleteViewHideAnimator.start();
    }

    public void initialize(String projectId, ProjectFileBean projectFileBean) {
        scId = projectId;
        setPreviewColors(projectId);
        if (viewPane != null) viewPane.initialize(projectId, false);
        this.projectFileBean = projectFileBean;
        xmlName = projectFileBean.getXmlName();
        fileName.setText(projectFileBean.fileType == ProjectFileBean.PROJECT_FILE_TYPE_DRAWER
                ? (projectFileBean.fileName != null && !projectFileBean.fileName.isEmpty() ? projectFileBean.fileName.substring(1) : "")
                : projectFileBean.getXmlName());
        removeFab();
        if (projectFileBean.fileType == ProjectFileBean.PROJECT_FILE_TYPE_ACTIVITY) {
            hasToolbar = projectFileBean.hasActivityOption(ProjectFileBean.OPTION_ACTIVITY_TOOLBAR);
            isFullscreen = projectFileBean.hasActivityOption(ProjectFileBean.OPTION_ACTIVITY_FULLSCREEN);
            if (projectFileBean.hasActivityOption(ProjectFileBean.OPTION_ACTIVITY_FAB)) {
                addFab(ProjectDataManager.getProjectDataManager(projectId).getFabView(projectFileBean.getXmlName()));
            }
        } else {
            hasToolbar = false;
            isFullscreen = false;
        }
        isLayoutChanged = true;
        refreshPreviewLayout();
    }

    public void updateSelection(String tag) {
        ItemView previousSelected;
        ItemView itemView = viewPane.findItemViewByTag(tag);
        if (itemView == null || (previousSelected = selectedItem) == itemView) return;
        if (previousSelected != null) previousSelected.setSelection(false);
        itemView.setSelection(true);
        selectedItem = itemView;
        onSelectionChanged();
    }

    private void loadPreviewSettings(Context context) {
        android.content.SharedPreferences preferences = context.getSharedPreferences("design_preview", Context.MODE_PRIVATE);
        float density = getResources().getDisplayMetrics().density;
        if (density <= 0f) density = 1f;
        previewWidthDp = preferences.getInt("width", Math.max(240, Math.round(getResources().getDisplayMetrics().widthPixels / density)));
        previewHeightDp = preferences.getInt("height", Math.max(400, Math.round(getResources().getDisplayMetrics().heightPixels / density)));
        previewFrameEnabled = preferences.getBoolean("frame", false);
        previewFrameStyle = DeviceFrameDrawable.clampStyle(
                preferences.getInt("frame_style", DeviceFrameDrawable.CLASSIC));
        previewGridEnabled = preferences.getBoolean("grid", true);
        previewTheme = preferences.getInt("canvas_theme", 0);
        zoomLocked = preferences.getBoolean("zoom_locked", false);
        paletteHidden = preferences.getBoolean("palette_hidden", false);
        applyCanvasBackground();
    }

    public void stepPreviewZoom(float delta) {
        if (zoomLocked || Float.isNaN(delta) || Float.isInfinite(delta)) return;
        previewZoom = Math.max(0.25f, Math.min(2f, Math.round((previewZoom + delta) * 10f) / 10f));
        refreshPreviewLayout();
    }

    public void resetPreviewZoom() {
        if (zoomLocked) return;
        previewZoom = 1f;
        previewPanX = 0f;
        previewPanY = 0f;
        refreshPreviewLayout();
    }

    public void adjustPreviewZoom(float multiplier) {
        if (zoomLocked || Float.isNaN(multiplier) || Float.isInfinite(multiplier) || multiplier <= 0f) return;
        previewZoom = Math.max(0.25f, Math.min(2f, previewZoom * multiplier));
        refreshPreviewLayout();
    }

    public void setPreviewFullscreen(boolean fullscreen) {
        if (previewFullscreen == fullscreen) return;
        previewFullscreen = fullscreen;
        View palette = findViewById(R.id.layout_palette);
        if (fullscreen) {
            previewPaletteVisibleBeforeFullscreen = !paletteHidden;
            if (palette != null) palette.setVisibility(View.GONE);
            if (previewTools != null) previewTools.setVisibility(View.GONE);
            if (togglePalette != null) togglePalette.setVisibility(View.GONE);
        } else {
            if (!previewPaletteVisibleBeforeFullscreen) {
                paletteHidden = true;
            }
            applyPaletteState(paletteHidden, false);
            if (previewTools != null) previewTools.setVisibility(View.VISIBLE);
            if (togglePalette != null) {
                togglePalette.setVisibility(View.VISIBLE);
                togglePalette.setEnabled(true);
                togglePalette.setClickable(true);
                togglePalette.bringToFront();
            }
        }
        refreshPreviewLayout();
    }

    private void setPaletteHidden(boolean hidden) {
        paletteHidden = hidden;
        if (getContext() != null) {
            getContext().getSharedPreferences("design_preview", Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean("palette_hidden", paletteHidden)
                    .apply();
        }
        previewPanX = 0f;
        previewPanY = 0f;
        applyPaletteState(paletteHidden, true);
        refreshPreviewLayout();
        if (previewSurface != null) {
            previewSurface.post(() -> {
                if (previewSurface.getWidth() > 0 && previewSurface.getHeight() > 0) {
                    isLayoutChanged = false;
                    updateLayoutPreview();
                }
            });
        }
    }

    private void applyPaletteState(boolean hidden, boolean animate) {
        View palette = findViewById(R.id.layout_palette);
        if (palette != null && !previewFullscreen) {
            palette.setVisibility(hidden ? View.GONE : View.VISIBLE);
        }
        if (togglePalette != null) {
            float targetRotation = hidden ? 0f : 180f;
            togglePalette.animate().cancel();
            if (animate) {
                togglePalette.animate().rotation(targetRotation).setDuration(180).start();
            } else {
                togglePalette.setRotation(targetRotation);
            }
            togglePalette.setEnabled(true);
            togglePalette.setClickable(true);
            togglePalette.bringToFront();
            togglePalette.setContentDescription(hidden ? "Show widget panel" : "Hide widget panel");
        }
    }

    public boolean isPreviewFullscreen() {
        return previewFullscreen;
    }

    private void refreshPreviewLayout() {
        isLayoutChanged = true;
        requestLayout();
        if (previewTools != null && zoomPercentView != null) {
            zoomPercentView.setText(Math.round(previewZoom * 100f) + "%");
        }
    }

    private void applyDeviceSettings(int widthDp, int heightDp, boolean frame) {
        applyDeviceSettings(widthDp, heightDp, frame, previewFrameStyle);
    }

    private void applyDeviceSettings(int widthDp, int heightDp, boolean frame, int frameStyle) {
        if (widthDp < 200 || widthDp > 2000 || heightDp < 300 || heightDp > 3000) return;
        previewWidthDp = widthDp;
        previewHeightDp = heightDp;
        previewFrameEnabled = frame;
        previewFrameStyle = DeviceFrameDrawable.clampStyle(frameStyle);
        previewPanX = 0f;
        previewPanY = 0f;
        getContext().getSharedPreferences("design_preview", Context.MODE_PRIVATE).edit()
                .putInt("width", widthDp)
                .putInt("height", heightDp)
                .putBoolean("frame", frame)
                .putInt("frame_style", previewFrameStyle)
                .apply();
        refreshPreviewLayout();
    }

    private Drawable createDeviceFrame(float density) {
        int style = DeviceFrameDrawable.clampStyle(previewFrameStyle);
        GradientDrawable frame = new GradientDrawable();
        frame.setColor(previewFrameEnabled ? 0xff111318 : ThemeUtils.getColor(getContext(), R.attr.colorSurface));
        frame.setCornerRadius(previewFrameEnabled ? DeviceFrameDrawable.radius(style, density) : 0f);
        frame.setStroke(previewFrameEnabled ? Math.max(1, Math.round(density)) : 0,
                previewFrameEnabled ? 0xff2b2d33 : Color.TRANSPARENT);
        return frame;
    }

    private void applyCanvasBackground() {
        if (previewSurface != null) {
            previewSurface.setBackground(new DottedCanvasDrawable(getContext(), previewGridEnabled, previewTheme));
        }
    }

    private void showCanvasSettings() {
        BottomSheetDialog dialog = new BottomSheetDialog(getContext());
        View content = View.inflate(getContext(), R.layout.sheet_canvas_settings, null);
        dialog.setContentView(content);
        dialog.getBehavior().setState(BottomSheetBehavior.STATE_EXPANDED);
        dialog.getBehavior().setSkipCollapsed(true);

        ChipGroup devices = content.findViewById(R.id.devices);
        Chip customDevice = content.findViewById(R.id.device_custom);
        int[][] sizes = getPreviewDeviceSizes();
        int[] deviceIds = {R.id.device_this, R.id.device_small, R.id.device_pixel, R.id.device_galaxy,
                R.id.device_foldable, R.id.device_tablet};
        int selectedDevice = -1;
        for (int i = 0; i < sizes.length; i++) {
            if (sizes[i][0] == previewWidthDp && sizes[i][1] == previewHeightDp) {
                selectedDevice = i;
                break;
            }
        }
        boolean[] showCustomSize = {true};
        if (selectedDevice >= 0) {
            devices.check(deviceIds[selectedDevice]);
        } else {
            customDevice.setText("Custom " + previewWidthDp + "×" + previewHeightDp);
            devices.check(R.id.device_custom);
        }
        devices.setOnCheckedStateChangeListener((group, checkedIds) -> {
            int checkedId = group.getCheckedChipId();
            if (checkedId == R.id.device_custom) {
                if (showCustomSize[0]) showCustomDeviceSize(previewWidthDp, previewHeightDp, customDevice);
                return;
            }
            for (int i = 0; i < deviceIds.length; i++) {
                if (checkedId == deviceIds[i]) {
                    applyDeviceSettings(sizes[i][0], sizes[i][1], previewFrameEnabled, previewFrameStyle);
                    break;
                }
            }
        });

        content.findViewById(R.id.rotate_device).setOnClickListener(v -> {
            applyDeviceSettings(previewHeightDp, previewWidthDp, previewFrameEnabled, previewFrameStyle);
            customDevice.setText("Custom " + previewWidthDp + "×" + previewHeightDp);
            showCustomSize[0] = false;
            devices.check(R.id.device_custom);
            showCustomSize[0] = true;
        });
        ChipGroup frames = content.findViewById(R.id.frames);
        int checkedFrameId = R.id.frame_none;
        if (previewFrameEnabled) {
            checkedFrameId = switch (DeviceFrameDrawable.clampStyle(previewFrameStyle)) {
                case DeviceFrameDrawable.MODERN -> findFrameChipId(content, "frame_modern", R.id.frame_classic);
                case DeviceFrameDrawable.TABLET -> findFrameChipId(content, "frame_tablet", R.id.frame_classic);
                case DeviceFrameDrawable.NOTCH -> findFrameChipId(content, "frame_notch", R.id.frame_classic);
                case DeviceFrameDrawable.ISLAND -> findFrameChipId(content, "frame_island", R.id.frame_classic);
                default -> R.id.frame_classic;
            };
        }
        frames.check(checkedFrameId);
        frames.setOnCheckedStateChangeListener((group, checkedIds) -> {
            int checkedId = group.getCheckedChipId();
            if (checkedId == R.id.frame_none) {
                applyDeviceSettings(previewWidthDp, previewHeightDp, false, previewFrameStyle);
                return;
            }
            applyDeviceSettings(previewWidthDp, previewHeightDp, true, resolveFrameStyleFromId(content, checkedId));
        });

        MaterialButtonToggleGroup themes = content.findViewById(R.id.themes);
        int[] themeIds = {R.id.theme_app, R.id.theme_light, R.id.theme_dark};
        themes.check(themeIds[Math.max(0, Math.min(themeIds.length - 1, previewTheme))]);
        themes.addOnButtonCheckedListener((group, checkedId, checked) -> {
            if (!checked) return;
            for (int i = 0; i < themeIds.length; i++) {
                if (checkedId == themeIds[i]) {
                    previewTheme = i;
                    getContext().getSharedPreferences("design_preview", Context.MODE_PRIVATE).edit()
                            .putInt("canvas_theme", previewTheme).apply();
                    applyCanvasBackground();
                    break;
                }
            }
        });

        MaterialSwitch gridSwitch = content.findViewById(R.id.dot_grid);
        gridSwitch.setChecked(previewGridEnabled);
        gridSwitch.setOnCheckedChangeListener((button, checked) -> {
            previewGridEnabled = checked;
            getContext().getSharedPreferences("design_preview", Context.MODE_PRIVATE).edit()
                    .putBoolean("grid", checked).apply();
            applyCanvasBackground();
        });
        content.findViewById(R.id.fullscreen).setOnClickListener(v -> {
            dialog.dismiss();
            if (getContext() instanceof DesignActivity activity) {
                activity.setPreviewFullscreen(!activity.isPreviewFullscreen());
            }
        });
        dialog.show();
    }

    private int findFrameChipId(View root, String name, int fallbackId) {
        int id = root.getResources().getIdentifier(name, "id", root.getContext().getPackageName());
        return id != 0 ? id : fallbackId;
    }

    private int resolveFrameStyleFromId(View root, int id) {
        if (id == findFrameChipId(root, "frame_modern", -1)) return DeviceFrameDrawable.MODERN;
        if (id == findFrameChipId(root, "frame_tablet", -1)) return DeviceFrameDrawable.TABLET;
        if (id == findFrameChipId(root, "frame_notch", -1)) return DeviceFrameDrawable.NOTCH;
        if (id == findFrameChipId(root, "frame_island", -1)) return DeviceFrameDrawable.ISLAND;
        return DeviceFrameDrawable.CLASSIC;
    }

    private int[][] getPreviewDeviceSizes() {
        float density = getResources().getDisplayMetrics().density;
        if (density <= 0f) density = 1f;
        return new int[][]{
                {Math.max(240, Math.round(getResources().getDisplayMetrics().widthPixels / density)),
                        Math.max(400, Math.round(getResources().getDisplayMetrics().heightPixels / density))},
                {360, 640}, {412, 915}, {384, 854}, {673, 841}, {800, 1280}
        };
    }

    private void showCustomDeviceSize(int currentWidth, int currentHeight, Chip customDevice) {
        LinearLayout content = new LinearLayout(getContext());
        content.setOrientation(LinearLayout.HORIZONTAL);
        int padding = ViewUtil.dpToPx(getContext(), 24);
        content.setPadding(padding, ViewUtil.dpToPx(getContext(), 8), padding, 0);
        EditText widthInput = createDimensionInput(String.valueOf(currentWidth), "Width");
        EditText heightInput = createDimensionInput(String.valueOf(currentHeight), "Height");
        content.addView(widthInput, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams heightParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        heightParams.leftMargin = ViewUtil.dpToPx(getContext(), 12);
        content.addView(heightInput, heightParams);

        androidx.appcompat.app.AlertDialog dialog = new MaterialAlertDialogBuilder(getContext())
                .setTitle("Custom device size (dp)")
                .setView(content)
                .setNegativeButton(R.string.common_word_cancel, null)
                .setPositiveButton(R.string.common_word_apply, null)
                .create();
        dialog.setOnShowListener(ignored -> dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {
                    int width;
                    int height;
                    try {
                        width = Integer.parseInt(widthInput.getText().toString().trim());
                        height = Integer.parseInt(heightInput.getText().toString().trim());
                    } catch (NumberFormatException exception) {
                        widthInput.setError("Enter a valid width");
                        heightInput.setError("Enter a valid height");
                        return;
                    }
                    if (width < 200 || width > 2000) {
                        widthInput.setError("Use 200-2000 dp");
                        return;
                    }
                    if (height < 300 || height > 3000) {
                        heightInput.setError("Use 300-3000 dp");
                        return;
                    }
                    applyDeviceSettings(width, height, previewFrameEnabled, previewFrameStyle);
                    customDevice.setText("Custom " + width + "×" + height);
                    dialog.dismiss();
                }));
        dialog.show();
    }

    private EditText createDimensionInput(String value, String hint) {
        EditText input = new EditText(getContext());
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setSingleLine(true);
        input.setHint(hint);
        input.setText(value);
        return input;
    }

    private void showPreviewZoomDialog() {
        LinearLayout content = new LinearLayout(getContext());
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(ViewUtil.dpToPx(getContext(), 24), 0, ViewUtil.dpToPx(getContext(), 24), 0);
        Slider slider = new Slider(getContext());
        slider.setValueFrom(25f);
        slider.setValueTo(200f);
        slider.setStepSize(1f);
        slider.setValue(Math.round(previewZoom * 100f));
        content.addView(slider);
        CheckBox lockCheck = new CheckBox(getContext());
        lockCheck.setText("Lock zoom level");
        lockCheck.setChecked(zoomLocked);
        content.addView(lockCheck);
        slider.setEnabled(!zoomLocked);
        lockCheck.setOnCheckedChangeListener((button, checked) -> slider.setEnabled(!checked));
        slider.addOnChangeListener((view, value, fromUser) -> {
            previewZoom = value / 100f;
            refreshPreviewLayout();
        });
        new MaterialAlertDialogBuilder(getContext())
                .setTitle("Preview zoom")
                .setView(content)
                .setPositiveButton(R.string.common_word_save, (dialog, which) -> {
                    zoomLocked = lockCheck.isChecked();
                    getContext().getSharedPreferences("design_preview", Context.MODE_PRIVATE).edit()
                            .putBoolean("zoom_locked", zoomLocked)
                            .apply();
                })
                .setNegativeButton(R.string.common_word_cancel, null)
                .show();
    }

    private void updateCanvasPan(float deltaX, float deltaY) {
        float limitX = Math.max(previewSurface.getWidth(), previewBaseWidth) * 0.75f;
        float limitY = Math.max(previewSurface.getHeight(), previewBaseHeight) * 0.75f;
        previewPanX = Math.max(-limitX, Math.min(limitX, previewPanX + deltaX));
        previewPanY = Math.max(-limitY, Math.min(limitY, previewPanY + deltaY));
        screenContainer.setX(previewBaseX + previewPanX);
        float contentLeft = previewBaseX + frameSidePx * frameScale;
        bgStatus.setX(contentLeft + previewPanX);
        toolbar.setX(bgStatus.getX());
        viewPane.setX(bgStatus.getX());
        screenContainer.setY(previewBaseY + previewPanY);
        float top = previewBaseY + frameTopPx * frameScale;
        bgStatus.setY(top + previewPanY);
        if (bgStatus.getVisibility() == View.VISIBLE) top += bgStatus.getHeight() * bgStatus.getScaleY();
        toolbar.setY(top + previewPanY);
        if (toolbar.getVisibility() == View.VISIBLE) top += toolbar.getHeight() * toolbar.getScaleY();
        viewPane.setY(top + previewPanY);
    }

    private boolean isOutsideDeviceFrame(MotionEvent event) {
        if (screenContainer == null) return true;
        int[] location = new int[2];
        screenContainer.getLocationOnScreen(location);
        float x = event.getRawX();
        float y = event.getRawY();
        return x < location[0] || x > location[0] + screenContainer.getWidth() * screenContainer.getScaleX()
                || y < location[1] || y > location[1] + screenContainer.getHeight() * screenContainer.getScaleY();
    }

    private void updateLayoutPreview() {
        if (previewSurface == null || previewSurface.getWidth() <= 0 || previewSurface.getHeight() <= 0) return;
        if (previewSurface.getVisibility() != View.VISIBLE) {
            previewSurface.setVisibility(View.VISIBLE);
        }
        View palette = findViewById(R.id.layout_palette);
        if (palette != null) {
            palette.setVisibility(!previewFullscreen && !paletteHidden ? View.VISIBLE : View.GONE);
        }
        if (previewTools != null) previewTools.setVisibility(previewFullscreen ? View.GONE : View.VISIBLE);
        if (togglePalette != null) {
            togglePalette.setVisibility(previewFullscreen ? View.GONE : View.VISIBLE);
            togglePalette.setEnabled(true);
            togglePalette.setClickable(true);
            togglePalette.bringToFront();
        }
        toolbar.setVisibility(hasToolbar ? View.VISIBLE : View.GONE);
        bgStatus.setVisibility(isFullscreen ? View.GONE : View.VISIBLE);

        viewPane.setVisibility(View.VISIBLE);
        float density = getResources().getDisplayMetrics().density;
        if (density <= 0f) density = 1f;
        int deviceWidth = Math.max(1, Math.round(previewWidthDp * density));
        int deviceHeight = Math.max(1, Math.round(previewHeightDp * density));
        int statusBarHeight = UI.getStatusBarHeight(getContext());
        int toolBarHeight = DeviceUtil.getToolbarHeight(getContext());
        int topBars = (bgStatus.getVisibility() == View.VISIBLE ? statusBarHeight : 0)
                + (toolbar.getVisibility() == View.VISIBLE ? toolBarHeight : 0);
        int availableWidth = Math.max(1, previewSurface.getWidth() - ViewUtil.dpToPx(getContext(), 32));
        int availableHeight = Math.max(1, previewSurface.getHeight() - ViewUtil.dpToPx(getContext(), 32));
        int style = DeviceFrameDrawable.clampStyle(previewFrameStyle);
        int sideBezel = previewFrameEnabled ? DeviceFrameDrawable.side(style, density) : 0;
        int topBezel = previewFrameEnabled ? DeviceFrameDrawable.top(style, density) : 0;
        int bottomBezel = previewFrameEnabled ? DeviceFrameDrawable.bottom(style, density) : 0;
        int outerWidth = deviceWidth + sideBezel * 2;
        int outerHeight = deviceHeight + topBezel + bottomBezel;
        float fitScale = Math.min(availableWidth / (float) outerWidth, availableHeight / (float) outerHeight);
        float scale = Math.max(0.25f, Math.min(2f, fitScale * previewZoom));
        int frameLeft = Math.round((previewSurface.getWidth() - outerWidth * scale) / 2f);
        int frameTop = Math.round((previewSurface.getHeight() - outerHeight * scale) / 2f);

        screenContainer.setLayoutParams(new FrameLayout.LayoutParams(outerWidth, outerHeight));
        screenContainer.setPivotX(0f);
        screenContainer.setPivotY(0f);
        screenContainer.setScaleX(scale);
        screenContainer.setScaleY(scale);
        screenContainer.setBackground(createDeviceFrame(density));
        screenContainer.setForeground(previewFrameEnabled ? new DeviceFrameDrawable(style, density) : null);
        screenContainer.setClipToOutline(previewFrameEnabled);
        screenContainer.setX(frameLeft + previewPanX);
        screenContainer.setY(frameTop + previewPanY);
        frameSidePx = sideBezel;
        frameTopPx = topBezel;
        frameBottomPx = bottomBezel;
        frameScale = scale;
        previewBaseX = frameLeft;
        previewBaseY = frameTop;
        previewBaseWidth = Math.round(outerWidth * scale);
        previewBaseHeight = Math.round(outerHeight * scale);

        int contentLeft = frameLeft + Math.round(sideBezel * scale);
        int currentY = frameTop + Math.round(topBezel * scale);
        if (bgStatus.getVisibility() == View.VISIBLE) {
            bgStatus.setLayoutParams(new FrameLayout.LayoutParams(deviceWidth, statusBarHeight));
            bgStatus.setPivotX(0f);
            bgStatus.setPivotY(0f);
            bgStatus.setScaleX(scale);
            bgStatus.setScaleY(scale);
            bgStatus.setX(contentLeft + previewPanX);
            bgStatus.setY(currentY + previewPanY);
            currentY += Math.round(statusBarHeight * scale);
        }
        if (toolbar.getVisibility() == View.VISIBLE) {
            toolbar.setLayoutParams(new FrameLayout.LayoutParams(deviceWidth, toolBarHeight));
            toolbar.setPivotX(0f);
            toolbar.setPivotY(0f);
            toolbar.setScaleX(scale);
            toolbar.setScaleY(scale);
            toolbar.setX(contentLeft + previewPanX);
            toolbar.setY(currentY + previewPanY);
            currentY += Math.round(toolBarHeight * scale);
        }
        int viewPaneHeight = Math.max(1, deviceHeight - topBars);
        viewPane.setLayoutParams(new FrameLayout.LayoutParams(deviceWidth, viewPaneHeight));
        viewPane.setPivotX(0f);
        viewPane.setPivotY(0f);
        viewPane.setScaleX(scale);
        viewPane.setScaleY(scale);
        viewPane.setX(contentLeft + previewPanX);
        viewPane.setY(currentY + previewPanY);
        isLayoutChanged = false;
    }

    private static final class DottedCanvasDrawable extends Drawable {
        private final Context context;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float density;
        private final boolean showGrid;
        private final int theme;

        private DottedCanvasDrawable(Context context, boolean showGrid, int theme) {
            this.context = context;
            this.showGrid = showGrid;
            this.theme = theme;
            density = Math.max(1f, context.getResources().getDisplayMetrics().density);
            paint.setStyle(Paint.Style.FILL);
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            boolean dark = theme == 2 || theme == 0 && ThemeUtils.isDarkThemeEnabled(context);
            int background = theme == 1 ? 0xfff4f5f7
                    : theme == 2 ? 0xff121316 : ThemeUtils.getColor(context, R.attr.colorSurface);
            int dot = dark ? 0xff3a3d44 : 0xffc3c7d0;
            canvas.drawColor(background);
            if (!showGrid) return;
            paint.setColor(dot);
            float spacing = density * 16f;
            float radius = Math.max(0.7f, density);
            for (float x = 0; x < getBounds().width(); x += spacing) {
                for (float y = 0; y < getBounds().height(); y += spacing) {
                    canvas.drawCircle(x, y, radius, paint);
                }
            }
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(android.graphics.ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.OPAQUE;
        }
    }

    public void addWidgetLayout(PaletteWidget.LayoutType layoutType, String layoutName) { View widget = paletteWidget.addLayout(layoutType, layoutName); widget.setClickable(true); widget.setOnTouchListener(this); }
    public void extraWidgetLayout(String tag, String name) { View extraWidgetLayout = paletteWidget.extraWidgetLayout(tag, name); extraWidgetLayout.setClickable(true); extraWidgetLayout.setOnTouchListener(this); }
    public void addWidget(PaletteWidget.WidgetType widgetType, String tag, String text, String resourceName) { View widget = paletteWidget.addWidget(widgetType, tag, text, resourceName); widget.setClickable(true); widget.setOnTouchListener(this); }
    public void addPreset(BuiltInWidgets.Preset preset, boolean layout) { View icon = paletteWidget.addPreset(preset, layout); icon.setClickable(true); icon.setOnTouchListener(this); }
    public void extraWidget(String tag, String title, String name) { View extraWidget = paletteWidget.extraWidget(tag, title, name); extraWidget.setClickable(true); extraWidget.setOnTouchListener(this); }
    private boolean isViewAnIconBase(View view) { return view instanceof IconBase; }
    private void addFavoriteViews(String collectionName, ArrayList<ViewBean> widgetBeans) { View favoriteView = paletteFavorite.addWidgetCollection(collectionName, widgetBeans); favoriteView.setClickable(true); favoriteView.setOnTouchListener(this); }

    private void showIncludeLayoutPicker(ViewBean bean) {
        ArrayList<String> layouts = new ArrayList<>();
        for (String xml : IncludedViews.layouts(scId)) {
            if (!xml.equals(xmlName)) layouts.add(xml.replace(".xml", ""));
        }
        if (layouts.isEmpty()) {
            SketchToast.warning(getContext(), getString(R.string.design_include_no_layouts), SketchToast.TOAST_NORMAL).show();
            return;
        }
        String[] items = layouts.toArray(new String[0]);
        new MaterialAlertDialogBuilder(getContext())
                .setTitle(R.string.design_include_choose_layout)
                .setItems(items, (dialog, which) -> {
                    ViewBean before = bean.clone();
                    InjectAttributes.set(bean, "layout", "@layout/" + items[which]);
                    ViewHistoryManager.getInstance(scId).recordChange(xmlName, before, bean.clone());
                    if (historyChangeListener != null) historyChangeListener.onCallback();
                    selectView(bean);
                })
                .setNegativeButton(R.string.common_word_cancel, null)
                .show();
    }

    private String generateWidgetId(ViewBean bean) {
        int type = bean.type;
        String typeName = !bean.isCustomWidget ? SketchwarePaths.getWidgetTypeName(type) : widgetsCreatorManager.generateCustomWidgetId(bean.convert);
        boolean typeInBounds = type >= 0 && type < countItems.length;
        int counter = (typeInBounds ? countItems[type] : 0) + 1;
        if (typeInBounds) countItems[type] = counter;
        String candidateId = typeName + counter;
        ArrayList<ViewBean> existingViews = ProjectDataManager.getProjectDataManager(scId).getViews(xmlName);
        while (true) {
            boolean isIdUsed = false;
            for (ViewBean view : existingViews) {
                if (candidateId.equals(view.id)) { isIdUsed = true; break; }
            }
            if (!isIdUsed) return candidateId;
            counter = (typeInBounds ? countItems[type] : counter) + 1;
            if (typeInBounds) countItems[type] = counter;
            candidateId = typeName + counter;
        }
    }

    private String generateWidgetId(String idPrefix) {
        ArrayList<ViewBean> existingViews = ProjectDataManager.getProjectDataManager(scId).getViews(xmlName);
        int counter = presetCounts.getOrDefault(idPrefix, 0);
        while (true) {
            counter++;
            String candidateId = idPrefix + counter;
            boolean isIdUsed = false;
            for (ViewBean view : existingViews) {
                if (candidateId.equals(view.id)) { isIdUsed = true; break; }
            }
            if (!isIdUsed) {
                presetCounts.put(idPrefix, counter);
                return candidateId;
            }
        }
    }

    public ItemView addViews(ArrayList<ViewBean> viewBeans, boolean recordHistory) {
        if (recordHistory) {
            ViewHistoryManager.getInstance(scId).recordAddMultiple(projectFileBean.getXmlName(), viewBeans);
            if (historyChangeListener != null) historyChangeListener.onCallback();
        }
        ItemView firstItemView = null;
        for (int i = 0; i < viewBeans.size(); i++) {
            ItemView created = createAndAddView(viewBeans.get(i));
            if (i == 0) firstItemView = created;
        }
        return firstItemView;
    }

    public ItemView addView(ViewBean viewBean, boolean isInHistory) {
        if (isInHistory) {
            ViewHistoryManager.getInstance(scId).recordAdd(projectFileBean.getXmlName(), viewBean);
            if (historyChangeListener != null) historyChangeListener.onCallback();
        }
        return createAndAddView(viewBean);
    }

    public void loadViews(ArrayList<ViewBean> viewBeans) {
        if (viewBeans == null || viewBeans.isEmpty()) return;
        for (ViewBean view : viewBeans) createAndAddView(view);
    }

    public void addFab(ViewBean viewBean) { viewPane.addFab(viewBean).setOnTouchListener(this); }

    public void setSelectedItem(ItemView itemView, boolean showProperties) {
        if (itemView == null) return;
        if (selectedItem != null) selectedItem.setSelection(false);
        selectedItem = itemView;
        selectedItem.setSelection(true);
        onSelectionChanged();
        if (widgetSelectedListener != null) widgetSelectedListener.onViewSelectedWithProperty(showProperties, selectedItem.getBean().id);
    }

    private boolean hitTestIconDelete(float x, float y) {
        int[] loc = new int[2];
        deleteView.getLocationOnScreen(loc);
        return x > loc[0] && x < loc[0] + deleteView.getWidth() && y > loc[1] && y < loc[1] + deleteView.getHeight();
    }

    private void updateDeleteIcon(boolean active, boolean isCustomWidget) {
        if (isDeleteActive == active) return;
        isDeleteActive = active;
        if (isDeleteActive) { setSelectedDeleteViewUi(isCustomWidget); shakeView(deleteView); }
        else { initialDeleteViewUi(); setDeleteViewIconAndTextUi(isCustomWidget); }
        if (isCustomWidget) {
            deleteIcon.setImageDrawable(AppCompatResources.getDrawable(getContext(), R.drawable.ic_mtrl_edit));
            deleteText.setText(getString(isDeleteActive ? R.string.editor_release_to_actions : R.string.editor_drag_to_actions));
        } else {
            deleteIcon.setImageDrawable(AppCompatResources.getDrawable(getContext(), R.drawable.ic_mtrl_delete));
            deleteText.setText(getString(isDeleteActive ? R.string.editor_release_to_delete : R.string.editor_drag_to_delete));
        }
    }

    private void initialDeleteViewUi() { deleteView.setCardBackgroundColor(colorSurfaceContainerHighest); }
    private void setSelectedDeleteViewUi(boolean isCustomWidget) { deleteView.setCardBackgroundColor(isCustomWidget ? colorCoolGreenContainer : colorErrorContainer); setDeleteViewIconAndTextUi(isCustomWidget); }
    private void setDeleteViewIconAndTextUi(boolean isCustomWidget) {
        int color = isCustomWidget ? colorCoolGreen : colorError;
        deleteText.setTextColor(color);
        deleteIcon.setColorFilter(color);
    }

    public void createCustomWidget(HashMap<String, Object> map) {
        View extraWidget = paletteWidget.customWidget(map);
        extraWidget.setClickable(true);
        Object position = map.get("position");
        int tagValue = (position instanceof Integer i) ? i : (position instanceof Double d) ? d.intValue() : 0;
        extraWidget.setTag(tagValue);
        extraWidget.setOnTouchListener(this);
    }

    enum PaletteGroup { BASIC, FAVORITE }

    static class PaletteGroupItem extends LinearLayout {
        private final ImageView imgGroup;

        public PaletteGroupItem(Context context) {
            super(context);
            ViewUtil.inflateLayoutInto(context, this, R.layout.palette_group_item);
            imgGroup = findViewById(R.id.img_group);
        }

        public void setPaletteGroup(PaletteGroup group) {
            imgGroup.setImageResource(group == PaletteGroup.BASIC
                    ? R.drawable.selector_palette_tab_ic_sketchware
                    : R.drawable.selector_palette_tab_ic_bookmark);
        }
    }
}
