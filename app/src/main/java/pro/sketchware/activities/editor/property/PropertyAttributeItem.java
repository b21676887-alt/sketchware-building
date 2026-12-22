package pro.sketchware.activities.editor.property;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.text.InputType;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.EditText;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserFactory;

import java.io.File;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import pro.sketchware.R;
import pro.sketchware.beans.ProjectFileBean;
import pro.sketchware.beans.ViewBean;
import pro.sketchware.core.callback.PropertyChangedCallback;
import pro.sketchware.core.project.ProjectDataManager;
import pro.sketchware.core.project.SketchwarePaths;
import pro.sketchware.core.resources.StringResourceResolver;
import pro.sketchware.util.FileUtil;
import pro.sketchware.util.Helper;
import pro.sketchware.util.UIHelper;
import pro.sketchware.util.ViewUtil;
import pro.sketchware.widgets.ColorPickerDialog;

/**
 * Property row for one {@link WidgetAttributes.Spec}: shows the current value and edits it with the
 * dialog that fits the attribute (choices, flags, number, dimension, color, drawable, font or layout).
 * The value is written to the bean by {@link ViewPropertyItems} when it applies the panel.
 */
@SuppressLint("ViewConstructor")
public class PropertyAttributeItem extends RelativeLayout implements View.OnClickListener {

    private static final Pattern DIMEN = Pattern.compile(
            "-?\\d+(\\.\\d+)?(dp|sp|px|in|mm|pt)|@dimen/[A-Za-z0-9_.]+|\\?attr/[A-Za-z0-9_.]+");
    private static final String NOT_SET = "Not set";

    private WidgetAttributes.Spec spec;
    private String scId;
    private ViewBean bean;
    private String value = "";
    private boolean dirty;

    private TextView tvName;
    private TextView tvValue;
    private ImageView imgLeftIcon;
    private View propertyItem;
    private View propertyMenuItem;
    private PropertyChangedCallback valueChangeListener;

    public PropertyAttributeItem(Context context) {
        super(context);
        ViewUtil.inflateLayoutInto(context, this, R.layout.property_selector_item);
        tvName = findViewById(R.id.tv_name);
        tvValue = findViewById(R.id.tv_value);
        imgLeftIcon = findViewById(R.id.img_left_icon);
        propertyItem = findViewById(R.id.property_item);
        propertyMenuItem = findViewById(R.id.property_menu_item);
    }

    public void setSpec(@NonNull WidgetAttributes.Spec spec, @NonNull String scId) {
        boolean sameLook = this.spec != null && this.spec.icon == spec.icon && this.spec.label.equals(spec.label);
        this.spec = spec;
        this.scId = scId;
        setTag(spec.key());

        if (sameLook) return;
        tvName.setText(spec.label);
        imgLeftIcon.setImageResource(spec.icon);
        View menuIcon = findViewById(R.id.img_icon);
        View menuTitle = findViewById(R.id.tv_title);
        if (menuIcon instanceof ImageView iv) iv.setImageResource(spec.icon);
        if (menuTitle instanceof TextView tv) tv.setText(spec.label);
    }

    public WidgetAttributes.Spec getSpec() {
        return spec;
    }

    public String getKey() {
        return spec != null ? spec.key() : "";
    }

    /** Reads the current value from the bean (parentAttributes or inject). */
    public void setBean(@NonNull ViewBean bean) {
        this.bean = bean;
        dirty = false;
        showValue(readValue(bean));
    }

    @NonNull
    private String readValue(@NonNull ViewBean target) {
        if (spec == null) return "";
        if (spec.layoutParam) {
            if (target.parentAttributes == null) return "";
            String raw = target.parentAttributes.get(spec.name);
            return raw == null ? "" : raw;
        }
        String raw = parseInject(target.inject).get(spec.name);
        return raw == null ? "" : raw;
    }

