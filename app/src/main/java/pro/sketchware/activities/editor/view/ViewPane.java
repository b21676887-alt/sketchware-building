package pro.sketchware.activities.editor.view;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.NinePatch;
import android.graphics.Point;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.NinePatchDrawable;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.Log;
import android.util.TypedValue;
import android.view.ContextThemeWrapper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewParent;
import android.widget.CalendarView;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.core.widget.CompoundButtonCompat;
import androidx.core.widget.ImageViewCompat;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.slider.Slider;
import com.google.firebase.crashlytics.FirebaseCrashlytics;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import pro.sketchware.R;
import pro.sketchware.activities.editor.view.item.ItemAdView;
import pro.sketchware.activities.editor.view.item.ItemAnalogClock;
import pro.sketchware.activities.editor.view.item.ItemAutoCompleteTextView;
import pro.sketchware.activities.editor.view.item.ItemBadgeView;
import pro.sketchware.activities.editor.view.item.ItemBottomNavigationView;
import pro.sketchware.activities.editor.view.item.ItemButton;
import pro.sketchware.activities.editor.view.item.ItemCalendarView;
import pro.sketchware.activities.editor.view.item.ItemCardView;
import pro.sketchware.activities.editor.view.item.ItemCheckBox;
import pro.sketchware.activities.editor.view.item.ItemChip;
import pro.sketchware.activities.editor.view.item.ItemCircleImageView;
import pro.sketchware.activities.editor.view.item.ItemCodeView;
import pro.sketchware.activities.editor.view.item.ItemConstraintLayout;
import pro.sketchware.activities.editor.view.item.ItemDatePicker;
import pro.sketchware.activities.editor.view.item.ItemDigitalClock;
import pro.sketchware.activities.editor.view.item.ItemEditText;
import pro.sketchware.activities.editor.view.item.ItemFloatingActionButton;
import pro.sketchware.activities.editor.view.item.ItemFrameLayout;
import pro.sketchware.activities.editor.view.item.ItemGridView;
import pro.sketchware.activities.editor.view.item.ItemHorizontalScrollView;
import pro.sketchware.activities.editor.view.item.ItemImageView;
import pro.sketchware.activities.editor.view.item.ItemInclude;
import pro.sketchware.activities.editor.view.item.ItemLinearLayout;
import pro.sketchware.activities.editor.view.item.ItemListView;
import pro.sketchware.activities.editor.view.item.ItemLottieAnimation;
import pro.sketchware.activities.editor.view.item.ItemMapView;
import pro.sketchware.activities.editor.view.item.ItemMaterialButton;
import pro.sketchware.activities.editor.view.item.ItemMaterialSlider;
import pro.sketchware.activities.editor.view.item.ItemMaterialSwitch;
import pro.sketchware.activities.editor.view.item.ItemMultiAutoCompleteTextView;
import pro.sketchware.activities.editor.view.item.ItemOTPView;
import pro.sketchware.activities.editor.view.item.ItemPatternLockView;
import pro.sketchware.activities.editor.view.item.ItemPlainView;
import pro.sketchware.activities.editor.view.item.ItemProgressBar;
import pro.sketchware.activities.editor.view.item.ItemRadioButton;
import pro.sketchware.activities.editor.view.item.ItemRatingBar;
import pro.sketchware.activities.editor.view.item.ItemRecyclerView;
import pro.sketchware.activities.editor.view.item.ItemRelativeLayout;
import pro.sketchware.activities.editor.view.item.ItemSearchView;
import pro.sketchware.activities.editor.view.item.ItemSeekBar;
import pro.sketchware.activities.editor.view.item.ItemSignInButton;
import pro.sketchware.activities.editor.view.item.ItemSpinner;
import pro.sketchware.activities.editor.view.item.ItemSwitch;
import pro.sketchware.activities.editor.view.item.ItemTabLayout;
import pro.sketchware.activities.editor.view.item.ItemTextView;
import pro.sketchware.activities.editor.view.item.ItemTimePicker;
import pro.sketchware.activities.editor.view.item.ItemVerticalScrollView;
import pro.sketchware.activities.editor.view.item.ItemVideoView;
import pro.sketchware.activities.editor.view.item.ItemViewPager;
import pro.sketchware.activities.editor.view.item.ItemWaveSideBar;
import pro.sketchware.activities.editor.view.item.ItemWebView;
import pro.sketchware.activities.editor.view.item.ItemYoutubePlayer;
import pro.sketchware.beans.ImageBean;
import pro.sketchware.beans.LayoutBean;
import pro.sketchware.beans.ProjectResourceBean;
import pro.sketchware.beans.ViewBean;
import pro.sketchware.beans.ViewBeans;
import pro.sketchware.core.project.ClassInfo;
import pro.sketchware.core.project.ProjectDataManager;
import pro.sketchware.core.project.ProjectDataStore;
import pro.sketchware.core.project.ResourceManager;
import pro.sketchware.core.project.SketchwarePaths;
import pro.sketchware.core.resources.ColorResourceResolver;
import pro.sketchware.graphics.NinePatchDecoder;
import pro.sketchware.graphics.VectorDrawableLoader;
import pro.sketchware.tools.InjectRootLayoutManager;
import pro.sketchware.util.FilePathUtil;
import pro.sketchware.util.FileUtil;
import pro.sketchware.util.IncludedViews;
import pro.sketchware.util.InjectAttributeHandler;
import pro.sketchware.util.LogUtil;
import pro.sketchware.util.ProjectFile;
import pro.sketchware.util.ProjectStrings;
import pro.sketchware.util.PropertiesUtil;
import pro.sketchware.util.SvgUtils;
import pro.sketchware.util.ThemeUtils;
import pro.sketchware.util.ViewHierarchy;
import pro.sketchware.util.ViewUtil;
import pro.sketchware.util.library.Material3LibraryManager;

public class ViewPane extends RelativeLayout {
    private static final String TAG = "ViewPane";
    private final String stringsStart = "@string/";
    private final FirebaseCrashlytics crashlytics = getFirebaseCrashlytics();
    private Context context;
    private ViewGroup rootLayout;
    private int viewIdCounter = 99;
    private ArrayList<ViewInfo> viewInfos = new ArrayList<>();
    private ViewInfo viewInfo;
    private TextView highlightedTextView;
    private ResourceManager resourcesManager;
    private String sc_id;
    private SvgUtils svgUtils;
    private ColorResourceResolver colorResourceResolver;
    private int defaultTextColor = 0;
    private int defaultHintColor = 0;
    private Material3LibraryManager material3LibraryManager;
    private HashMap<String, String> importedFontPathCache = null;
    private String importedFontPathCacheScId = null;
    private String screenXml;
    private List<String> includeChain = Collections.emptyList();

    private LayoutRelationsOverlay relationsOverlay;
    private Point dropPoint;
    private Point dropSizeDp;
    private Point dropParentSizeDp;
    private int dropGravity = -1;
    private ViewGroup dropGroup;
    private final Map<View, int[]> editorMinimums = new WeakHashMap<>();

    private enum Container {LINEAR, RELATIVE, CONSTRAINT, FRAME}

    private static final Map<String, Integer> RELATIVE_RULES = new LinkedHashMap<>();
    private static final Set<Integer> RELATIVE_BOOLEAN_RULES = new HashSet<>();

    static {
        RELATIVE_RULES.put("layout_alignParentTop", RelativeLayout.ALIGN_PARENT_TOP);
        RELATIVE_RULES.put("layout_alignParentBottom", RelativeLayout.ALIGN_PARENT_BOTTOM);
        RELATIVE_RULES.put("layout_alignParentLeft", RelativeLayout.ALIGN_PARENT_LEFT);
        RELATIVE_RULES.put("layout_alignParentRight", RelativeLayout.ALIGN_PARENT_RIGHT);
        RELATIVE_RULES.put("layout_alignParentStart", RelativeLayout.ALIGN_PARENT_START);
        RELATIVE_RULES.put("layout_alignParentEnd", RelativeLayout.ALIGN_PARENT_END);
        RELATIVE_RULES.put("layout_centerInParent", RelativeLayout.CENTER_IN_PARENT);
        RELATIVE_RULES.put("layout_centerHorizontal", RelativeLayout.CENTER_HORIZONTAL);
        RELATIVE_RULES.put("layout_centerVertical", RelativeLayout.CENTER_VERTICAL);
        RELATIVE_BOOLEAN_RULES.addAll(RELATIVE_RULES.values());
        RELATIVE_RULES.put("layout_above", RelativeLayout.ABOVE);
        RELATIVE_RULES.put("layout_below", RelativeLayout.BELOW);
        RELATIVE_RULES.put("layout_toLeftOf", RelativeLayout.LEFT_OF);
        RELATIVE_RULES.put("layout_toRightOf", RelativeLayout.RIGHT_OF);
        RELATIVE_RULES.put("layout_toStartOf", RelativeLayout.START_OF);
        RELATIVE_RULES.put("layout_toEndOf", RelativeLayout.END_OF);
        RELATIVE_RULES.put("layout_alignTop", RelativeLayout.ALIGN_TOP);
        RELATIVE_RULES.put("layout_alignBottom", RelativeLayout.ALIGN_BOTTOM);
        RELATIVE_RULES.put("layout_alignLeft", RelativeLayout.ALIGN_LEFT);
        RELATIVE_RULES.put("layout_alignRight", RelativeLayout.ALIGN_RIGHT);
        RELATIVE_RULES.put("layout_alignStart", RelativeLayout.ALIGN_START);
        RELATIVE_RULES.put("layout_alignEnd", RelativeLayout.ALIGN_END);
        RELATIVE_RULES.put("layout_alignBaseline", RelativeLayout.ALIGN_BASELINE);
    }

    public ViewPane(Context context) {
        super(context);
        addRelationsOverlay();
    }

    public ViewPane(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        addRelationsOverlay();
    }

