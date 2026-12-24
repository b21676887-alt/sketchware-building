package pro.sketchware.activities.editor.property;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import pro.sketchware.R;
import pro.sketchware.beans.ViewBean;
import pro.sketchware.beans.ViewBeans;
import pro.sketchware.core.project.ClassInfo;
import pro.sketchware.util.Helper;

/**
 * Android attributes the property panel offers for each widget, beyond the ones ViewBean stores in
 * its own fields. Values live in the widget's {@code inject} attributes (or its parent attributes for
 * layout parameters).
 */
public final class WidgetAttributes {

    public static final String KEY_PREFIX = "attr:";

    public static final String GROUP_BEHAVIOR = Helper.getResString(R.string.widget_attr_group_behavior);
    public static final String GROUP_ACCESSIBILITY = Helper.getResString(R.string.widget_attr_group_accessibility);
    public static final String GROUP_APPEARANCE = Helper.getResString(R.string.widget_attr_group_appearance);
    public static final String GROUP_SIZE = Helper.getResString(R.string.widget_attr_group_size);
    public static final String GROUP_TEXT = Helper.getResString(R.string.widget_attr_group_text);
    public static final String GROUP_INPUT = Helper.getResString(R.string.widget_attr_group_input);
    public static final String GROUP_IMAGE = Helper.getResString(R.string.widget_attr_group_image);
    public static final String GROUP_CONTAINER = Helper.getResString(R.string.widget_attr_group_container);
    public static final String GROUP_POSITION = Helper.getResString(R.string.widget_attr_group_position);

    public enum Kind { TEXT, STRING, DIMEN, FLOAT, INT, BOOLEAN, ENUM, FLAGS, COLOR, DRAWABLE, FONT, LAYOUT }

    public static final class Spec {
        public final String name;
        public final String label;
        public final String group;
        public final Kind kind;
        public final String[] options;
        @DrawableRes
        public final int icon;
        public final String help;
        /** Stored in the widget's parent attributes (layout parameters) instead of inject. */
        public final boolean layoutParam;

        Spec(String name, String label, String group, Kind kind, String[] options,
             int icon, String help, boolean layoutParam) {
            this.name = name;
            this.label = label;
            this.group = group;
            this.kind = kind;
            this.options = options;
            this.icon = icon;
            this.help = help;
            this.layoutParam = layoutParam;
        }

        public String key() {
            return KEY_PREFIX + name;
        }

        /** Field used for the string resource of STRING attributes, e.g. textview1_description. */
        public String stringField() {
            int colon = name.indexOf(':');
            String local = colon >= 0 ? name.substring(colon + 1) : name;
            return local.toLowerCase(Locale.ROOT);
        }
    }

    private WidgetAttributes() {
    }

    private static Spec spec(String name, String label, String group, Kind kind,
                             int icon, String help, String... options) {
        return new Spec(name, label, group, kind, options, icon, help, false);
    }

    private static Spec layoutSpec(String name, String label, Kind kind,
                                   int icon, String help, String... options) {
        return new Spec(name, label, GROUP_POSITION, kind, options, icon, help, true);
    }

    @Nullable
    public static Spec find(@NonNull ViewBean bean, @NonNull String key) {
        for (Spec spec : forBean(bean)) {
            if (spec.key().equals(key)) return spec;
        }
        return null;
    }

    public static boolean isInclude(@NonNull ViewBean bean) {
        return "include".equalsIgnoreCase(bean.convert);
    }