    private void showValue(@NonNull String raw) {
        value = raw;
        String display = raw;
        if (spec != null && spec.kind == WidgetAttributes.Kind.STRING && raw.startsWith("@string/")) {
            String resolved = resolveStringRef(raw.substring("@string/".length()));
            if (resolved != null) display = resolved;
        }
        tvValue.setText(display.isEmpty() ? NOT_SET : display);
        View subtitleView = findViewById(R.id.tv_sub_title);
        if (subtitleView instanceof TextView subtitle) {
            subtitle.setVisibility(display.isEmpty() ? GONE : VISIBLE);
            subtitle.setText(display);
        }
    }

    public boolean isDirty() {
        return dirty;
    }

    public void clearDirty() {
        dirty = false;
    }

    /** Writes the edited value into {@code target}. */
    public void applyTo(@NonNull ViewBean target) {
        if (!dirty || spec == null) return;
        String newValue = value;
        if (spec.layoutParam) {
            if (target.parentAttributes == null) target.parentAttributes = new HashMap<>();
            if (newValue.isEmpty()) {
                target.parentAttributes.remove(spec.name);
            } else {
                target.parentAttributes.put(spec.name, newValue);
            }
        } else {
            LinkedHashMap<String, String> attrs = parseInject(target.inject);
            if (newValue.isEmpty()) {
                attrs.remove(spec.name);
            } else {
                attrs.put(spec.name, newValue);
            }
            target.inject = serializeInject(attrs);
        }
        dirty = false;
    }

    public void setOnPropertyValueChangeListener(PropertyChangedCallback listener) {
        valueChangeListener = listener;
    }

    public void setOrientationItem(int orientation) {
        if (orientation == LinearLayout.HORIZONTAL) {
            propertyItem.setVisibility(GONE);
            propertyMenuItem.setVisibility(VISIBLE);
            propertyItem.setOnClickListener(null);
            propertyMenuItem.setOnClickListener(this);
        } else {
            propertyItem.setVisibility(VISIBLE);
            propertyMenuItem.setVisibility(GONE);
            propertyItem.setOnClickListener(this);
            propertyMenuItem.setOnClickListener(null);
        }
    }

    @Override
    public void onClick(View v) {
        if (UIHelper.isClickThrottled() || spec == null) return;
        switch (spec.kind) {
            case ENUM -> showChoices(spec.options != null ? spec.options : new String[0]);
            case BOOLEAN -> showChoices(new String[]{"true", "false"});
            case FLAGS -> showFlags();
            case COLOR -> showColorPicker(v);
            case DRAWABLE -> showChoices(projectDrawables());
            case FONT -> showChoices(fonts());
            case LAYOUT -> showChoices(projectLayouts());
            default -> showInput();
        }
    }

    private void commit(@NonNull String newValue) {
        value = newValue.trim();
        dirty = true;
        showValue(value);
        if (valueChangeListener != null && spec != null) {
            valueChangeListener.onPropertyChanged(spec.key(), value);
        }
    }

    private MaterialAlertDialogBuilder dialog() {
        return new MaterialAlertDialogBuilder(getContext())
                .setTitle(spec.label)
                .setIcon(spec.icon);
    }

    private void showChoices(@NonNull String[] options) {
        View root = LayoutInflater.from(getContext()).inflate(R.layout.property_popup_selector_single, null, false);
        TextView help = root.findViewById(R.id.desc);
        if (help != null) {
            help.setText(spec.help == null ? "" : spec.help);
            help.setVisibility(spec.help == null ? GONE : VISIBLE);
        }
        RadioGroup group = root.findViewById(R.id.rg_content);
        String[] items = new String[options.length + 1];
        items[0] = NOT_SET;
        System.arraycopy(options, 0, items, 1, options.length);

        var alert = dialog()
                .setView(root)
                .setNegativeButton(R.string.common_word_cancel, null)
                .create();

        for (int i = 0; i < items.length; i++) {
            RadioButton button = new RadioButton(getContext());
            button.setText(items[i]);
            button.setId(View.generateViewId());
            boolean selected = (i == 0) ? value.isEmpty() : items[i].equals(value);
            group.addView(button);
            button.setChecked(selected);
            int index = i;
            button.setOnClickListener(b -> {
                commit(index == 0 ? "" : options[index - 1]);
                alert.dismiss();
            });
        }
        alert.show();
    }