    private void addRelationsOverlay() {
        relationsOverlay = new LayoutRelationsOverlay(getContext(), this);
        addView(relationsOverlay, new LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        getViewTreeObserver().addOnScrollChangedListener(relationsOverlay::invalidate);
    }

    public LayoutRelationsOverlay getRelationsOverlay() {
        return relationsOverlay;
    }

    public ViewGroup getRootLayout() {
        return rootLayout;
    }

    @Override
    public void onViewAdded(View child) {
        super.onViewAdded(child);
        if (relationsOverlay != null && child != relationsOverlay) {
            relationsOverlay.bringToFront();
        }
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        super.onLayout(changed, l, t, r, b);
        if (relationsOverlay != null) relationsOverlay.invalidate();
    }

    public void clearViews() {
        resetView(true);
        viewInfos = new ArrayList<>();
        if (rootLayout != null) {
            ((ScrollContainer) rootLayout).setChildScrollEnabled(true);
        }
    }

    public void setResourceManager(ResourceManager resourcesManager) {
        this.resourcesManager = resourcesManager;
        invalidateImportedFontPathCache();
    }

    private void invalidateImportedFontPathCache() {
        importedFontPathCache = null;
        importedFontPathCacheScId = sc_id;
    }

    private void initTextView() {
        highlightedTextView = new TextView(getContext());
        highlightedTextView.setBackgroundResource(R.drawable.highlight);
        highlightedTextView.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        highlightedTextView.setVisibility(GONE);
    }

    public void clearViewPane() {
        if (rootLayout != null) {
            rootLayout.removeAllViews();
        }
    }

    public void removeFabView() {
        View findViewWithTag = findViewWithTag("_fab");
        if (findViewWithTag == null) {
            return;
        }
        removeView(findViewWithTag);
    }

    public void removeView(ViewBean viewBean) {
        if (rootLayout == null || viewBean == null || viewBean.id == null) return;
        View view = rootLayout.findViewWithTag(viewBean.id);
        if (view == null || view == rootLayout || !(view.getParent() instanceof ViewGroup parent)) return;
        parent.removeView(view);
        if (parent instanceof ScrollContainer container) {
            container.reindexChildren();
        }
        refreshPositionRules(parent);
        if (relationsOverlay != null) relationsOverlay.invalidate();
    }

    private ViewGroup findContainer(String id) {
        if (rootLayout == null || id == null) return null;
        View view = "root".equals(id) ? rootLayout : rootLayout.findViewWithTag(id);
        return view instanceof ViewGroup group ? group : null;
    }

    private static boolean containsOrIs(View view, View group) {
        for (View current = group; current != null; ) {
            if (current == view) return true;
            ViewParent parent = current.getParent();
            current = parent instanceof View parentView ? parentView : null;
        }
        return false;
    }

    public ItemView updateView(ViewBean viewBean) {
        View findViewWithTag;
        String preId = viewBean.preId;
        if (preId != null && !preId.isEmpty() && !preId.equals(viewBean.id)) {
            View preView = rootLayout.findViewWithTag(preId);
            if (preView != null) preView.setTag(viewBean.id);
            viewBean.preId = "";
        }
        if (viewBean.id != null && !viewBean.id.isEmpty() && viewBean.id.charAt(0) == '_') {
            findViewWithTag = findViewWithTag(viewBean.id);
        } else {
            findViewWithTag = rootLayout.findViewWithTag(viewBean.id);
        }
        if (!(findViewWithTag instanceof ItemView)) {
            Log.w(TAG, "No view for widget " + viewBean.id);
            return null;
        }
        updateItemView(findViewWithTag, viewBean);
        return (ItemView) findViewWithTag;
    }

    public ItemView moveView(ViewBean viewBean) {
        View findViewWithTag = (viewBean.id != null && !viewBean.id.isEmpty() && viewBean.id.charAt(0) == '_')
                ? findViewWithTag(viewBean.id)
                : (rootLayout == null ? null : rootLayout.findViewWithTag(viewBean.id));
        if (!(findViewWithTag instanceof ItemView)) {
            Log.w(TAG, "No view for moved widget " + viewBean.id);
            clearMoveState(viewBean);
            return null;
        }
        String preParent = viewBean.preParent;
        boolean parentChanged = preParent != null && !preParent.isEmpty() && !viewBean.parent.equals(preParent);
        ViewParent current = findViewWithTag.getParent();
        boolean wrongParent = current != findContainer(viewBean.parent);
        if (findViewWithTag != rootLayout && (parentChanged || wrongParent || viewBean.index != viewBean.preIndex)) {
            if (current instanceof ViewGroup oldParent) {
                oldParent.removeView(findViewWithTag);
                if (oldParent instanceof ScrollContainer container) container.reindexChildren();
                refreshPositionRules(oldParent);
            }
            addViewAndUpdateIndex(findViewWithTag);
        }
        clearMoveState(viewBean);
        findViewWithTag.setVisibility(VISIBLE);
        if (findViewWithTag != rootLayout) updateItemView(findViewWithTag, viewBean);
        return (ItemView) findViewWithTag;
    }

    private static void clearMoveState(ViewBean viewBean) {
        viewBean.preId = "";
        viewBean.preIndex = -1;
        viewBean.preParent = "";
        viewBean.preParentType = -1;
    }

    public void initialize(String sc_id, boolean isPreviewMode) {
        this.sc_id = sc_id;
        if (importedFontPathCacheScId == null || !importedFontPathCacheScId.equals(sc_id)) {
            invalidateImportedFontPathCache();
        }
        material3LibraryManager = new Material3LibraryManager(getContext(), sc_id);
        colorResourceResolver = new ColorResourceResolver(sc_id);
        int viewEditorThemeOverlay = material3LibraryManager.getViewEditorThemeOverlay();
        context = new ContextThemeWrapper(getContext(), viewEditorThemeOverlay);
        svgUtils = new SvgUtils(context);
        svgUtils.initImageLoader();
        if (viewEditorThemeOverlay == R.style.ThemeOverlay_SketchwarePro_ViewEditor) {
            setBackgroundColor(Color.WHITE);
        } else if (isPreviewMode) {
            setBackgroundColor(ThemeUtils.getColor(context, R.attr.colorSurface));
        } else {
            setBackground(AppCompatResources.getDrawable(context, R.drawable.bg_view_pane));
        }
        initTextView();
    }

    public void addRootLayout(ViewBean viewBean) {
        viewInfo = null;
        if (rootLayout != null) {
            if (rootLayout instanceof ItemLinearLayout linearLayout) {
                addDroppableForLinearLayout(viewBean, linearLayout);
            } else if (rootLayout instanceof ItemHorizontalScrollView || rootLayout instanceof ItemVerticalScrollView) {
                addDroppableForScrollableContainer(viewBean, rootLayout);
            } else {
                addDroppableForViewGroup(viewBean, rootLayout);
            }
            ((ScrollContainer) rootLayout).setChildScrollEnabled(false);
        }
    }

    private int calculateViewDepth(View view) {
        View currentView = view;
        int depth = 0;
        while (currentView != null && currentView != rootLayout) {
            depth++;
            currentView = (View) currentView.getParent();
        }
        return depth * 2;
    }

    public View createItemView(ViewBean viewBean) {
        View item = switch (viewBean.type) {
            case ViewBean.VIEW_TYPE_LAYOUT_LINEAR,
                 ViewBeans.VIEW_TYPE_LAYOUT_COLLAPSINGTOOLBARLAYOUT,
                 ViewBeans.VIEW_TYPE_LAYOUT_TEXTINPUTLAYOUT,
                 ViewBeans.VIEW_TYPE_LAYOUT_SWIPEREFRESHLAYOUT,
                 ViewBeans.VIEW_TYPE_LAYOUT_RADIOGROUP -> new ItemLinearLayout(context);
            case ViewBean.VIEW_TYPE_LAYOUT_RELATIVE -> new ItemRelativeLayout(context);
            case ViewBeans.VIEW_TYPE_LAYOUT_CARDVIEW -> new ItemCardView(context);
            case ViewBean.VIEW_TYPE_LAYOUT_HSCROLLVIEW -> new ItemHorizontalScrollView(context);
            case ViewBean.VIEW_TYPE_WIDGET_BUTTON -> new ItemButton(context);
            case ViewBean.VIEW_TYPE_WIDGET_TEXTVIEW -> new ItemTextView(context);
            case ViewBean.VIEW_TYPE_WIDGET_EDITTEXT -> new ItemEditText(context);
            case ViewBean.VIEW_TYPE_WIDGET_IMAGEVIEW -> new ItemImageView(context);
            case ViewBean.VIEW_TYPE_WIDGET_WEBVIEW -> new ItemWebView(context);
            case ViewBean.VIEW_TYPE_WIDGET_PROGRESSBAR -> new ItemProgressBar(context);
            case ViewBean.VIEW_TYPE_WIDGET_LISTVIEW -> new ItemListView(context);
            case ViewBean.VIEW_TYPE_WIDGET_SPINNER -> new ItemSpinner(context);
            case ViewBean.VIEW_TYPE_WIDGET_CHECKBOX -> new ItemCheckBox(context);
            case ViewBean.VIEW_TYPE_LAYOUT_VSCROLLVIEW -> new ItemVerticalScrollView(context);
            case ViewBean.VIEW_TYPE_WIDGET_SWITCH -> new ItemSwitch(context);
            case ViewBean.VIEW_TYPE_WIDGET_SEEKBAR -> new ItemSeekBar(context);
            case ViewBean.VIEW_TYPE_WIDGET_CALENDARVIEW -> new ItemCalendarView(context);
            case ViewBean.VIEW_TYPE_WIDGET_ADVIEW -> new ItemAdView(context);
            case ViewBean.VIEW_TYPE_WIDGET_MAPVIEW -> new ItemMapView(context);
            case ViewBeans.VIEW_TYPE_WIDGET_RADIOBUTTON -> new ItemRadioButton(context);
            case ViewBeans.VIEW_TYPE_WIDGET_RATINGBAR -> new ItemRatingBar(context);
            case ViewBeans.VIEW_TYPE_WIDGET_VIDEOVIEW -> new ItemVideoView(context);
            case ViewBeans.VIEW_TYPE_WIDGET_SEARCHVIEW -> new ItemSearchView(context);
            case ViewBeans.VIEW_TYPE_WIDGET_AUTOCOMPLETETEXTVIEW -> new ItemAutoCompleteTextView(context);
            case ViewBeans.VIEW_TYPE_WIDGET_MULTIAUTOCOMPLETETEXTVIEW -> new ItemMultiAutoCompleteTextView(context);
            case ViewBeans.VIEW_TYPE_WIDGET_GRIDVIEW -> new ItemGridView(context);
            case ViewBeans.VIEW_TYPE_WIDGET_ANALOGCLOCK -> new ItemAnalogClock(context);
            case ViewBeans.VIEW_TYPE_WIDGET_DATEPICKER -> new ItemDatePicker(context);
            case ViewBeans.VIEW_TYPE_WIDGET_TIMEPICKER -> new ItemTimePicker(context);
            case ViewBeans.VIEW_TYPE_WIDGET_DIGITALCLOCK -> new ItemDigitalClock(context);
            case ViewBeans.VIEW_TYPE_LAYOUT_TABLAYOUT -> new ItemTabLayout(context);
            case ViewBeans.VIEW_TYPE_LAYOUT_VIEWPAGER -> new ItemViewPager(context);
            case ViewBeans.VIEW_TYPE_LAYOUT_BOTTOMNAVIGATIONVIEW -> new ItemBottomNavigationView(context);
            case ViewBeans.VIEW_TYPE_WIDGET_BADGEVIEW -> new ItemBadgeView(context);
            case ViewBeans.VIEW_TYPE_WIDGET_PATTERNLOCKVIEW -> new ItemPatternLockView(context);
            case ViewBeans.VIEW_TYPE_WIDGET_WAVESIDEBAR -> new ItemWaveSideBar(context);
            case ViewBeans.VIEW_TYPE_WIDGET_MATERIALBUTTON -> new ItemMaterialButton(context);
            case ViewBeans.VIEW_TYPE_WIDGET_EXTENDEDfab -> new ItemMaterialButton(context);
            case ViewBeans.VIEW_TYPE_WIDGET_CHIP -> material3LibraryManager.isMaterial3Enabled()
                    ? new ItemChip(context) : new ItemCheckBox(context);
            case ViewBeans.VIEW_TYPE_WIDGET_CHIPGROUP -> new ItemLinearLayout(context);
            case ViewBeans.VIEW_TYPE_WIDGET_MATERIALSWITCH -> material3LibraryManager.isMaterial3Enabled()
                    ? new ItemMaterialSwitch(context) : new ItemSwitch(context);
            case ViewBeans.VIEW_TYPE_WIDGET_MATERIALTEXTVIEW -> new ItemTextView(context);
            case ViewBeans.VIEW_TYPE_WIDGET_SHAPEABLEIMAGEVIEW -> new ItemImageView(context);
            case ViewBeans.VIEW_TYPE_WIDGET_SLIDER -> new ItemMaterialSlider(context);
            case ViewBeans.VIEW_TYPE_WIDGET_LINEARPROGRESSINDICATOR,
                 ViewBeans.VIEW_TYPE_WIDGET_CIRCULARPROGRESSINDICATOR -> new ItemProgressBar(context);
            case ViewBeans.VIEW_TYPE_WIDGET_SIGNINBUTTON -> new ItemSignInButton(context);
            case ViewBeans.VIEW_TYPE_WIDGET_CIRCLEIMAGEVIEW -> new ItemCircleImageView(context);
            case ViewBeans.VIEW_TYPE_WIDGET_LOTTIEANIMATIONVIEW -> new ItemLottieAnimation(context);
            case ViewBeans.VIEW_TYPE_WIDGET_YOUTUBEPLAYERVIEW -> new ItemYoutubePlayer(context);
            case ViewBeans.VIEW_TYPE_WIDGET_OTPVIEW -> new ItemOTPView(context);
            case ViewBeans.VIEW_TYPE_WIDGET_CODEVIEW -> new ItemCodeView(context);
            case ViewBeans.VIEW_TYPE_WIDGET_RECYCLERVIEW -> new ItemRecyclerView(context);
            case ViewBeans.VIEW_TYPE_LAYOUT_CONSTRAINTLAYOUT -> new ItemConstraintLayout(context);
            case ViewBeans.VIEW_TYPE_LAYOUT_FRAMELAYOUT -> new ItemFrameLayout(context);
            case ViewBeans.VIEW_TYPE_LAYOUT_INCLUDE -> new ItemInclude(context);
            case ViewBeans.VIEW_TYPE_WIDGET_VIEW -> new ItemPlainView(context);
            default -> getUnknownItemView(viewBean);
        };
        item.setId(++viewIdCounter);
        item.setTag(viewBean.id);
        ((ItemView) item).setBean(viewBean);
        updateItemView(item, viewBean);
        return item;
    }

    private void updateIncludePreview(ItemInclude include, ViewBean viewBean) {
        String layout = IncludedViews.includedLayout(viewBean);
        if (layout.equals(include.getPreviewLayout())) return;
        if (layout.isEmpty() || sc_id == null || resourcesManager == null) {
            include.setPreview(null, layout, null);
            return;
        }
        String xml = layout + ".xml";
        if (xml.equals(screenXml) || includeChain.contains(xml)) {
            include.setPreview(null, layout, "@layout/" + layout + " includes itself");
        } else if (!IncludedViews.layouts(sc_id).contains(xml)) {
            include.setPreview(null, layout, "@layout/" + layout + " doesn't exist");
        } else {
            include.setPreview(buildIncludedLayout(xml), layout, null);
        }
    }

    private View buildIncludedLayout(String xml) {
        ViewPane pane = new ViewPane(getContext());
        pane.sc_id = sc_id;
        pane.context = context;
        pane.svgUtils = svgUtils;
        pane.colorResourceResolver = colorResourceResolver;
        pane.material3LibraryManager = material3LibraryManager;
        pane.resourcesManager = resourcesManager;
        List<String> chain = new ArrayList<>(includeChain);
        if (screenXml != null) chain.add(screenXml);
        pane.includeChain = chain;
        pane.updateRootLayout(sc_id, xml);
        ProjectDataStore dataStore = ProjectDataManager.getProjectDataManager(sc_id);
        for (ViewBean bean : ViewHierarchy.sorted(dataStore.getViews(xml))) {
            pane.addViewAndUpdateIndex(pane.createItemView(bean.clone()));
        }
        View root = pane.getRootLayout();
        pane.removeView(root);
        return root;
    }

    private View getUnknownItemView(ViewBean bean) {
        LogUtil.w(TAG, "Unknown widget type " + bean.type + " for view '" + bean.id + "'; showing as LinearLayout placeholder");
        return new ItemLinearLayout(context);
    }

    public void updateRootLayout(String sc_id, String fileName) {
        screenXml = fileName;
        InjectRootLayoutManager manager = new InjectRootLayoutManager(sc_id);
        var currentBean = manager.toBean(fileName);
        View rootView = createItemView(currentBean);
        if (rootView instanceof ItemView sy) {
            sy.setFixed(true);
        }
        if (rootLayout != null) {
            removeView(rootLayout);
        } else {
            rootLayout = (ViewGroup) rootView;
        }
        if (rootLayout instanceof ItemView sy && !currentBean.isEqual(sy.getBean())) {
            rootLayout = (ViewGroup) rootView;
        }
        addView(rootLayout);
    }

    private void updateItemView(View view, ViewBean viewBean) {
        if (viewBean.image == null) viewBean.image = new ImageBean();
        if (viewBean.image.resName == null || viewBean.image.resName.isEmpty()) viewBean.image.resName = "default_image";
        if (view instanceof ItemInclude include) updateIncludePreview(include, viewBean);
        var injectHandler = new InjectAttributeHandler(viewBean);
        if (viewBean.id != null && !viewBean.id.isEmpty() && viewBean.id.charAt(0) == '_') {
            LayoutParams layoutParams = new LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            layoutParams.leftMargin = (int) ViewUtil.dpToPx(getContext(), (float) viewBean.layout.marginLeft);
            layoutParams.topMargin = (int) ViewUtil.dpToPx(getContext(), (float) viewBean.layout.marginTop);
            layoutParams.rightMargin = (int) ViewUtil.dpToPx(getContext(), (float) viewBean.layout.marginRight);
            layoutParams.bottomMargin = (int) ViewUtil.dpToPx(getContext(), (float) viewBean.layout.marginBottom);
            int layoutGravity = viewBean.layout.layoutGravity;
            if ((layoutGravity & Gravity.LEFT) == Gravity.LEFT) layoutParams.addRule(RelativeLayout.ALIGN_PARENT_LEFT);
            if ((layoutGravity & Gravity.TOP) == Gravity.TOP) layoutParams.addRule(RelativeLayout.ALIGN_PARENT_TOP);
            if ((layoutGravity & Gravity.RIGHT) == Gravity.RIGHT) layoutParams.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
            if ((layoutGravity & Gravity.BOTTOM) == Gravity.BOTTOM) layoutParams.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
            if ((layoutGravity & Gravity.CENTER_HORIZONTAL) == Gravity.CENTER_HORIZONTAL) layoutParams.addRule(RelativeLayout.CENTER_HORIZONTAL);
            if ((layoutGravity & Gravity.CENTER_VERTICAL) == Gravity.CENTER_VERTICAL) layoutParams.addRule(RelativeLayout.CENTER_VERTICAL);
            if ((layoutGravity & Gravity.CENTER) == Gravity.CENTER) layoutParams.addRule(RelativeLayout.CENTER_IN_PARENT);
            view.setLayoutParams(layoutParams);
            if (viewBean.getClassInfo().isExactType("FloatingActionButton") && !TextUtils.isEmpty(viewBean.image.resName)) {
                try {
                    FloatingActionButton fab = (FloatingActionButton) view;
                    if (resourcesManager.getImageResType(viewBean.image.resName) == ProjectResourceBean.PROJECT_RES_TYPE_RESOURCE) {
                        int resourceId = getContext().getResources().getIdentifier(viewBean.image.resName, "drawable", getContext().getPackageName());
                        if (resourceId != 0) fab.setImageResource(resourceId);
                    } else if ("default_image".equals(viewBean.image.resName)) {
                        fab.setImageResource(R.drawable.default_image);
                    } else {
                        String imagePath = resourcesManager.getImagePath(viewBean.image.resName);
                        if (imagePath == null) return;
                        File imageFile = new File(imagePath);
                        if (imageFile.exists()) {
                            int scaleFactor = Math.round(getResources().getDisplayMetrics().density / 2.0f);
                            if (imagePath.endsWith(".xml")) {
                                FilePathUtil fpu = new FilePathUtil();
                                svgUtils.loadScaledSvgIntoImageView(new AppCompatImageView(getContext()) {
                                    @Override
                                    public void setImageBitmap(Bitmap bitmap) {
                                        fab.setImageBitmap(bitmap);
                                    }
                                }, fpu.getSvgFullPath(sc_id, viewBean.image.resName), scaleFactor);
                            } else {
                                Bitmap bitmap = FileUtil.decodeSampleBitmapFromPath(imagePath, 256, 256);
                                if (bitmap != null) fab.setImageBitmap(bitmap);
                            }
                        } else {
                            VectorDrawableLoader vectorDrawableLoader = new VectorDrawableLoader();
                            ImageView tempImageView = new AppCompatImageView(getContext()) {
                                @Override
                                public void setImageDrawable(Drawable drawable) {
                                    fab.setImageDrawable(drawable);
                                }
                            };
                            vectorDrawableLoader.setImageVectorFromFile(tempImageView, vectorDrawableLoader.getVectorFullPath(sc_id, viewBean.image.resName), sc_id);
                        }
                    }
                } catch (Exception exception) {
                    if (crashlytics != null) crashlytics.recordException(exception);
                }
            }
            view.setRotation(viewBean.image.rotate);
            view.setAlpha(viewBean.alpha);
            view.setTranslationX(ViewUtil.dpToPx(getContext(), viewBean.translationX));
            view.setTranslationY(ViewUtil.dpToPx(getContext(), viewBean.translationY));
            view.setScaleX(viewBean.scaleX);
            view.setScaleY(viewBean.scaleY);
            applyElevation(view, resolvePreviewElevation(injectHandler, viewBean.layout.elevation));
            view.setVisibility(View.VISIBLE);
            return;
        }
        ViewGroup container = view == rootLayout ? null : parentContainerOf(view, viewBean);
        Container containerKind = updateLayout(view, viewBean, container);
        view.setRotation(viewBean.image.rotate);
        view.setAlpha(viewBean.alpha);
        view.setTranslationX(ViewUtil.dpToPx(getContext(), viewBean.translationX));
        view.setTranslationY(ViewUtil.dpToPx(getContext(), viewBean.translationY));
        view.setScaleX(viewBean.scaleX);
        view.setScaleY(viewBean.scaleY);
        String backgroundResource = viewBean.layout.backgroundResource;
        if (backgroundResource != null) {
            try {
                if (resourcesManager.getImageResType(backgroundResource) == ProjectResourceBean.PROJECT_RES_TYPE_RESOURCE) {
                    int bgResId = getContext().getResources().getIdentifier(backgroundResource, "drawable", getContext().getPackageName());
                    if (bgResId != 0) view.setBackgroundResource(bgResId);
                } else {
                    String backgroundRes = resourcesManager.getImagePath(backgroundResource);
                    if (backgroundRes != null && new File(backgroundRes).exists()) {
                        if (backgroundRes.endsWith(".9.png")) {
                            Bitmap decodedBitmap = NinePatchDecoder.decodeFile(backgroundRes);
                            if (decodedBitmap != null) {
                                byte[] ninePatchChunk = decodedBitmap.getNinePatchChunk();
                                view.setBackground(NinePatch.isNinePatchChunk(ninePatchChunk)
                                        ? new NinePatchDrawable(getResources(), decodedBitmap, ninePatchChunk, new Rect(), null)
                                        : new BitmapDrawable(getResources(), backgroundRes));
                            }
                        } else {
                            Bitmap bgBitmap = FileUtil.decodeSampleBitmapFromPath(backgroundRes, 512, 512);
                            if (bgBitmap != null) view.setBackground(new BitmapDrawable(getResources(), bgBitmap));
                        }
                    }
                }
            } catch (Exception e) {
                Log.e(TAG, e.getMessage(), e);
            }
        }
        ClassInfo classInfo = viewBean.getClassInfo();
        if (classInfo.matchesType("LinearLayout")) {
            LinearLayout linearLayout = (LinearLayout) view;
            linearLayout.setOrientation(viewBean.layout.orientation);
            linearLayout.setWeightSum(viewBean.layout.weightSum);
            if (view instanceof ItemLinearLayout) {
                ((ItemLinearLayout) view).setLayoutGravity(viewBean.layout.gravity);
            }
        }
        if (container instanceof ItemRelativeLayout && containerKind == Container.RELATIVE) {
            refreshPositionRules(container);
        } else if (container instanceof ItemConstraintLayout && containerKind == Container.CONSTRAINT) {
            updateConstraints(view, viewBean, container);
        } else if (viewBean.parentType == ViewBean.VIEW_TYPE_LAYOUT_RELATIVE) {
            updateRelative(view, injectHandler);
        }
        if (classInfo.matchesType("TextView")) {
            TextView textView = (TextView) view;
            updateTextView(textView, viewBean);
            if (!classInfo.isExactType("Button") && !classInfo.isExactType("Switch")) {
                textView.setGravity(viewBean.layout.gravity);
            } else {
                int gravity = viewBean.layout.gravity;
                textView.setGravity(gravity == LayoutBean.GRAVITY_NONE ? Gravity.CENTER : gravity);
            }
        }
        if (classInfo.matchesType("EditText")) {
            updateEditText((EditText) view, viewBean);
        }
        if (classInfo.matchesType("ImageView")) {
            String imgResName = viewBean.image.resName;
            if (TextUtils.isEmpty(imgResName) || "NONE".equalsIgnoreCase(imgResName)) {
                ((ImageView) view).setImageResource(R.drawable.default_image);
            } else if (resourcesManager.getImageResType(imgResName) == ProjectResourceBean.PROJECT_RES_TYPE_RESOURCE) {
                int imgResId = getContext().getResources().getIdentifier(imgResName, "drawable", getContext().getPackageName());
                if (imgResId != 0) ((ImageView) view).setImageResource(imgResId);
            } else if ("default_image".equals(imgResName)) {
                ((ImageView) view).setImageResource(R.drawable.default_image);
            } else {
                try {
                    String imagelocation = resourcesManager.getImagePath(imgResName);
                    if (imagelocation != null) {
                        File file = new File(imagelocation);
                        if (file.exists() && file.length() > 0) {
                            int imageScale = Math.round(getResources().getDisplayMetrics().density / 2.0f);
                            if (imagelocation.endsWith(".xml")) {
                                FilePathUtil fpu = new FilePathUtil();
                                svgUtils.loadScaledSvgIntoImageView((ImageView) view, fpu.getSvgFullPath(sc_id, imgResName), imageScale);
                            } else {
                                Bitmap imageBitmap = FileUtil.decodeSampleBitmapFromPath(imagelocation, 512, 512);
                                if (imageBitmap != null) ((ImageView) view).setImageBitmap(imageBitmap);
                            }
                        } else {
                            VectorDrawableLoader vectorDrawableLoader = new VectorDrawableLoader();
                            vectorDrawableLoader.setImageVectorFromFile((ImageView) view, vectorDrawableLoader.getVectorFullPath(sc_id, imgResName), sc_id);
                        }
                    }
                } catch (Exception vectorException) {
                    if (crashlytics != null) crashlytics.recordException(vectorException);
                    FileUtil.deleteFile(new VectorDrawableLoader().getVectorFullPath(sc_id, imgResName));
                    viewBean.image.resName = "default_image";
                    ((ImageView) view).setImageResource(R.drawable.default_image);
                }
            }
            if (classInfo.isExactType("CircleImageView")) {
                updateCircleImageView((ItemCircleImageView) view, injectHandler);
            } else {
                String scaleTypeName = TextUtils.isEmpty(viewBean.image.scaleType) ? ImageBean.SCALE_TYPE_CENTER : viewBean.image.scaleType;
                try {
                    ((ImageView) view).setScaleType(ImageView.ScaleType.valueOf(scaleTypeName));
                } catch (IllegalArgumentException ignored) {
                    ((ImageView) view).setScaleType(ImageView.ScaleType.CENTER);
                }
            }
        }
        if (classInfo.matchesType("CompoundButton")) {
            ((CompoundButton) view).setChecked(viewBean.checked != 0);
        }
        if (classInfo.isExactType("SeekBar")) {
            SeekBar seekBar = (SeekBar) view;
            seekBar.setProgress(viewBean.progress);
            seekBar.setMax(viewBean.max);
        }
        if (view instanceof Slider slider) {
            slider.setValueFrom(0f);
            slider.setValueTo(Math.max(1, viewBean.max));
            slider.setValue(Math.max(0, Math.min(slider.getValueTo(), viewBean.progress)));
        }
        if (view instanceof ItemProgressBar progressView) {
            progressView.setProgressBarStyle(viewBean.progressStyle);
        }
        if (classInfo.isExactType("CalendarView")) {
            ((CalendarView) view).setFirstDayOfWeek(viewBean.firstDayOfWeek);
        }
        if (classInfo.isExactType("AdView")) {
            ((ItemAdView) view).setAdSize(viewBean.adSize);
        }
        if (view instanceof ItemCardView cardView) {
            cardView.setContentPadding(viewBean.layout.paddingLeft, viewBean.layout.paddingTop, viewBean.layout.paddingRight, viewBean.layout.paddingBottom);
            updateCardView(cardView, injectHandler);
        }
        if (classInfo.isExactType("TabLayout")) {
            updateTabLayout((ItemTabLayout) view, injectHandler);
        }
        if (view instanceof ItemMaterialButton materialButton) {
            updateMaterialButton(materialButton, injectHandler);
        }
        if (classInfo.isExactType("SignInButton")) {
            ItemSignInButton button = (ItemSignInButton) view;
            boolean hasButtonSize = false;
            boolean hasColorScheme = false;
            for (String line : viewBean.inject.split("\n")) {
                if (line.contains("buttonSize")) {
                    String buttonSize = extractAttrValue(line, "app:buttonSize");
                    if (!buttonSize.startsWith("@")) {
                        hasButtonSize = true;
                        switch (buttonSize) {
                            case "icon_only" -> button.setSize(ItemSignInButton.ButtonSize.ICON_ONLY);
                            case "wide" -> button.setSize(ItemSignInButton.ButtonSize.WIDE);
                            default -> button.setSize(ItemSignInButton.ButtonSize.STANDARD);
                        }
                    }
                }
                if (line.contains("colorScheme")) {
                    String colorScheme = extractAttrValue(line, "app:colorScheme");
                    if (!colorScheme.startsWith("@")) {
                        hasColorScheme = true;
                        switch (colorScheme) {
                            case "dark" -> button.setColorScheme(ItemSignInButton.ColorScheme.DARK);
                            default -> button.setColorScheme(ItemSignInButton.ColorScheme.LIGHT);
                        }
                    }
                }
            }
            if (!hasButtonSize) button.setSize(ItemSignInButton.ButtonSize.STANDARD);
            if (!hasColorScheme) button.setColorScheme(ItemSignInButton.ColorScheme.LIGHT);
        }
        if (!(view instanceof ItemCardView)) {
            applyElevation(view, resolvePreviewElevation(injectHandler, viewBean.layout.elevation));
        }
        applyInjectedAttributes(view, viewBean);
        view.setVisibility(VISIBLE);
        if (relationsOverlay != null) relationsOverlay.invalidate();
        if (view instanceof EditorListItem listItem) {
            String listitem = injectHandler.getAttributeValueOf("listitem");
            String itemCount = injectHandler.getAttributeValueOf("itemCount");
            if (!TextUtils.isEmpty(listitem)) listItem.setListItem(android.R.layout.simple_list_item_1);
            if (!TextUtils.isEmpty(itemCount) && TextUtils.isEmpty(listitem)) {
                try {
                    listItem.setItemCount(Integer.parseInt(itemCount));
                } catch (NumberFormatException exception) {
                    if (crashlytics != null) crashlytics.recordException(exception);
                }
            }
        }
    }

    private void applyInjectedAttributes(View view, ViewBean viewBean) {
        Map<String, String> attrs = pro.sketchware.util.InjectAttributes.parse(viewBean.inject);
        String visibility = attrs.get("android:visibility");
        if ("gone".equals(visibility) || "invisible".equals(visibility)) {
            view.setAlpha(viewBean.alpha * 0.35f);
        }
        int[] editorMinimum = editorMinimums.computeIfAbsent(view, v -> new int[]{v.getMinimumWidth(), v.getMinimumHeight()});
        view.setMinimumWidth(dimenToPx(attrs.get("android:minWidth"), editorMinimum[0]));
        view.setMinimumHeight(dimenToPx(attrs.get("android:minHeight"), editorMinimum[1]));
        Integer backgroundTint = resolveAttrColor(attrs.get("android:backgroundTint"));
        ViewCompat.setBackgroundTintList(view, backgroundTint == null ? null : ColorStateList.valueOf(backgroundTint));

        if (view instanceof TextView textView) {
            String family = attrs.get("android:fontFamily");
            if (family != null && !family.startsWith("@")) {
                textView.setTypeface(Typeface.create(family, viewBean.text.textType));
            }
            String allCaps = attrs.get("android:textAllCaps");
            if (allCaps != null) textView.setAllCaps(Boolean.parseBoolean(allCaps));
            Integer maxLines = parseInt(attrs.get("android:maxLines"));
            if (maxLines != null && maxLines > 0) textView.setMaxLines(maxLines);
            Integer minLines = parseInt(attrs.get("android:minLines"));
            if (minLines != null && minLines > 0) textView.setMinLines(minLines);
            String ellipsize = attrs.get("android:ellipsize");
            textView.setEllipsize(switch (ellipsize == null ? "" : ellipsize) {
                case "start" -> TextUtils.TruncateAt.START;
                case "middle" -> TextUtils.TruncateAt.MIDDLE;
                case "end" -> TextUtils.TruncateAt.END;
                case "marquee" -> TextUtils.TruncateAt.MARQUEE;
                default -> null;
            });
            textView.setTextAlignment(switch (attrs.getOrDefault("android:textAlignment", "")) {
                case "inherit" -> View.TEXT_ALIGNMENT_INHERIT;
                case "textStart" -> View.TEXT_ALIGNMENT_TEXT_START;
                case "textEnd" -> View.TEXT_ALIGNMENT_TEXT_END;
                case "center" -> View.TEXT_ALIGNMENT_CENTER;
                case "viewStart" -> View.TEXT_ALIGNMENT_VIEW_START;
                case "viewEnd" -> View.TEXT_ALIGNMENT_VIEW_END;
                default -> View.TEXT_ALIGNMENT_GRAVITY;
            });
            Float letterSpacing = parseFloat(attrs.get("android:letterSpacing"));
            textView.setLetterSpacing(letterSpacing == null ? 0f : letterSpacing);
            Float multiplier = parseFloat(attrs.get("android:lineSpacingMultiplier"));
            textView.setLineSpacing(dimenToPx(attrs.get("android:lineSpacingExtra"), 0), multiplier == null ? 1f : multiplier);
            String includeFontPadding = attrs.get("android:includeFontPadding");
            textView.setIncludeFontPadding(includeFontPadding == null || Boolean.parseBoolean(includeFontPadding));
            int maxWidth = dimenToPx(attrs.get("android:maxWidth"), -1);
            textView.setMaxWidth(maxWidth < 0 ? Integer.MAX_VALUE : maxWidth);
            int maxHeight = dimenToPx(attrs.get("android:maxHeight"), -1);
            textView.setMaxHeight(maxHeight < 0 ? Integer.MAX_VALUE : maxHeight);
            textView.setCompoundDrawablePadding(dimenToPx(attrs.get("android:drawablePadding"), 0));
        }
        if (view instanceof ImageView imageView) {
            Integer tint = resolveAttrColor(attrs.get("android:tint"));
            ImageViewCompat.setImageTintList(imageView, tint == null ? null : ColorStateList.valueOf(tint));
            imageView.setAdjustViewBounds(Boolean.parseBoolean(attrs.get("android:adjustViewBounds")));
            int maxWidth = dimenToPx(attrs.get("android:maxWidth"), -1);
            imageView.setMaxWidth(maxWidth < 0 ? Integer.MAX_VALUE : maxWidth);
            int maxHeight = dimenToPx(attrs.get("android:maxHeight"), -1);
            imageView.setMaxHeight(maxHeight < 0 ? Integer.MAX_VALUE : maxHeight);
        }
        if (view instanceof CompoundButton compoundButton) {
            Integer tint = resolveAttrColor(attrs.get("android:buttonTint"));
            CompoundButtonCompat.setButtonTintList(compoundButton, tint == null ? null : ColorStateList.valueOf(tint));
        }
        if (view instanceof android.widget.Switch switchView) {
            Integer thumb = resolveAttrColor(attrs.get("android:thumbTint"));
            switchView.setThumbTintList(thumb == null ? null : ColorStateList.valueOf(thumb));
            Integer track = resolveAttrColor(attrs.get("android:trackTint"));
            switchView.setTrackTintList(track == null ? null : ColorStateList.valueOf(track));
        }
        if (view instanceof android.widget.ProgressBar progressBar) {
            Integer progress = resolveAttrColor(attrs.get("android:progressTint"));
            progressBar.setProgressTintList(progress == null ? null : ColorStateList.valueOf(progress));
            Integer background = resolveAttrColor(attrs.get("android:progressBackgroundTint"));
            progressBar.setProgressBackgroundTintList(background == null ? null : ColorStateList.valueOf(background));
            Integer indeterminate = resolveAttrColor(attrs.get("android:indeterminateTint"));
            progressBar.setIndeterminateTintList(indeterminate == null ? null : ColorStateList.valueOf(indeterminate));
            if (view instanceof SeekBar seekBar) {
                Integer thumb = resolveAttrColor(attrs.get("android:thumbTint"));
                seekBar.setThumbTintList(thumb == null ? null : ColorStateList.valueOf(thumb));
            }
        }
    }

    private int dimenToPx(String value, int fallback) {
        if (value == null || value.isEmpty()) return fallback;
        Matcher matcher = Pattern.compile("(-?\\d+(?:\\.\\d+)?)(dp|dip|sp|px)?").matcher(value.trim());
        if (!matcher.matches()) return fallback;
        float number = Float.parseFloat(matcher.group(1));
        String unit = matcher.group(2);
        if ("px".equals(unit)) return Math.round(number);
        if ("sp".equals(unit)) {
            return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, number, getResources().getDisplayMetrics()));
        }
        return Math.round(ViewUtil.dpToPx(getContext(), number));
    }

    private Integer resolveAttrColor(String value) {
        if (value == null || value.isEmpty()) return null;
        try {
            if (value.startsWith("#")) return PropertiesUtil.parseColor(value);
            return PropertiesUtil.parseColor(colorResourceResolver.getColorValue(context, value, 3, material3LibraryManager.canUseNightVariantColors()));
        } catch (Exception e) {
            return null;
        }
    }

    private static Integer parseInt(String value) {
        try {
            return value == null ? null : Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static Float parseFloat(String value) {
        try {
            return value == null ? null : Float.parseFloat(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public ItemView findItemViewByTag(String tag) {
        if (tag == null || tag.isEmpty()) return null;
        View findViewWithTag = tag.charAt(0) == '_' ? findViewWithTag(tag) : (rootLayout == null ? null : rootLayout.findViewWithTag(tag));
        return findViewWithTag instanceof ItemView item ? item : null;
    }

    public boolean updateViewBeanProperties(ViewBean viewBean, int x, int y) {
        ViewInfo target = viewInfo;
        if (target == null) {
            if (rootLayout == null || !acceptsAnotherChild(rootLayout, viewBean)) return false;
            viewBean.preIndex = viewBean.index;
            viewBean.preParent = viewBean.parent;
            viewBean.parent = "root";
            viewBean.preParentType = viewBean.parentType;
            viewBean.parentType = (rootLayout instanceof ItemView sy) ? sy.getBean().type : ViewBean.VIEW_TYPE_LAYOUT_LINEAR;
            viewBean.index = -1;
            prepareRelationsForDrop(viewBean);
            return true;
        }
        View view = target.view();
        if (view.getTag() == null) return false;
        String newParent = view.getTag().toString();
        boolean sameParent = view instanceof ViewGroup group && childWithTag(group, viewBean.id) != null;
        viewBean.preIndex = viewBean.index;
        viewBean.preParent = viewBean.parent;
        viewBean.parent = newParent;
        viewBean.preParentType = viewBean.parentType;
        viewBean.index = target.index();
        if (view instanceof LinearLayout) {
            viewBean.parentType = ViewBean.VIEW_TYPE_LAYOUT_LINEAR;
        } else if (view instanceof ItemVerticalScrollView) {
            viewBean.parentType = ViewBean.VIEW_TYPE_LAYOUT_VSCROLLVIEW;
            viewBean.layout.height = ViewGroup.LayoutParams.WRAP_CONTENT;
        } else if (view instanceof ItemHorizontalScrollView) {
            viewBean.parentType = ViewBean.VIEW_TYPE_LAYOUT_HSCROLLVIEW;
            viewBean.layout.width = ViewGroup.LayoutParams.WRAP_CONTENT;
        } else if (view instanceof ItemCardView) {
            viewBean.parentType = ViewBeans.VIEW_TYPE_LAYOUT_CARDVIEW;
            viewBean.layout.width = ViewGroup.LayoutParams.MATCH_PARENT;
        } else if (view instanceof ItemRelativeLayout) {
            viewBean.parentType = ViewBean.VIEW_TYPE_LAYOUT_RELATIVE;
        } else if (view instanceof ItemConstraintLayout) {
            viewBean.parentType = ViewBeans.VIEW_TYPE_LAYOUT_CONSTRAINTLAYOUT;
        } else if (view instanceof ItemFrameLayout) {
            viewBean.parentType = ViewBeans.VIEW_TYPE_LAYOUT_FRAMELAYOUT;
        }
        prepareRelationsForDrop(viewBean);
        if (view instanceof ItemRelativeLayout || view instanceof ItemConstraintLayout || view instanceof ItemFrameLayout) {
            if (sameParent && viewBean.preIndex >= 0) viewBean.index = viewBean.preIndex;
        }
        if (view instanceof ItemRelativeLayout || view instanceof ItemConstraintLayout) {
            placeDroppedBean(viewBean, view);
        } else if (view instanceof ItemFrameLayout) {
            viewBean.parentAttributes = new HashMap<>();
            if (dropGroup == view && dropGravity >= 0) {
                viewBean.layout.layoutGravity = dropGravity;
            }
        }
        return true;
    }

    private static boolean acceptsAnotherChild(ViewGroup group, ViewBean bean) {
        if (!(group instanceof ItemVerticalScrollView) && !(group instanceof ItemHorizontalScrollView) && !(group instanceof ItemCardView)) {
            return true;
        }
        for (int i = 0; i < group.getChildCount(); i++) {
            if (isDropNeighbour(group.getChildAt(i), bean)) return false;
        }
        return true;
    }

    public View addFab(ViewBean viewBean) {
        View findViewWithTag = findViewWithTag("_fab");
        if (findViewWithTag != null) return findViewWithTag;
        ItemFloatingActionButton itemFloatingActionButton = new ItemFloatingActionButton(context);
        itemFloatingActionButton.setTag("_fab");
        itemFloatingActionButton.setLayoutParams(new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        itemFloatingActionButton.setMainColor(ProjectFile.getColor(sc_id, ProjectFile.COLOR_ACCENT));
        itemFloatingActionButton.setFixed(true);
        if (viewBean == null) {
            ViewBean defaultFabBean = new ViewBean("_fab", ViewBean.VIEW_TYPE_WIDGET_FAB);
            LayoutBean layoutBean = defaultFabBean.layout;
            layoutBean.marginLeft = 16;
            layoutBean.marginTop = 16;
            layoutBean.marginRight = 16;
            layoutBean.marginBottom = 16;
            layoutBean.layoutGravity = Gravity.RIGHT | Gravity.BOTTOM;
            itemFloatingActionButton.setBean(defaultFabBean);
        } else {
            itemFloatingActionButton.setBean(viewBean);
        }
        addView(itemFloatingActionButton);
        updateItemView(itemFloatingActionButton, itemFloatingActionButton.getBean());
        return itemFloatingActionButton;
    }

    public void resetView(boolean shouldClearViewInfo) {
        highlightedTextView.setVisibility(View.GONE);
        ViewParent parent = highlightedTextView.getParent();
        if (parent != null) ((ViewGroup) parent).removeView(highlightedTextView);
        if (shouldClearViewInfo) {
            viewInfo = null;
            dropPoint = null;
            dropSizeDp = null;
            dropParentSizeDp = null;
            dropGravity = -1;
            dropGroup = null;
            if (relationsOverlay != null) {
                relationsOverlay.setDropTarget(null, -1);
                relationsOverlay.clearGuides();
            }
        }
    }

    private static ViewGroup.LayoutParams previewParams(ViewGroup group, int width, int height) {
        if (group instanceof LinearLayout) return new LinearLayout.LayoutParams(width, height);
        if (group instanceof ConstraintLayout) return new ConstraintLayout.LayoutParams(width, height);
        if (group instanceof RelativeLayout) return new RelativeLayout.LayoutParams(width, height);
        if (group instanceof FrameLayout) return new FrameLayout.LayoutParams(width, height);
        return new ViewGroup.MarginLayoutParams(width, height);
    }

    public void updateView(int x, int y, int width, int height) {
        ViewInfo target = getViewInfo(x, y);
        if (target == null) {
            resetView(true);
            return;
        }
        ViewGroup group = (ViewGroup) target.view();
        if (this.viewInfo != target || highlightedTextView.getParent() != group) {
            resetView(true);
            highlightedTextView.setLayoutParams(previewParams(group, width, height));
            group.addView(highlightedTextView, target.index());
            highlightedTextView.setVisibility(View.VISIBLE);
            this.viewInfo = target;
        }
        positionHighlight(group, x, y, width, height);
        if (relationsOverlay != null) relationsOverlay.setDropTarget(group, dropGravity);
    }

    private void positionHighlight(ViewGroup group, int x, int y, int width, int height) {
        dropPoint = null;
        dropSizeDp = null;
        dropParentSizeDp = null;
        dropGravity = -1;
        dropGroup = group;
        boolean frame = group instanceof ItemFrameLayout;
        if (!frame && !(group instanceof ItemRelativeLayout) && !(group instanceof ItemConstraintLayout)) return;
        int[] location = new int[2];
        group.getLocationOnScreen(location);
        float scale = getScaleX() <= 0 ? 1f : getScaleX();
        float localX = (x - location[0]) / scale;
        float localY = (y - location[1]) / scale;
        int contentWidth = group.getWidth() - group.getPaddingLeft() - group.getPaddingRight();
        int contentHeight = group.getHeight() - group.getPaddingTop() - group.getPaddingBottom();
        if (frame) {
            int horizontal = LayoutRelationsOverlay.third(localX - group.getPaddingLeft(), contentWidth, Gravity.LEFT, Gravity.CENTER_HORIZONTAL, Gravity.RIGHT);
            int vertical = LayoutRelationsOverlay.third(localY - group.getPaddingTop(), contentHeight, Gravity.TOP, Gravity.CENTER_VERTICAL, Gravity.BOTTOM);
            int gravity = horizontal | vertical;
            dropGravity = gravity == (Gravity.LEFT | Gravity.TOP) ? LayoutBean.GRAVITY_NONE : gravity;
            highlightedTextView.setLayoutParams(new FrameLayout.LayoutParams(width, height, gravity));
            return;
        }
        int snapW = width > 0 ? width : Math.max(0, contentWidth);
        int snapH = height > 0 ? height : Math.max(0, contentHeight);
        int left = width > 0 ? Math.round(localX - width / 2f) - group.getPaddingLeft() : 0;
        int top = height > 0 ? Math.round(localY - height / 2f) - group.getPaddingTop() : 0;
        left = Math.max(0, Math.min(left, Math.max(0, contentWidth - Math.max(width, 0))));
        top = Math.max(0, Math.min(top, Math.max(0, contentHeight - Math.max(height, 0))));
        if (relationsOverlay != null && width > 0 && height > 0) {
            Point snapped = relationsOverlay.snapDrop(group, null, left, top, snapW, snapH);
            left = Math.max(0, Math.min(snapped.x, Math.max(0, contentWidth - snapW)));
            top = Math.max(0, Math.min(snapped.y, Math.max(0, contentHeight - snapH)));
        }
        ViewGroup.MarginLayoutParams params = (group instanceof ItemConstraintLayout)
                ? new ConstraintLayout.LayoutParams(width, height)
                : new LayoutParams(width, height);
        if (params instanceof ConstraintLayout.LayoutParams constraintParams) {
            constraintParams.startToStart = ConstraintLayout.LayoutParams.PARENT_ID;
            constraintParams.topToTop = ConstraintLayout.LayoutParams.PARENT_ID;
        }
        params.leftMargin = left;
        params.topMargin = top;
        highlightedTextView.setLayoutParams(params);
        float density = getResources().getDisplayMetrics().density;
        dropPoint = new Point(Math.round(left / density), Math.round(top / density));
        dropSizeDp = new Point(Math.round(snapW / density), Math.round(snapH / density));
        dropParentSizeDp = new Point(Math.round(contentWidth / density), Math.round(contentHeight / density));
        dropGroup = group;
    }

    private void placeDroppedBean(ViewBean viewBean, View group) {
        if (dropPoint == null || dropGroup != group || !(group instanceof ViewGroup viewGroup)) return;
        boolean sameParent = viewBean.preParent != null && viewBean.preParent.equals(viewBean.parent);
        View existing = sameParent ? viewGroup.findViewWithTag(viewBean.id) : null;
        if (existing != null) {
            float density = getResources().getDisplayMetrics().density;
            int currentLeft = Math.round((existing.getLeft() - viewGroup.getPaddingLeft()) / density);
            int currentTop = Math.round((existing.getTop() - viewGroup.getPaddingTop()) / density);
            int freeX = Math.round((viewGroup.getWidth() - viewGroup.getPaddingLeft() - viewGroup.getPaddingRight() - existing.getWidth()) / density);
            int freeY = Math.round((viewGroup.getHeight() - viewGroup.getPaddingTop() - viewGroup.getPaddingBottom() - existing.getHeight()) / density);
            LayoutRelations.moveBy(viewBean, dropPoint.x - currentLeft, dropPoint.y - currentTop, currentLeft, currentTop, freeX, freeY);
        } else if (dropSizeDp != null && dropParentSizeDp != null) {
            LayoutRelations.placeAt(viewBean, dropPoint.x, dropPoint.y, dropSizeDp.x, dropSizeDp.y, dropParentSizeDp.x, dropParentSizeDp.y);
        } else {
            LayoutRelations.placeAt(viewBean, dropPoint.x, dropPoint.y);
        }
        dropPoint = null;
        dropSizeDp = null;
        dropParentSizeDp = null;
    }

    private ViewInfo getViewInfo(int x, int y) {
        ViewInfo result = null;
        int highestPriority = -1;
        for (ViewInfo info : viewInfos) {
            if (info.rect().contains(x, y) && highestPriority < info.depth()) {
                highestPriority = info.depth();
                result = info;
            }
        }
        return result;
    }

    private Rect screenRect(View view) {
        int[] location = new int[2];
        view.getLocationOnScreen(location);
        float scaleX = getScaleX() <= 0 ? 1f : getScaleX();
        float scaleY = getScaleY() <= 0 ? 1f : getScaleY();
        return new Rect(location[0], location[1],
                location[0] + Math.round(view.getWidth() * scaleX),
                location[1] + Math.round(view.getHeight() * scaleY));
    }

    private static boolean isDropNeighbour(View child, ViewBean dragged) {
        return child instanceof ItemView && child.getTag() != null && child.getVisibility() == View.VISIBLE
                && (dragged == null || dragged.id == null || !child.getTag().equals(dragged.id));
    }

    private void addNestedTargets(ViewBean dragged, View child) {
        if (child instanceof ItemLinearLayout linearLayout) {
            addDroppableForLinearLayout(dragged, linearLayout);
        } else if (child instanceof ItemHorizontalScrollView || child instanceof ItemVerticalScrollView || child instanceof ItemCardView) {
            addDroppableForScrollableContainer(dragged, (ViewGroup) child);
        } else if (child instanceof ItemRelativeLayout || child instanceof ItemConstraintLayout || child instanceof ItemFrameLayout) {
            addDroppableForViewGroup(dragged, (ViewGroup) child);
        }
    }

    private void addDroppableForLinearLayout(ViewBean dragged, ItemLinearLayout linearLayout) {
        Rect bounds = screenRect(linearLayout);
        int depth = calculateViewDepth(linearLayout);
        addViewInfo(bounds, linearLayout, -1, depth);
        boolean vertical = linearLayout.getOrientation() == LinearLayout.VERTICAL;
        int previousEdge = vertical ? bounds.top : bounds.left;
        int index = 0;
        for (int i = 0; i < linearLayout.getChildCount(); i++) {
            View child = linearLayout.getChildAt(i);
            if (!isDropNeighbour(child, dragged)) continue;
            Rect childRect = screenRect(child);
            int middle = vertical ? childRect.centerY() : childRect.centerX();
            if (middle > previousEdge) {
                Rect zone = vertical
                        ? new Rect(bounds.left, previousEdge, bounds.right, middle)
                        : new Rect(previousEdge, bounds.top, middle, bounds.bottom);
                addViewInfo(zone, linearLayout, index, depth + 1);
            }
            previousEdge = Math.max(previousEdge, middle);
            index++;
            addNestedTargets(dragged, child);
        }
    }

    private void addDroppableForViewGroup(ViewBean viewBean, ViewGroup viewGroup) {
        addViewInfo(screenRect(viewGroup), viewGroup, -1, calculateViewDepth(viewGroup));
        for (int i = 0; i < viewGroup.getChildCount(); i++) {
            View child = viewGroup.getChildAt(i);
            if (isDropNeighbour(child, viewBean)) addNestedTargets(viewBean, child);
        }
    }

    private void addDroppableForScrollableContainer(ViewBean viewBean, ViewGroup viewGroup) {
        int children = 0;
        for (int i = 0; i < viewGroup.getChildCount(); i++) {
            View child = viewGroup.getChildAt(i);
            if (isDropNeighbour(child, viewBean)) {
                children++;
                addNestedTargets(viewBean, child);
            }
        }
        if (children < 1) {
            addViewInfo(screenRect(viewGroup), viewGroup, -1, calculateViewDepth(viewGroup));
        }
    }

    private void addViewInfo(Rect rect, View view, int index, int depth) {
        viewInfos.add(new ViewInfo(rect, view, index, depth));
    }

    public void addViewAndUpdateIndex(View view) {
        if (rootLayout == null || !(view instanceof ItemView item) || view == rootLayout) return;
        ViewBean bean = item.getBean();
        ViewGroup parent = findContainer(bean.parent);
        if (parent == null || containsOrIs(view, parent)) {
            Log.w(TAG, "Widget " + bean.id + " has no valid parent '" + bean.parent + "', placing it in the root layout");
            parent = rootLayout;
            bean.parent = "root";
            if (rootLayout instanceof ItemView root && root.getBean() != null) {
                bean.parentType = root.getBean().type;
            }
        }
        if (view.getParent() instanceof ViewGroup current) current.removeView(view);
        if (!(view.getLayoutParams() instanceof ViewGroup.MarginLayoutParams)) {
            updateLayout(view, bean, parent);
        }
        parent.addView(view, bean.index);
        if (parent instanceof ScrollContainer scrollContainer) scrollContainer.reindexChildren();
        refreshPositionRules(parent);
        if (relationsOverlay != null) relationsOverlay.invalidate();
    }

    private ViewGroup parentContainerOf(View view, ViewBean viewBean) {
        if (view.getParent() instanceof ViewGroup parent && parent != this) return parent;
        return findContainer(viewBean.parent);
    }

    private static Container containerKind(ViewGroup container, ViewBean viewBean) {
        if (container instanceof LinearLayout) return Container.LINEAR;
        if (container instanceof ConstraintLayout) return Container.CONSTRAINT;
        if (container instanceof RelativeLayout) return Container.RELATIVE;
        if (container instanceof FrameLayout) return Container.FRAME;
        return switch (viewBean.parentType) {
            case ViewBean.VIEW_TYPE_LAYOUT_LINEAR, ViewBeans.VIEW_TYPE_LAYOUT_RADIOGROUP,
                 ViewBeans.VIEW_TYPE_LAYOUT_TEXTINPUTLAYOUT -> Container.LINEAR;
            case ViewBean.VIEW_TYPE_LAYOUT_RELATIVE -> Container.RELATIVE;
            case ViewBeans.VIEW_TYPE_LAYOUT_CONSTRAINTLAYOUT -> Container.CONSTRAINT;
            default -> Container.FRAME;
        };
    }

    private void applyElevation(View view, int elevationDp) {
        if (elevationDp > 0) {
            float elevationPx = ViewUtil.dpToPx(getContext(), elevationDp);
            view.setElevation(elevationPx);
            Drawable bg = view.getBackground();
            boolean useBoundsOutline = shouldUseBoundsOutline(view, bg);
            if (!useBoundsOutline && bg instanceof ColorDrawable colorDrawable) {
                GradientDrawable gd = new GradientDrawable();
                gd.setColor(colorDrawable.getColor());
                gd.setShape(GradientDrawable.RECTANGLE);
                view.setBackground(gd);
            }
            view.setOutlineProvider(useBoundsOutline ? ViewOutlineProvider.BOUNDS : ViewOutlineProvider.BACKGROUND);
            view.invalidateOutline();
            if (view.getParent() != null) {
                disableClipInAncestors(view);
            } else {
                view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                    @Override
                    public void onViewAttachedToWindow(View v) {
                        disableClipInAncestors(v);
                        v.removeOnAttachStateChangeListener(this);
                    }
                    @Override
                    public void onViewDetachedFromWindow(View v) {}
                });
            }
        } else if (view.getElevation() != 0) {
            view.setElevation(0);
            view.invalidateOutline();
        }
    }

    private int getInjectedElevationDp(InjectAttributeHandler handler) {
        String elevation = handler.getAttributeValueOf("elevation");
        return elevation.isEmpty() ? -1 : PropertiesUtil.resolveSize(elevation, 0);
    }

    private int resolvePreviewElevation(InjectAttributeHandler handler, int fallbackDp) {
        int injectedElevation = getInjectedElevationDp(handler);
        return injectedElevation >= 0 ? injectedElevation : fallbackDp;
    }

    private boolean shouldUseBoundsOutline(View view, Drawable background) {
        if (background == null) return true;
        if (background instanceof ColorDrawable colorDrawable) return Color.alpha(colorDrawable.getColor()) == 0;
        return background.getAlpha() == 0;
    }

    private void disableClipInAncestors(View view) {
        ViewGroup parent = view.getParent() instanceof ViewGroup ? (ViewGroup) view.getParent() : null;
        int maxHops = 16;
        while (parent != null && maxHops-- > 0) {
            parent.setClipChildren(false);
            parent.setClipToPadding(false);
            if (parent == this) break;
            parent = parent.getParent() instanceof ViewGroup ? (ViewGroup) parent.getParent() : null;
        }
    }

    private Container updateLayout(View view, ViewBean viewBean, ViewGroup container) {
        if (view == null || viewBean == null || viewBean.layout == null) return Container.FRAME;
        if (crashlytics != null) crashlytics.log("ViewPane: Updating layout");
        Context ctx = (getContext() != null) ? getContext() : context;
        if (ctx == null) return Container.FRAME;

        LayoutBean layoutBean = viewBean.layout;
        int width = layoutBean.width > 0 ? (int) ViewUtil.dpToPx(ctx, (float) layoutBean.width) : layoutBean.width;
        int height = layoutBean.height > 0 ? (int) ViewUtil.dpToPx(ctx, (float) layoutBean.height) : layoutBean.height;
        int leftMargin = (int) ViewUtil.dpToPx(ctx, (float) layoutBean.marginLeft);
        int topMargin = (int) ViewUtil.dpToPx(ctx, (float) layoutBean.marginTop);
        int rightMargin = (int) ViewUtil.dpToPx(ctx, (float) layoutBean.marginRight);
        int bottomMargin = (int) ViewUtil.dpToPx(ctx, (float) layoutBean.marginBottom);

        if (layoutBean.backgroundResColor == null) {
            int bg = layoutBean.backgroundColor;
            if (bg == 0xffffff || bg == 0) {
                if (view instanceof ItemButton || view instanceof ItemEditText || view instanceof ItemMaterialButton) {
                    view.setBackgroundColor(bg);
                } else if (!(view instanceof ItemRadioButton)) {
                    view.setBackground(null);
                }
            } else {
                view.setBackgroundColor(bg);
            }
        } else {
            int resolvedColor = 0;
            if (colorResourceResolver != null) {
                boolean nightVariant = material3LibraryManager != null && material3LibraryManager.canUseNightVariantColors();
                String colorValue = colorResourceResolver.getColorValue(ctx, layoutBean.backgroundResColor, 3, nightVariant);
                if (colorValue != null) resolvedColor = PropertiesUtil.parseColor(colorValue);
            }
            if (resolvedColor != 0) view.setBackgroundColor(resolvedColor);
            else if (!(view instanceof ItemRadioButton)) view.setBackground(null);
        }

        view.setPadding(layoutBean.paddingLeft, layoutBean.paddingTop, layoutBean.paddingRight, layoutBean.paddingBottom);
        int layoutGravity = layoutBean.layoutGravity;
        Container kind = view == rootLayout ? Container.RELATIVE : containerKind(container, viewBean);
        ViewGroup.MarginLayoutParams params;
        switch (kind) {
            case LINEAR -> {
                LinearLayout.LayoutParams linearParams = new LinearLayout.LayoutParams(width, height);
                if (layoutGravity != LayoutBean.GRAVITY_NONE) linearParams.gravity = layoutGravity;
                linearParams.weight = layoutBean.weight;
                params = linearParams;
            }
            case RELATIVE -> params = new RelativeLayout.LayoutParams(width, height);
            case CONSTRAINT -> params = new ConstraintLayout.LayoutParams(
                    layoutBean.width == 0 ? 0 : width, layoutBean.height == 0 ? 0 : height);
            default -> {
                FrameLayout.LayoutParams frameParams = new FrameLayout.LayoutParams(width, height);
                if (layoutGravity != LayoutBean.GRAVITY_NONE) frameParams.gravity = layoutGravity;
                params = frameParams;
            }
        }
        params.setMargins(leftMargin, topMargin, rightMargin, bottomMargin);
        view.setLayoutParams(params);
        return kind;
    }

    private void prepareRelationsForDrop(ViewBean viewBean) {
        if (viewBean.preParent != null && !viewBean.preParent.isEmpty() && !viewBean.preParent.equals(viewBean.parent)) {
            viewBean.parentAttributes = new HashMap<>();
        }
    }

    private void refreshPositionRules(ViewGroup parent) {
        if (parent instanceof ItemRelativeLayout) {
            Map<String, Map<String, String>> rulesById = new HashMap<>();
            for (int i = 0; i < parent.getChildCount(); i++) {
                if (parent.getChildAt(i) instanceof ItemView item && item.getBean() != null) {
                    rulesById.put(item.getBean().id, relativeRules(item.getBean()));
                }
            }
            Set<String> cyclic = LayoutRelations.cyclicRules(rulesById);
            for (int i = 0; i < parent.getChildCount(); i++) {
                View child = parent.getChildAt(i);
                if (child instanceof ItemView item && item.getBean() != null) {
                    applyRelativeRules(child, item.getBean().id, rulesById.get(item.getBean().id), cyclic, parent);
                }
            }
        } else if (parent instanceof ItemConstraintLayout) {
            for (int i = 0; i < parent.getChildCount(); i++) {
                View child = parent.getChildAt(i);
                if (child instanceof ItemView editorItem && editorItem.getBean() != null) {
                    updateConstraints(child, editorItem.getBean(), parent);
                }
            }
        }
    }

    private static Map<String, String> relativeRules(ViewBean bean) {
        Map<String, String> rules = new LinkedHashMap<>();
        for (Map.Entry<String, String> entry : pro.sketchware.util.InjectAttributes.parse(bean.inject).entrySet()) {
            addRelativeRule(rules, entry.getKey(), entry.getValue());
        }
        if (bean.parentAttributes != null) {
            for (Map.Entry<String, String> entry : bean.parentAttributes.entrySet()) {
                addRelativeRule(rules, entry.getKey(), entry.getValue());
            }
        }
        return rules;
    }

    private static void addRelativeRule(Map<String, String> rules, String key, String value) {
        if (key == null || value == null || !key.startsWith("android:")) return;
        if (!RELATIVE_RULES.containsKey(key.substring("android:".length()))) return;
        rules.put(key, LayoutRelations.referenceId(value));
    }

    private static void applyRelativeRules(View view, String id, Map<String, String> rules, Set<String> cyclic, ViewGroup parent) {
        if (!(view.getLayoutParams() instanceof RelativeLayout.LayoutParams params)) return;
        for (int verb : RELATIVE_RULES.values()) params.removeRule(verb);
        if (rules != null) {
            for (Map.Entry<String, String> rule : rules.entrySet()) {
                Integer verb = RELATIVE_RULES.get(rule.getKey().substring("android:".length()));
                if (verb == null) continue;
                if (RELATIVE_BOOLEAN_RULES.contains(verb)) {
                    if ("true".equalsIgnoreCase(rule.getValue())) params.addRule(verb);
                } else if (!cyclic.contains(id + " " + rule.getKey())) {
                    View anchor = childWithTag(parent, rule.getValue());
                    if (anchor != null && anchor != view) params.addRule(verb, anchor.getId());
                }
            }
        }
        view.setLayoutParams(params);
    }

    private static View childWithTag(ViewGroup parent, String id) {
        if (id == null) return null;
        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);
            if (id.equals(child.getTag())) return child;
        }
        return null;
    }

    private void updateConstraints(View view, ViewBean bean, ViewGroup parent) {
        if (!(view.getLayoutParams() instanceof ConstraintLayout.LayoutParams params) || bean.parentAttributes == null) return;
        params.leftToLeft = params.leftToRight = params.rightToLeft = params.rightToRight = ConstraintLayout.LayoutParams.UNSET;
        params.topToTop = params.topToBottom = params.bottomToTop = params.bottomToBottom = ConstraintLayout.LayoutParams.UNSET;
        params.startToStart = params.startToEnd = params.endToStart = params.endToEnd = ConstraintLayout.LayoutParams.UNSET;
        params.baselineToBaseline = ConstraintLayout.LayoutParams.UNSET;
        params.horizontalBias = 0.5f;
        params.verticalBias = 0.5f;
        params.dimensionRatio = null;
        params.matchConstraintDefaultWidth = ConstraintLayout.LayoutParams.MATCH_CONSTRAINT_SPREAD;
        params.matchConstraintDefaultHeight = ConstraintLayout.LayoutParams.MATCH_CONSTRAINT_SPREAD;
        for (Map.Entry<String, String> entry : bean.parentAttributes.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();
            if (key == null || value == null || !key.startsWith("app:layout_constraint")) continue;
            String attr = key.substring("app:layout_constraint".length());
            switch (attr) {
                case "Horizontal_bias" -> params.horizontalBias = parseBias(value);
                case "Vertical_bias" -> params.verticalBias = parseBias(value);
                case "DimensionRatio" -> params.dimensionRatio = value;
                case "Width_percent" -> {
                    params.matchConstraintDefaultWidth = ConstraintLayout.LayoutParams.MATCH_CONSTRAINT_PERCENT;
                    params.matchConstraintPercentWidth = parseBias(value);
                }
                case "Height_percent" -> {
                    params.matchConstraintDefaultHeight = ConstraintLayout.LayoutParams.MATCH_CONSTRAINT_PERCENT;
                    params.matchConstraintPercentHeight = parseBias(value);
                }
                default -> {
                    int target = resolveConstraintTarget(value, view, parent);
                    if (target == ConstraintLayout.LayoutParams.UNSET) continue;
                    switch (attr) {
                        case "Left_toLeftOf" -> params.leftToLeft = target;
                        case "Left_toRightOf" -> params.leftToRight = target;
                        case "Right_toLeftOf" -> params.rightToLeft = target;
                        case "Right_toRightOf" -> params.rightToRight = target;
                        case "Top_toTopOf" -> params.topToTop = target;
                        case "Top_toBottomOf" -> params.topToBottom = target;
                        case "Bottom_toTopOf" -> params.bottomToTop = target;
                        case "Bottom_toBottomOf" -> params.bottomToBottom = target;
                        case "Start_toStartOf" -> params.startToStart = target;
                        case "Start_toEndOf" -> params.startToEnd = target;
                        case "End_toStartOf" -> params.endToStart = target;
                        case "End_toEndOf" -> params.endToEnd = target;
                        case "Baseline_toBaselineOf" -> params.baselineToBaseline = target;
                    }
                }
            }
        }
        view.setLayoutParams(params);
    }

    private static int resolveConstraintTarget(String value, View view, ViewGroup parent) {
        if ("parent".equals(value)) return ConstraintLayout.LayoutParams.PARENT_ID;
        if (parent == null) return ConstraintLayout.LayoutParams.UNSET;
        View target = childWithTag(parent, LayoutRelations.referenceId(value));
        return target == null || target == view ? ConstraintLayout.LayoutParams.UNSET : target.getId();
    }

    private static float parseBias(String value) {
        try {
            return Float.parseFloat(value);
        } catch (NumberFormatException e) {
            return 0.5f;
        }
    }

    private void updateRelative(View view, InjectAttributeHandler handler) {
        if (view.getParent() instanceof ViewGroup group) {
            refreshPositionRules(group);
        }
    }

    private String getImportedFontPath(String fontName) {
        if (importedFontPathCache == null) importedFontPathCache = loadImportedFontPaths();
        return importedFontPathCache.getOrDefault(fontName, "");
    }

    private HashMap<String, String> loadImportedFontPaths() {
        HashMap<String, String> fontPaths = new HashMap<>();
        File fontDirectory = new File(SketchwarePaths.getProjectResourcePath(sc_id), "font");
        File[] fontFiles = fontDirectory.listFiles();
        if (fontFiles == null) return fontPaths;
        for (File fontFile : fontFiles) {
            if (fontFile.isFile()) fontPaths.put(FileUtil.getFileNameNoExtension(fontFile.getName()), fontFile.getAbsolutePath());
        }
        return fontPaths;
    }

    private void updateTextView(TextView textView, ViewBean viewBean) {
        String textContent = viewBean.text.text;
        if (textContent != null && textContent.contains("\\n")) textContent = textContent.replace("\\n", "\n");
        textView.setText(textContent != null && textContent.startsWith(stringsStart) ? getXmlString(textContent) : textContent);
        String textFont = new InjectAttributeHandler(viewBean).getAttributeValueOf("fontFamily");
        if (textFont != null && !textFont.isEmpty() && textFont.startsWith("@font/")) {
            String textFontPath = getImportedFontPath(textFont.substring(6));
            textView.setTypeface(textFontPath != null && !textFontPath.isEmpty() && new File(textFontPath).exists()
                    ? Typeface.createFromFile(textFontPath) : null, viewBean.text.textType);
        } else {
            textView.setTypeface(null, viewBean.text.textType);
        }
        if (defaultTextColor == 0) defaultTextColor = textView.getTextColors().getDefaultColor();
        if (viewBean.text.resTextColor == null) {
            textView.setTextColor(viewBean.text.textColor == 0xffffff ? defaultTextColor : viewBean.text.textColor);
        } else {
            textView.setTextColor(PropertiesUtil.parseColor(colorResourceResolver.getColorValue(context, viewBean.text.resTextColor, 3, material3LibraryManager.canUseNightVariantColors())));
        }
        textView.setTextSize(viewBean.text.textSize);
        textView.setLines(viewBean.text.line);
        textView.setSingleLine(viewBean.text.singleLine != 0);
    }

    public String getXmlString(String key) {
        if (sc_id == null || key == null) return key;
        return ProjectStrings.resolve(sc_id, key);
    }

    public void invalidateXmlStringCache() {
        // ProjectStrings manages its own versioned cache and listener notifications.
    }

    private void updateEditText(EditText editText, ViewBean viewBean) {
        String hintText = viewBean.text.hint;
        editText.setHint(hintText != null && hintText.startsWith(stringsStart) ? getXmlString(hintText) : hintText);
        if (defaultHintColor == 0) defaultHintColor = editText.getHintTextColors().getDefaultColor();
        if (viewBean.text.resHintColor == null) {
            editText.setHintTextColor(viewBean.text.hintColor == 0xffffff ? defaultHintColor : viewBean.text.hintColor);
        } else {
            editText.setHintTextColor(PropertiesUtil.parseColor(colorResourceResolver.getColorValue(context, viewBean.text.resHintColor, 3, material3LibraryManager.canUseNightVariantColors())));
        }
    }

    private void updateCardView(ItemCardView cardView, InjectAttributeHandler handler) {
        var bean = handler.getBean();
        String cardBackgroundColor = handler.getAttributeValueOf("cardBackgroundColor");
        String cardElevation = handler.getAttributeValueOf("cardElevation");
        String cardCornerRadius = handler.getAttributeValueOf("cardCornerRadius");
        String compatPadding = handler.getAttributeValueOf("cardUseCompatPadding");
        String strokeColor = handler.getAttributeValueOf("strokeColor");
        String strokeWidth = handler.getAttributeValueOf("strokeWidth");

        if (cardBackgroundColor.isEmpty()) {
            if (bean.layout.backgroundResColor == null) cardView.setCardBackgroundColor(bean.layout.backgroundColor);
            else cardView.setCardBackgroundColor(PropertiesUtil.parseColor(colorResourceResolver.getColorValue(context, bean.layout.backgroundResColor, 3, material3LibraryManager.canUseNightVariantColors())));
        } else {
            cardView.setCardBackgroundColor(PropertiesUtil.parseColor(colorResourceResolver.getColorValue(context, cardBackgroundColor, 3, material3LibraryManager.canUseNightVariantColors())));
        }
        int fallbackElevation = bean.layout.elevation > 0 ? bean.layout.elevation : 4;
        cardView.setCardElevation(PropertiesUtil.resolveSize(cardElevation, fallbackElevation));
        cardView.setRadius(PropertiesUtil.resolveSize(cardCornerRadius, 8));
        cardView.setUseCompatPadding(Boolean.parseBoolean(TextUtils.isEmpty(compatPadding) ? "false" : compatPadding));
        cardView.setStrokeWidth(PropertiesUtil.resolveSize(strokeWidth, 0));
        cardView.setStrokeColor(PropertiesUtil.isHexColor(strokeColor) ? PropertiesUtil.parseColor(strokeColor) : Color.WHITE);
    }

    private void updateCircleImageView(ItemCircleImageView imageView, InjectAttributeHandler handler) {
        String borderColor = handler.getAttributeValueOf("civ_border_color");
        String backgroundColor = handler.getAttributeValueOf("civ_circle_background_color");
        String borderWidth = handler.getAttributeValueOf("civ_border_width");
        String borderOverlay = handler.getAttributeValueOf("civ_border_overlay");
        imageView.setBorderColor(PropertiesUtil.isHexColor(borderColor) ? PropertiesUtil.parseColor(borderColor) : ContextCompat.getColor(getContext(), R.color.editor_default_border));
        imageView.setCircleBackgroundColor(PropertiesUtil.isHexColor(backgroundColor) ? PropertiesUtil.parseColor(backgroundColor) : ContextCompat.getColor(getContext(), R.color.editor_default_border));
        imageView.setBorderWidth(PropertiesUtil.resolveSize(borderWidth, 3));
        imageView.setBorderOverlay(Boolean.parseBoolean(TextUtils.isEmpty(borderOverlay) ? "false" : borderOverlay));
    }

    private void updateTabLayout(ItemTabLayout tabLayout, InjectAttributeHandler handler) {
        String gravity = handler.getAttributeValueOf("tabGravity");
        String mode = handler.getAttributeValueOf("tabMode");
        String indicatorHeight = handler.getAttributeValueOf("tabIndicatorHeight");
        String indicatorColor = handler.getAttributeValueOf("tabIndicatorColor");
        String textColor = handler.getAttributeValueOf("tabTextColor");
        String selectedTextColor = handler.getAttributeValueOf("tabSelectedTextColor");
        tabLayout.setTabGravity(switch (gravity) {
            case "center" -> TabLayout.GRAVITY_CENTER;
            case "start" -> TabLayout.GRAVITY_START;
            default -> TabLayout.GRAVITY_FILL;
        });
        tabLayout.setTabMode(switch (mode) {
            case "auto" -> TabLayout.MODE_AUTO;
            case "scrollable" -> TabLayout.MODE_SCROLLABLE;
            default -> TabLayout.MODE_FIXED;
        });
        tabLayout.setSelectedTabIndicatorHeight(PropertiesUtil.resolveSize(indicatorHeight, 3));
        tabLayout.setSelectedTabIndicatorColor(PropertiesUtil.isHexColor(indicatorColor) ? PropertiesUtil.parseColor(indicatorColor) : ContextCompat.getColor(getContext(), R.color.editor_tab_indicator));
        int tabTextColor = PropertiesUtil.isHexColor(textColor) ? PropertiesUtil.parseColor(textColor) : ContextCompat.getColor(getContext(), R.color.editor_tab_text);
        int tabSelectedTextColor = PropertiesUtil.isHexColor(selectedTextColor) ? PropertiesUtil.parseColor(selectedTextColor) : Color.WHITE;
        tabLayout.setTabTextColors(tabTextColor, tabSelectedTextColor);
    }

    private void updateMaterialButton(ItemMaterialButton materialButton, InjectAttributeHandler handler) {
        String backgroundTint = handler.getAttributeValueOf("backgroundTint");
        String radius = handler.getAttributeValueOf("cornerRadius");
        String stroke = handler.getAttributeValueOf("strokeWidth");
        if (!backgroundTint.isEmpty()) {
            Integer tintColor = colorResourceResolver.resolveColorInt(context, backgroundTint, 3, material3LibraryManager.canUseNightVariantColors());
            if (tintColor != null) materialButton.setBackgroundTintList(ColorStateList.valueOf(tintColor));
        }
        materialButton.setStrokeWidth(PropertiesUtil.resolveSize(stroke, 0));
        materialButton.setCornerRadius(PropertiesUtil.resolveSize(radius, 8));
    }

    private String extractAttrValue(String line, String attribute) {
        Matcher matcher = Pattern.compile("=\"([^\"]*)\"").matcher(line);
        return matcher.find() ? matcher.group(1) : "";
    }

    @NonNull
    @Override
    public String toString() {
        return getClass().getName() + "@" + Integer.toHexString(hashCode());
    }

    private record ViewInfo(Rect rect, View view, int index, int depth) {
    }

    private static FirebaseCrashlytics getFirebaseCrashlytics() {
        try {
            return FirebaseCrashlytics.getInstance();
        } catch (IllegalStateException e) {
            return null;
        }
    }
}