    /** Attributes that make sense for this widget, following the Android documentation of each class. */
    @NonNull
    public static List<Spec> forBean(@NonNull ViewBean bean) {
        List<Spec> specs = new ArrayList<>();
        if (bean.id == null || bean.id.startsWith("_")) return specs;

        if (isInclude(bean)) {
            specs.add(spec("layout", Helper.getResString(R.string.widget_attr_label_layout), GROUP_BEHAVIOR, Kind.LAYOUT,
                    R.drawable.ic_mtrl_frame_source,
                    Helper.getResString(R.string.widget_attr_help_layout)));
            specs.add(spec("android:visibility", Helper.getResString(R.string.widget_attr_label_visibility), GROUP_BEHAVIOR, Kind.ENUM,
                    R.drawable.ic_mtrl_visibility,
                    Helper.getResString(R.string.widget_attr_help_visibility),
                    "visible", "invisible", "gone"));
            addConstraintParams(bean, specs);
            return specs;
        }

        ClassInfo info = bean.getClassInfo();
        boolean textView = info != null && info.matchesType("TextView");
        boolean editText = info != null && info.matchesType("EditText");
        boolean imageView = info != null && info.matchesType("ImageView");
        boolean viewGroup = info != null && (info.matchesType("ViewGroup")
                || info.matchesType("LinearLayout")
                || info.matchesType("RelativeLayout")
                || info.matchesType("FrameLayout")
                || info.matchesType("ScrollView")
                || info.matchesType("HorizontalScrollView"));

        // Behavior
        specs.add(spec("android:visibility", Helper.getResString(R.string.widget_attr_label_visibility), GROUP_BEHAVIOR, Kind.ENUM,
                R.drawable.ic_mtrl_visibility,
                Helper.getResString(R.string.widget_attr_help_visibility),
                "visible", "invisible", "gone"));
        specs.add(spec("android:focusable", Helper.getResString(R.string.widget_attr_label_focusable), GROUP_BEHAVIOR, Kind.BOOLEAN,
                R.drawable.ic_mtrl_touch,
                Helper.getResString(R.string.widget_attr_help_focusable)));
        specs.add(spec("android:longClickable", Helper.getResString(R.string.widget_attr_label_long_clickable), GROUP_BEHAVIOR, Kind.BOOLEAN,
                R.drawable.ic_mtrl_touch,
                Helper.getResString(R.string.widget_attr_help_long_clickable)));
        specs.add(spec("android:foreground", Helper.getResString(R.string.widget_attr_label_foreground), GROUP_BEHAVIOR, Kind.ENUM,
                R.drawable.ic_mtrl_touch,
                Helper.getResString(R.string.widget_attr_help_foreground),
                "?attr/selectableItemBackground", "?attr/selectableItemBackgroundBorderless"));

        // Accessibility
        specs.add(spec("android:contentDescription", Helper.getResString(R.string.widget_attr_label_content_description), GROUP_ACCESSIBILITY, Kind.STRING,
                R.drawable.ic_mtrl_bulb,
                Helper.getResString(R.string.widget_attr_help_content_description)));
        specs.add(spec("android:importantForAccessibility", Helper.getResString(R.string.widget_attr_label_important_for_accessibility), GROUP_ACCESSIBILITY, Kind.ENUM,
                R.drawable.ic_mtrl_bulb,
                Helper.getResString(R.string.widget_attr_help_important_for_accessibility),
                "auto", "yes", "no", "noHideDescendants"));
        specs.add(spec("android:tooltipText", Helper.getResString(R.string.widget_attr_label_tooltip_text), GROUP_ACCESSIBILITY, Kind.STRING,
                R.drawable.ic_mtrl_bulb,
                Helper.getResString(R.string.widget_attr_help_tooltip_text)));

        // Appearance
        specs.add(spec("android:elevation", Helper.getResString(R.string.widget_attr_label_elevation), GROUP_APPEARANCE, Kind.DIMEN,
                R.drawable.ic_kelivo_layers, Helper.getResString(R.string.widget_attr_help_elevation)));
        specs.add(spec("android:backgroundTint", Helper.getResString(R.string.widget_attr_label_background_tint), GROUP_APPEARANCE, Kind.COLOR,
                R.drawable.ic_mtrl_palette, Helper.getResString(R.string.widget_attr_help_background_tint)));

        // Size limits
        specs.add(spec("android:minWidth", Helper.getResString(R.string.widget_attr_label_min_width), GROUP_SIZE, Kind.DIMEN,
                R.drawable.ic_mtrl_width, Helper.getResString(R.string.widget_attr_help_min_width)));
        specs.add(spec("android:minHeight", Helper.getResString(R.string.widget_attr_label_min_height), GROUP_SIZE, Kind.DIMEN,
                R.drawable.ic_mtrl_height, Helper.getResString(R.string.widget_attr_help_min_height)));
        if (textView || imageView) {
            specs.add(spec("android:maxWidth", Helper.getResString(R.string.widget_attr_label_max_width), GROUP_SIZE, Kind.DIMEN,
                    R.drawable.ic_mtrl_width, Helper.getResString(R.string.widget_attr_help_max_width)));
            specs.add(spec("android:maxHeight", Helper.getResString(R.string.widget_attr_label_max_height), GROUP_SIZE, Kind.DIMEN,
                    R.drawable.ic_mtrl_height, Helper.getResString(R.string.widget_attr_help_max_height)));
        }

        if (textView) {
            specs.add(spec("android:fontFamily", Helper.getResString(R.string.widget_attr_label_font_family), GROUP_TEXT, Kind.FONT,
                    R.drawable.ic_mtrl_font, Helper.getResString(R.string.widget_attr_help_font_family)));
            specs.add(spec("android:textAllCaps", Helper.getResString(R.string.widget_attr_label_text_all_caps), GROUP_TEXT, Kind.BOOLEAN,
                    R.drawable.ic_mtrl_formattext, null));
            specs.add(spec("android:maxLines", Helper.getResString(R.string.widget_attr_label_max_lines), GROUP_TEXT, Kind.INT,
                    R.drawable.ic_mtrl_formattext, null));
            specs.add(spec("android:minLines", Helper.getResString(R.string.widget_attr_label_min_lines), GROUP_TEXT, Kind.INT,
                    R.drawable.ic_mtrl_formattext, null));
            specs.add(spec("android:ellipsize", Helper.getResString(R.string.widget_attr_label_ellipsize), GROUP_TEXT, Kind.ENUM,
                    R.drawable.ic_mtrl_formattext,
                    Helper.getResString(R.string.widget_attr_help_ellipsize),
                    "none", "start", "middle", "end", "marquee"));
            specs.add(spec("android:textAlignment", Helper.getResString(R.string.widget_attr_label_text_alignment), GROUP_TEXT, Kind.ENUM,
                    R.drawable.ic_mtrl_formattext, null,
                    "inherit", "gravity", "textStart", "textEnd", "center", "viewStart", "viewEnd"));
            specs.add(spec("android:letterSpacing", Helper.getResString(R.string.widget_attr_label_letter_spacing), GROUP_TEXT, Kind.FLOAT,
                    R.drawable.ic_mtrl_formattext, Helper.getResString(R.string.widget_attr_help_letter_spacing)));
            specs.add(spec("android:lineSpacingExtra", Helper.getResString(R.string.widget_attr_label_line_spacing_extra), GROUP_TEXT, Kind.DIMEN,
                    R.drawable.ic_mtrl_formattext, Helper.getResString(R.string.widget_attr_help_line_spacing_extra)));
            specs.add(spec("android:lineSpacingMultiplier", Helper.getResString(R.string.widget_attr_label_line_spacing_multiplier), GROUP_TEXT, Kind.FLOAT,
                    R.drawable.ic_mtrl_formattext, Helper.getResString(R.string.widget_attr_help_line_spacing_multiplier)));
            specs.add(spec("android:includeFontPadding", Helper.getResString(R.string.widget_attr_label_include_font_padding), GROUP_TEXT, Kind.BOOLEAN,
                    R.drawable.ic_mtrl_formattext, null));
            specs.add(spec("android:textIsSelectable", Helper.getResString(R.string.widget_attr_label_text_is_selectable), GROUP_TEXT, Kind.BOOLEAN,
                    R.drawable.ic_mtrl_formattext, null));
            specs.add(spec("android:autoLink", Helper.getResString(R.string.widget_attr_label_auto_link), GROUP_TEXT, Kind.FLAGS,
                    R.drawable.ic_mtrl_web,
                    Helper.getResString(R.string.widget_attr_help_auto_link),
                    "web", "email", "phone", "map", "all"));
            specs.add(spec("android:drawableStart", Helper.getResString(R.string.widget_attr_label_drawable_start), GROUP_TEXT, Kind.DRAWABLE,
                    R.drawable.ic_mtrl_image, null));
            specs.add(spec("android:drawableEnd", Helper.getResString(R.string.widget_attr_label_drawable_end), GROUP_TEXT, Kind.DRAWABLE,
                    R.drawable.ic_mtrl_image, null));
            specs.add(spec("android:drawableTop", Helper.getResString(R.string.widget_attr_label_drawable_top), GROUP_TEXT, Kind.DRAWABLE,
                    R.drawable.ic_mtrl_image, null));
            specs.add(spec("android:drawableBottom", Helper.getResString(R.string.widget_attr_label_drawable_bottom), GROUP_TEXT, Kind.DRAWABLE,
                    R.drawable.ic_mtrl_image, null));
            specs.add(spec("android:drawablePadding", Helper.getResString(R.string.widget_attr_label_drawable_padding), GROUP_TEXT, Kind.DIMEN,
                    R.drawable.ic_mtrl_image, Helper.getResString(R.string.widget_attr_help_drawable_padding)));
            specs.add(spec("android:drawableTint", Helper.getResString(R.string.widget_attr_label_drawable_tint), GROUP_TEXT, Kind.COLOR,
                    R.drawable.ic_mtrl_palette, null));
        }

        if (editText) {
            specs.add(spec("android:maxLength", Helper.getResString(R.string.widget_attr_label_max_length), GROUP_INPUT, Kind.INT,
                    R.drawable.ic_mtrl_edittext, null));
            specs.add(spec("android:autofillHints", Helper.getResString(R.string.widget_attr_label_autofill_hints), GROUP_INPUT, Kind.ENUM,
                    R.drawable.ic_mtrl_edittext,
                    Helper.getResString(R.string.widget_attr_help_autofill_hints),
                    "emailAddress", "password", "newPassword", "username", "name",
                    "phone", "postalAddress", "postalCode", "creditCardNumber"));
            specs.add(spec("android:importantForAutofill", Helper.getResString(R.string.widget_attr_label_important_for_autofill), GROUP_INPUT, Kind.ENUM,
                    R.drawable.ic_mtrl_edittext, null, "auto", "yes", "no"));
            specs.add(spec("android:selectAllOnFocus", Helper.getResString(R.string.widget_attr_label_select_all_on_focus), GROUP_INPUT, Kind.BOOLEAN,
                    R.drawable.ic_mtrl_edittext, null));
        }

        if (imageView) {
            specs.add(spec("android:tint", Helper.getResString(R.string.widget_attr_label_tint), GROUP_IMAGE, Kind.COLOR,
                    R.drawable.ic_mtrl_palette, null));
            specs.add(spec("android:adjustViewBounds", Helper.getResString(R.string.widget_attr_label_adjust_view_bounds), GROUP_IMAGE, Kind.BOOLEAN,
                    R.drawable.ic_mtrl_image,
                    Helper.getResString(R.string.widget_attr_help_adjust_view_bounds)));
        }

        if (info != null) {
            if (info.matchesType("CompoundButton")) {
                specs.add(spec("android:buttonTint", Helper.getResString(R.string.widget_attr_label_button_tint), GROUP_APPEARANCE, Kind.COLOR,
                        R.drawable.ic_mtrl_palette, null));
            }
            if (info.isExactType("Switch")) {
                specs.add(spec("android:thumbTint", Helper.getResString(R.string.widget_attr_label_thumb_tint), GROUP_APPEARANCE, Kind.COLOR,
                        R.drawable.ic_mtrl_palette, null));
                specs.add(spec("android:trackTint", Helper.getResString(R.string.widget_attr_label_track_tint), GROUP_APPEARANCE, Kind.COLOR,
                        R.drawable.ic_mtrl_palette, null));
            }
            if (info.isExactType("SeekBar") || info.isExactType("ProgressBar")) {
                specs.add(spec("android:progressTint", Helper.getResString(R.string.widget_attr_label_progress_tint), GROUP_APPEARANCE, Kind.COLOR,
                        R.drawable.ic_mtrl_palette, null));
                specs.add(spec("android:progressBackgroundTint", Helper.getResString(R.string.widget_attr_label_progress_background_tint), GROUP_APPEARANCE, Kind.COLOR,
                        R.drawable.ic_mtrl_palette, null));
            }
            if (info.isExactType("ProgressBar")) {
                specs.add(spec("android:indeterminateTint", Helper.getResString(R.string.widget_attr_label_indeterminate_tint), GROUP_APPEARANCE, Kind.COLOR,
                        R.drawable.ic_mtrl_palette, null));
            }
            if (info.isExactType("SeekBar")) {
                specs.add(spec("android:thumbTint", Helper.getResString(R.string.widget_attr_label_thumb_tint), GROUP_APPEARANCE, Kind.COLOR,
                        R.drawable.ic_mtrl_palette, null));
                specs.add(spec("android:min", Helper.getResString(R.string.widget_attr_label_min), GROUP_BEHAVIOR, Kind.INT,
                        R.drawable.ic_mtrl_seekbar, Helper.getResString(R.string.widget_attr_help_min)));
            }
            if (info.matchesType("LinearLayout")) {
                specs.add(spec("android:baselineAligned", Helper.getResString(R.string.widget_attr_label_baseline_aligned), GROUP_CONTAINER, Kind.BOOLEAN,
                        R.drawable.ic_mtrl_view_horizontal,
                        Helper.getResString(R.string.widget_attr_help_baseline_aligned)));
                specs.add(spec("android:divider", Helper.getResString(R.string.widget_attr_label_divider), GROUP_CONTAINER, Kind.DRAWABLE,
                        R.drawable.ic_mtrl_view_horizontal, null));
                specs.add(spec("android:showDividers", Helper.getResString(R.string.widget_attr_label_show_dividers), GROUP_CONTAINER, Kind.FLAGS,
                        R.drawable.ic_mtrl_view_horizontal, null,
                        "none", "beginning", "middle", "end"));
                specs.add(spec("android:dividerPadding", Helper.getResString(R.string.widget_attr_label_divider_padding), GROUP_CONTAINER, Kind.DIMEN,
                        R.drawable.ic_mtrl_view_horizontal, null));
            }
            if (info.matchesType("ScrollView") || info.matchesType("HorizontalScrollView")
                    || bean.type == ViewBean.VIEW_TYPE_LAYOUT_VSCROLLVIEW
                    || bean.type == ViewBean.VIEW_TYPE_LAYOUT_HSCROLLVIEW) {
                specs.add(spec("android:fillViewport", Helper.getResString(R.string.widget_attr_label_fill_viewport), GROUP_CONTAINER, Kind.BOOLEAN,
                        R.drawable.ic_mtrl_swap_vertical,
                        Helper.getResString(R.string.widget_attr_help_fill_viewport)));
            }
            if (viewGroup || info.isExactType("ListView") || info.isExactType("GridView")
                    || info.isExactType("RecyclerView")) {
                specs.add(spec("android:clipToPadding", Helper.getResString(R.string.widget_attr_label_clip_to_padding), GROUP_CONTAINER, Kind.BOOLEAN,
                        R.drawable.ic_mtrl_view_horizontal,
                        Helper.getResString(R.string.widget_attr_help_clip_to_padding)));
                specs.add(spec("android:clipChildren", Helper.getResString(R.string.widget_attr_label_clip_children), GROUP_CONTAINER, Kind.BOOLEAN,
                        R.drawable.ic_mtrl_view_horizontal, null));
                specs.add(spec("android:animateLayoutChanges", Helper.getResString(R.string.widget_attr_label_animate_layout_changes), GROUP_CONTAINER, Kind.BOOLEAN,
                        R.drawable.ic_mtrl_view_horizontal, null));
            }
            if (info.matchesType("ScrollView") || info.matchesType("HorizontalScrollView")
                    || info.isExactType("ListView") || info.isExactType("GridView")
                    || info.isExactType("RecyclerView")
                    || bean.type == ViewBean.VIEW_TYPE_LAYOUT_VSCROLLVIEW
                    || bean.type == ViewBean.VIEW_TYPE_LAYOUT_HSCROLLVIEW) {
                specs.add(spec("android:scrollbars", Helper.getResString(R.string.widget_attr_label_scrollbars), GROUP_CONTAINER, Kind.ENUM,
                        R.drawable.ic_mtrl_swap_vertical, null,
                        "none", "vertical", "horizontal"));
                specs.add(spec("android:overScrollMode", Helper.getResString(R.string.widget_attr_label_over_scroll_mode), GROUP_CONTAINER, Kind.ENUM,
                        R.drawable.ic_mtrl_swap_vertical, null,
                        "always", "ifContentScrolls", "never"));
            }
        }

        addConstraintParams(bean, specs);
        return specs;
    }