    private void showFlags() {
        String[] options = spec.options != null ? spec.options : new String[0];
        boolean[] checked = new boolean[options.length];
        List<String> current = List.of(value.split("\\|"));
        for (int i = 0; i < options.length; i++) {
            checked[i] = current.contains(options[i]);
        }
        dialog().setMultiChoiceItems(options, checked, (d, which, isChecked) -> checked[which] = isChecked)
                .setPositiveButton(R.string.common_word_save, (d, w) -> {
                    StringBuilder joined = new StringBuilder();
                    for (int i = 0; i < options.length; i++) {
                        if (!checked[i]) continue;
                        if (joined.length() > 0) joined.append('|');
                        joined.append(options[i]);
                    }
                    commit(joined.toString());
                })
                .setNeutralButton(NOT_SET, (d, w) -> commit(""))
                .setNegativeButton(R.string.common_word_cancel, null)
                .show();
    }

    private void showInput() {
        View root = LayoutInflater.from(getContext()).inflate(R.layout.property_popup_input_text, null, false);
        TextInputLayout layout = root.findViewById(R.id.ti_input);
EditText input = root.findViewById(R.id.ed_input);
        View autoLayout = root.findViewById(R.id.ti_auto_complete_input);
        if (autoLayout != null) autoLayout.setVisibility(GONE);

        input.setText(value);
        switch (spec.kind) {
            case INT -> input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_SIGNED);
            case FLOAT -> input.setInputType(InputType.TYPE_CLASS_NUMBER
                    | InputType.TYPE_NUMBER_FLAG_DECIMAL | InputType.TYPE_NUMBER_FLAG_SIGNED);
            case DIMEN -> layout.setSuffixText(null);
            default -> input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        }

        var alert = dialog()
                .setView(root)
                .setPositiveButton(R.string.common_word_save, null)
                .setNeutralButton(NOT_SET, (d, w) -> commit(""))
                .setNegativeButton(R.string.common_word_cancel, null)
                .create();