    private static void addConstraintParams(@NonNull ViewBean bean, @NonNull List<Spec> specs) {
        if (bean.parentType == ViewBeans.VIEW_TYPE_LAYOUT_CONSTRAINTLAYOUT) {
            specs.add(layoutSpec("app:layout_constraintHorizontal_bias", Helper.getResString(R.string.widget_attr_label_constraint_horizontal_bias), Kind.FLOAT,
                    R.drawable.ic_mtrl_view_relative,
                    Helper.getResString(R.string.widget_attr_help_constraint_horizontal_bias)));
            specs.add(layoutSpec("app:layout_constraintVertical_bias", Helper.getResString(R.string.widget_attr_label_constraint_vertical_bias), Kind.FLOAT,
                    R.drawable.ic_mtrl_view_relative,
                    Helper.getResString(R.string.widget_attr_help_constraint_vertical_bias)));
            specs.add(layoutSpec("app:layout_constraintDimensionRatio", Helper.getResString(R.string.widget_attr_label_constraint_dimension_ratio), Kind.TEXT,
                    R.drawable.ic_mtrl_view_relative,
                    Helper.getResString(R.string.widget_attr_help_constraint_dimension_ratio)));
            specs.add(layoutSpec("app:layout_constraintHorizontal_chainStyle", Helper.getResString(R.string.widget_attr_label_constraint_horizontal_chain_style), Kind.ENUM,
                    R.drawable.ic_mtrl_view_relative,
                    Helper.getResString(R.string.widget_attr_help_constraint_horizontal_chain_style), "spread", "spread_inside", "packed"));
            specs.add(layoutSpec("app:layout_constraintVertical_chainStyle", Helper.getResString(R.string.widget_attr_label_constraint_vertical_chain_style), Kind.ENUM,
                    R.drawable.ic_mtrl_view_relative,
                    Helper.getResString(R.string.widget_attr_help_constraint_vertical_chain_style), "spread", "spread_inside", "packed"));
            specs.add(layoutSpec("app:layout_constraintWidth_percent", Helper.getResString(R.string.widget_attr_label_constraint_width_percent), Kind.FLOAT,
                    R.drawable.ic_mtrl_width, Helper.getResString(R.string.widget_attr_help_constraint_width_percent)));
            specs.add(layoutSpec("app:layout_constraintHeight_percent", Helper.getResString(R.string.widget_attr_label_constraint_height_percent), Kind.FLOAT,
                    R.drawable.ic_mtrl_height, Helper.getResString(R.string.widget_attr_help_constraint_height_percent)));
        }
    }
}