        alert.setOnShowListener(d -> alert.getButton(android.content.DialogInterface.BUTTON_POSITIVE)
                .setOnClickListener(b -> {
                    String text = Helper.getText(input).trim();
                    String error = validate(text);
                    if (error != null) {
                        layout.setError(error);
                        return;
                    }
                    commit(text);
                    alert.dismiss();
                }));
        alert.show();
    }

    @Nullable
    private String validate(@NonNull String text) {
        if (text.isEmpty()) return null;
        switch (spec.kind) {
            case DIMEN -> {
                if (text.matches("-?\\d+(\\.\\d+)?")) return "Add a unit, e.g. " + text + "dp";
                return DIMEN.matcher(text).matches() ? null : "Use a dimension like 8dp or 14sp";
            }
            case INT -> {
                try {
                    Integer.parseInt(text);
                    return null;
                } catch (NumberFormatException e) {
                    return "Enter a whole number";
                }
            }
            case FLOAT -> {
                try {
                    Float.parseFloat(text);
                    return null;
                } catch (NumberFormatException e) {
                    return "Enter a number, e.g. 0.5";
                }
            }
            default -> {
                return null;
            }
        }
    }

    private void showColorPicker(View anchor) {
        if (!(getContext() instanceof Activity activity)) return;
        String current = value.isEmpty() ? "#FF000000" : value;
        ColorPickerDialog picker = new ColorPickerDialog(activity, current, false, false, scId);
        picker.setColorPickerCallback(new ColorPickerDialog.OnColorPickedListener() {
            @Override
            public void onColorPicked(int color) {
                commit(String.format("#%08X", color));
            }

            @Override
            public void onResourceColorPicked(String color, int i2) {
                if (color != null && !color.isEmpty()) {
                    commit(color.startsWith("@color/") || color.startsWith("?") ? color : "@color/" + color);
                } else {
                    commit(String.format("#%08X", i2));
                }
            }
        });
        picker.showAtLocation(anchor, Gravity.CENTER, 0, 0);
    }

    @NonNull
    private String[] projectLayouts() {
        List<String> layouts = new ArrayList<>();
        try {
            for (ProjectFileBean file : ProjectDataManager.getFileManager(scId).getActivities()) {
                layouts.add("@layout/" + file.getXmlName().replace(".xml", ""));
            }
            for (ProjectFileBean file : ProjectDataManager.getFileManager(scId).getCustomViews()) {
                layouts.add("@layout/" + file.getXmlName().replace(".xml", ""));
            }
        } catch (Exception ignored) {
        }
        return layouts.toArray(new String[0]);
    }

    @NonNull
    private String[] projectDrawables() {
        List<String> names = new ArrayList<>();
        try {
            for (String name : ProjectDataManager.getResourceManager(scId).getImageNames()) {
                if (name != null && !name.isEmpty() && !"NONE".equals(name) && !"default_image".equals(name)) {
                    names.add("@drawable/" + name.replace(".9", ""));
                }
            }
        } catch (Exception ignored) {
        }
        return names.toArray(new String[0]);
    }

    @NonNull
    private String[] fonts() {
        List<String> fonts = new ArrayList<>(List.of("sans-serif", "sans-serif-medium", "sans-serif-light",
                "sans-serif-thin", "sans-serif-black", "sans-serif-condensed", "serif", "monospace", "cursive"));
        try {
            ArrayList<String> files = new ArrayList<>();
            FileUtil.listDir(SketchwarePaths.getProjectResourcePath(scId) + File.separator + "font", files);
            for (String path : files) {
                String name = new File(path).getName();
                int dot = name.lastIndexOf('.');
                fonts.add("@font/" + (dot > 0 ? name.substring(0, dot) : name));
            }
        } catch (Exception ignored) {
        }
        return fonts.toArray(new String[0]);
    }

    @Nullable
    private String resolveStringRef(@NonNull String key) {
        try {
            String path = SketchwarePaths.getProjectResourceValuesFilePath(scId, "strings.xml");
            ArrayList<HashMap<String, Object>> list = new ArrayList<>();
            new StringResourceResolver().convertXmlStringsToListMap(FileUtil.readFileIfExist(path), list);
            for (HashMap<String, Object> item : list) {
                if (key.equals(String.valueOf(item.get("key")))) {
                    return String.valueOf(item.get("text"));
                }
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private static LinkedHashMap<String, String> parseInject(@Nullable String inject) {
        LinkedHashMap<String, String> attributes = new LinkedHashMap<>();
        if (inject == null || inject.trim().isEmpty()) return attributes;
        try {
            XmlPullParserFactory factory = XmlPullParserFactory.newInstance();
            XmlPullParser parser = factory.newPullParser();
            parser.setInput(new StringReader("<tag " + inject + "></tag>"));
            int eventType = parser.getEventType();
            while (eventType != XmlPullParser.END_DOCUMENT) {
                if (eventType == XmlPullParser.START_TAG) {
                    for (int i = 0; i < parser.getAttributeCount(); i++) {
                        attributes.put(parser.getAttributeName(i), parser.getAttributeValue(i));
                    }
                }
                eventType = parser.next();
            }
        } catch (Exception ignored) {
        }
        return attributes;
    }

    private static String serializeInject(Map<String, String> attributes) {
        return attributes.entrySet().stream()
                .map(entry -> entry.getKey() + "=\"" + entry.getValue() + "\"")
                .collect(Collectors.joining("\n"));
    }
}
