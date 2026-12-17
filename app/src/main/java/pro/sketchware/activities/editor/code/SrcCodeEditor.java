package pro.sketchware.activities.editor.code;

import static pro.sketchware.util.GsonUtils.getGson;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.content.res.AppCompatResources;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.gson.JsonSyntaxException;

import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;

import io.github.rosemoe.sora.lang.Language;
import io.github.rosemoe.sora.langs.java.JavaLanguage;
import io.github.rosemoe.sora.langs.textmate.TextMateColorScheme;
import io.github.rosemoe.sora.widget.CodeEditor;
import io.github.rosemoe.sora.widget.component.EditorAutoCompletion;
import io.github.rosemoe.sora.widget.schemes.EditorColorScheme;
import io.github.rosemoe.sora.widget.schemes.SchemeDarcula;
import io.github.rosemoe.sora.widget.schemes.SchemeVS2019;
import io.noties.markwon.Markwon;
import pro.sketchware.R;
import pro.sketchware.activities.base.BaseAppCompatActivity;
import pro.sketchware.activities.preview.LayoutPreviewActivity;

import pro.sketchware.activities.chat.port.VoidPortAiAutocompleteLanguage;
import pro.sketchware.core.codegen.ComponentCodeGenerator;
import pro.sketchware.core.project.SketchwarePaths;
import pro.sketchware.databinding.CodeEditorHsBinding;
import pro.sketchware.lib.code_editor.CodeEditorColorSchemes;
import pro.sketchware.lib.code_editor.CodeEditorLanguages;
import pro.sketchware.lib.code_editor.CodeEditorPreferences;
import pro.sketchware.network.AiProviderService;
import pro.sketchware.util.EditorUtils;
import pro.sketchware.util.FileUtil;
import pro.sketchware.util.Helper;
import pro.sketchware.util.SketchwareUtil;
import pro.sketchware.util.ThemeUtils;
import pro.sketchware.util.UI;
import pro.sketchware.util.XmlUtil;

public class SrcCodeEditor extends BaseAppCompatActivity {
    public static final String FLAG_FROM_ANDROID_MANIFEST = "from_android_manifest";
    public static int languageId;
    private CodeEditorPreferences editorPrefs;
    private String beforeContent = "";
    private CodeEditorHsBinding binding;
    private boolean fromAndroidManifest;
    private String scId;
    private String activityName;
    private String title;

    public static void selectTheme(CodeEditor ed, int which) {
        CodeEditorPreferences.applyTheme(ed, which);
    }

    public static void selectLanguage(CodeEditor ed, int which) {
        switch (which) {
            default:
            case 0:
                ed.setEditorLanguage(new JavaLanguage());
                languageId = 0;
                break;

            case 1:
                ed.setEditorLanguage(CodeEditorLanguages.loadTextMateLanguage(CodeEditorLanguages.SCOPE_NAME_KOTLIN));
                languageId = 1;
                break;

            case 2:
                ed.setEditorLanguage(CodeEditorLanguages.loadTextMateLanguage(CodeEditorLanguages.SCOPE_NAME_XML));
                languageId = 2;
                break;

            case 3:
                ed.setEditorLanguage(CodeEditorLanguages.loadTextMateLanguage(CodeEditorLanguages.SCOPE_NAME_JSON));
                languageId = 3;
                break;

            case 4:
                ed.setEditorLanguage(CodeEditorLanguages.loadTextMateLanguage(CodeEditorLanguages.SCOPE_NAME_GROOVY));
                languageId = 4;
                break;

            case 5:
                ed.setEditorLanguage(CodeEditorLanguages.loadTextMateLanguage(CodeEditorLanguages.SCOPE_NAME_KOTLIN));
                languageId = 5;
                break;

            case 6:
                ed.setEditorLanguage(CodeEditorLanguages.loadTextMateLanguage(CodeEditorLanguages.SCOPE_NAME_C));
                languageId = 6;
                break;

            case 7:
                ed.setEditorLanguage(CodeEditorLanguages.loadTextMateLanguage(CodeEditorLanguages.SCOPE_NAME_CPP));
                languageId = 7;
                break;

            case 8:
                ed.setEditorLanguage(CodeEditorLanguages.loadTextMateLanguage(CodeEditorLanguages.SCOPE_NAME_SHELL));
                languageId = 8;
                break;

            case 9:
                ed.setEditorLanguage(CodeEditorLanguages.loadTextMateLanguage(CodeEditorLanguages.SCOPE_NAME_CMAKE));
                languageId = 9;
                break;

            case 10:
                ed.setEditorLanguage(CodeEditorLanguages.loadTextMateLanguage(CodeEditorLanguages.SCOPE_NAME_MARKDOWN));
                languageId = 10;
                break;

            case 11:
                ed.setEditorLanguage(CodeEditorLanguages.loadTextMateLanguage(CodeEditorLanguages.SCOPE_NAME_PROPERTIES));
                languageId = 11;
                break;
        }
    }

    public static String prettifyXml(String xml, int indentAmount, Intent extras) {
        if (xml == null || xml.trim().isEmpty()) return xml;

        try {
            DocumentBuilderFactory factory = XmlUtil.newSecureDocumentBuilderFactory();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new InputSource(
                    new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8))));
            document.normalize();

            XPath xPath = XPathFactory.newInstance().newXPath();
            NodeList nodeList = (NodeList) xPath.evaluate(
                    "//text()[normalize-space()='']", document, XPathConstants.NODESET);
            for (int i = 0; i < nodeList.getLength(); ++i) {
                Node node = nodeList.item(i);
                node.getParentNode().removeChild(node);
            }

            Transformer transformer = TransformerFactory.newInstance().newTransformer();
            transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount",
                    String.valueOf(indentAmount));

            boolean omitXmlDecl = extras != null && extras.hasExtra("disableHeader");
            if (omitXmlDecl) {
                transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
            }

            StringWriter writer = new StringWriter();
            transformer.transform(new DOMSource(document), new StreamResult(writer));
            String result = writer.toString();

            if (!omitXmlDecl && result.startsWith("<?xml")) {
                int endOfDecl = result.indexOf("?>");
                if (endOfDecl != -1 && endOfDecl + 2 < result.length()
                        && result.charAt(endOfDecl + 2) != '\n') {
                    result = result.substring(0, endOfDecl + 2) + "\n"
                            + result.substring(endOfDecl + 2);
                }
            }

            String[] lines = result.split("\n");
            StringBuilder formatted = new StringBuilder();
            for (String line : lines) {
                String trimmed = line.trim();

                if (trimmed.startsWith("<") && !trimmed.startsWith("<?")
                        && !trimmed.startsWith("<!") && trimmed.contains(" ")
                        && !trimmed.startsWith("</")) {

                    int indentBase = line.indexOf('<');
                    String baseIndent = " ".repeat(Math.max(0, indentBase));
                    String attrIndent = baseIndent + "    "; // 4-space attribute indent

                    boolean selfClosing = trimmed.endsWith("/>");
                    int tagEnd = trimmed.indexOf(' ');

                    if (tagEnd > 0) {
                        String tagName = trimmed.substring(1, tagEnd);
                        String attrPart = trimmed.substring(tagEnd + 1)
                                .replaceAll("/?>$", "").trim();
                        String[] attrs = attrPart.split("\\s+(?=[^=]+\\=)");

                        formatted.append(baseIndent).append("<").append(tagName).append("\n");
                        for (String attr : attrs) {
                            formatted.append(attrIndent).append(attr.trim()).append("\n");
                        }

                        int lastNewline = formatted.lastIndexOf("\n");
                        if (lastNewline != -1) {
                            formatted.delete(lastNewline, formatted.length());
                        }

                        formatted.append(selfClosing ? " />" : ">").append("\n");
                    } else {
                        formatted.append(line).append("\n");
                    }
                } else {
                    formatted.append(line).append("\n");
                }
            }

            return formatted.toString().trim();

        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Adds a specified amount of tabs.
     */
    public static void appendTabs(StringBuilder code, int tabAmount) {
        for (int i = 0; i < tabAmount; ++i) {
            code.append('\t');
        }
    }

    public static void showSwitchThemeDialog(Activity activity, CodeEditor codeEditor, DialogInterface.OnClickListener listener) {
        int currentTheme = CodeEditorPreferences.detectThemeIndex(codeEditor);
        new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.code_editor_select_theme)
                .setSingleChoiceItems(CodeEditorPreferences.THEME_NAMES, currentTheme, listener)
                .setNegativeButton(R.string.common_word_cancel, null)
                .show();
    }

    public static void showSwitchLanguageDialog(Activity activity, CodeEditor codeEditor, DialogInterface.OnClickListener listener) {
        CharSequence[] languagesList = {
                "Java",                 // 0
                "Kotlin",               // 1
                "XML",                  // 2
                "JSON",                 // 3
                "Gradle (Groovy)",      // 4
                "Gradle Kotlin DSL",    // 5
                "C",                    // 6
                "C++",                  // 7
                "Shell Script",         // 8
                "CMake",                // 9
                "Markdown",             // 10
                "Properties",           // 11
        };

        new MaterialAlertDialogBuilder(activity)
                .setTitle(R.string.code_editor_select_language)
                .setSingleChoiceItems(languagesList, languageId, listener)
                .setNegativeButton(R.string.common_word_cancel, null)
                .show();
    }

    private void applyXmlLanguageAndScheme() {
        binding.editor.setEditorLanguage(CodeEditorLanguages.loadTextMateLanguage(CodeEditorLanguages.SCOPE_NAME_XML));
        if (ThemeUtils.isDarkThemeEnabled(getApplicationContext())) {
            binding.editor.setColorScheme(CodeEditorColorSchemes.loadTextMateColorScheme(CodeEditorColorSchemes.THEME_DRACULA));
        } else {
            binding.editor.setColorScheme(CodeEditorColorSchemes.loadTextMateColorScheme(CodeEditorColorSchemes.THEME_GITHUB));
        }
        languageId = 2;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        enableEdgeToEdgeNoContrast();
        super.onCreate(savedInstanceState);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (beforeContent.equals(binding.editor.getText().toString())) {
                    finish();
                } else {
                    MaterialAlertDialogBuilder dialog = new MaterialAlertDialogBuilder(SrcCodeEditor.this);
                    dialog.setIcon(R.drawable.ic_warning_96dp);
                    dialog.setTitle(Helper.getResString(R.string.common_word_warning));
                    dialog.setMessage(Helper.getResString(R.string.src_code_editor_unsaved_changes_dialog_warning_message));
                    dialog.setPositiveButton(Helper.getResString(R.string.common_word_exit), (v, which) -> {
                        v.dismiss();
                        finish();
                    });
                    dialog.setNegativeButton(Helper.getResString(R.string.common_word_cancel), null);
                    dialog.show();
                }
            }
        });

        binding = CodeEditorHsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        fromAndroidManifest = getIntent().getBooleanExtra(FLAG_FROM_ANDROID_MANIFEST, false);
        title = getIntent().getStringExtra("title");
        scId = getIntent().getStringExtra("sc_id");
        activityName = getIntent().getStringExtra("activity_name");

        binding.editor.setTypefaceText(EditorUtils.getTypeface(this));

        if (fromAndroidManifest) {
            String filePath = SketchwarePaths.getAndroidManifestActivitiesComponentsPath(scId);
            if (FileUtil.isExistFile(filePath)) {
                ArrayList<HashMap<String, Object>> activityComponents;
                try {
                    activityComponents = getGson()
                            .fromJson(FileUtil.readFile(filePath), Helper.TYPE_MAP_LIST);
                } catch (JsonSyntaxException e) {
                    activityComponents = new ArrayList<>();
                }
                for (int i = 0; i < activityComponents.size(); i++) {
                    Object name = activityComponents.get(i).get("name");
                    if (name != null && activityName != null && activityName.equals(name)) {
                        Object valueObj = activityComponents.get(i).get("value");
                        beforeContent = valueObj != null ? valueObj.toString() : "";
                    }
                }
            }
        }

        if (!fromAndroidManifest) {
            beforeContent = FileUtil.readFile(getIntent().getStringExtra("content"));
        }
        binding.editor.setText(beforeContent);

        final String lower = title != null ? title.toLowerCase(Locale.ROOT) : "";
        String languageName = "java";

        if (fromAndroidManifest) {
            applyXmlLanguageAndScheme();
            languageName = "xml";
        } else if (lower.endsWith(".java")) {
            binding.editor.setEditorLanguage(new JavaLanguage());
            languageId = 0;
            languageName = "java";
        } else if (lower.endsWith(".gradle.kts")) {
            binding.editor.setEditorLanguage(CodeEditorLanguages.loadTextMateLanguage(CodeEditorLanguages.SCOPE_NAME_KOTLIN));
            binding.editor.setColorScheme(CodeEditorColorSchemes.loadTextMateColorScheme(CodeEditorColorSchemes.THEME_DRACULA));
            languageId = 5;
            languageName = "kotlin";
        } else if (lower.endsWith(".kt") || lower.endsWith(".kts")) {
            binding.editor.setEditorLanguage(CodeEditorLanguages.loadTextMateLanguage(CodeEditorLanguages.SCOPE_NAME_KOTLIN));
            binding.editor.setColorScheme(CodeEditorColorSchemes.loadTextMateColorScheme(CodeEditorColorSchemes.THEME_DRACULA));
            languageId = 1;
            languageName = "kotlin";
        } else if (lower.endsWith(".xml")) {
            applyXmlLanguageAndScheme();
            languageName = "xml";
        } else if (lower.endsWith(".json")) {
            binding.editor.setEditorLanguage(CodeEditorLanguages.loadTextMateLanguage(CodeEditorLanguages.SCOPE_NAME_JSON));
            languageId = 3;
            languageName = "json";
        } else if (lower.endsWith(".gradle")) {
            binding.editor.setEditorLanguage(CodeEditorLanguages.loadTextMateLanguage(CodeEditorLanguages.SCOPE_NAME_GROOVY));
            languageId = 4;
            languageName = "groovy";
        } else if (lower.endsWith(".c")) {
            binding.editor.setEditorLanguage(CodeEditorLanguages.loadTextMateLanguage(CodeEditorLanguages.SCOPE_NAME_C));
            languageId = 6;
            languageName = "c";
        } else if (lower.endsWith(".cpp") || lower.endsWith(".cc") || lower.endsWith(".cxx")
                || lower.endsWith(".h") || lower.endsWith(".hxx") || lower.endsWith(".hpp")) {
            binding.editor.setEditorLanguage(CodeEditorLanguages.loadTextMateLanguage(CodeEditorLanguages.SCOPE_NAME_CPP));
            languageId = 7;
            languageName = "cpp";
        } else if (lower.endsWith(".sh")) {
            binding.editor.setEditorLanguage(CodeEditorLanguages.loadTextMateLanguage(CodeEditorLanguages.SCOPE_NAME_SHELL));
            languageId = 8;
            languageName = "shell";
        } else if (lower.endsWith(".cmake")) {
            binding.editor.setEditorLanguage(CodeEditorLanguages.loadTextMateLanguage(CodeEditorLanguages.SCOPE_NAME_CMAKE));
            languageId = 9;
            languageName = "cmake";
        } else if (lower.endsWith(".md")) {
            binding.editor.setEditorLanguage(CodeEditorLanguages.loadTextMateLanguage(CodeEditorLanguages.SCOPE_NAME_MARKDOWN));
            languageId = 10;
            languageName = "markdown";
        } else if (lower.endsWith(".properties")) {
            binding.editor.setEditorLanguage(CodeEditorLanguages.loadTextMateLanguage(CodeEditorLanguages.SCOPE_NAME_PROPERTIES));
            languageId = 11;
            languageName = "properties";
        } else {
            languageId = 0;
            if (ThemeUtils.isDarkThemeEnabled(getApplicationContext())) {
                binding.editor.setColorScheme(CodeEditorColorSchemes.loadTextMateColorScheme(CodeEditorColorSchemes.THEME_DRACULA));
            }
        }

        installVoidAiAutocomplete(languageName);

        editorPrefs = new CodeEditorPreferences(this, "src");
        editorPrefs.applyToEditor(binding.editor, true);

        // Ensure dark mode always uses a dark color scheme as fallback
        if (ThemeUtils.isDarkThemeEnabled(getApplicationContext())) {
            EditorColorScheme currentScheme = binding.editor.getColorScheme();
            if (!(currentScheme instanceof TextMateColorScheme)
                    && !(currentScheme instanceof SchemeDarcula)
                    && !(currentScheme instanceof SchemeVS2019)) {
                binding.editor.setColorScheme(new SchemeDarcula());
            }
        }

        loadToolbar();

        UI.addSystemWindowInsetToPadding(binding.appBarLayout, true, true, true, false);
        UI.addSystemWindowInsetToMargin(binding.editor, true, false, true, true);
    }

    public void save() {
        beforeContent = binding.editor.getText().toString();

        if (fromAndroidManifest) {
            String filePath = SketchwarePaths.getAndroidManifestActivitiesComponentsPath(scId);
            if (FileUtil.isExistFile(filePath)) {
                ArrayList<HashMap<String, Object>> activitiesComponents;
                try {
                    activitiesComponents = getGson()
                            .fromJson(FileUtil.readFile(filePath), Helper.TYPE_MAP_LIST);
                } catch (JsonSyntaxException e) {
                    activitiesComponents = new ArrayList<>();
                }
                for (int i = 0; i < activitiesComponents.size(); i++) {
                    if (activityName != null && activityName.equals(activitiesComponents.get(i).get("name"))) {
                        activitiesComponents.get(i).put("value", beforeContent);
                        FileUtil.writeFile(filePath, getGson().toJson(activitiesComponents));
                        SketchwareUtil.toast(Helper.getResString(R.string.common_word_saved));
                        return;
                    }
                }
                HashMap<String, Object> map = new HashMap<>();
                map.put("name", activityName);
                map.put("value", beforeContent);
                activitiesComponents.add(map);
                FileUtil.writeFile(filePath, getGson().toJson(activitiesComponents));
            } else {
                ArrayList<HashMap<String, Object>> newComponentsList = new ArrayList<>();
                HashMap<String, Object> map = new HashMap<>();
                map.put("name", activityName);
                map.put("value", beforeContent);
                newComponentsList.add(map);
                FileUtil.writeFile(filePath, getGson().toJson(newComponentsList));
            }
        } else {
            FileUtil.writeFile(getIntent().getStringExtra("content"), beforeContent);
        }

        SketchwareUtil.toast(Helper.getResString(R.string.common_word_saved));
    }

    private static final int MENU_UNDO = 1, MENU_REDO = 2, MENU_SAVE = 3, MENU_LAYOUT_PREVIEW = 4,
            MENU_FIND_REPLACE = 5, MENU_WORD_WRAP = 6, MENU_PRETTY_PRINT = 7,
            MENU_SELECT_LANGUAGE = 8, MENU_SELECT_THEME = 9, MENU_AUTO_COMPLETE = 10,
            MENU_AUTO_COMPLETE_SYMBOL_PAIR = 11, MENU_FONT_SIZE = 12, MENU_LINE_NUMBERS = 13,
            MENU_STICKY_SCROLL = 14, MENU_AI_HELPER = 15;

    private void loadToolbar() {
        String title = getIntent().getStringExtra("title");
        binding.toolbar.setTitle(title);
        Menu toolbarMenu = binding.toolbar.getMenu();
        toolbarMenu.clear();
        toolbarMenu.add(Menu.NONE, MENU_UNDO, Menu.NONE, Helper.getResString(R.string.code_editor_menu_undo)).setIcon(AppCompatResources.getDrawable(this, R.drawable.ic_mtrl_undo)).setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);
        toolbarMenu.add(Menu.NONE, MENU_REDO, Menu.NONE, Helper.getResString(R.string.code_editor_menu_redo)).setIcon(AppCompatResources.getDrawable(this, R.drawable.ic_mtrl_redo)).setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);
        toolbarMenu.add(Menu.NONE, MENU_SAVE, Menu.NONE, Helper.getResString(R.string.common_word_save)).setIcon(AppCompatResources.getDrawable(this, R.drawable.ic_mtrl_save)).setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS);
        if (isFileInLayoutFolder() && getIntent().hasExtra("sc_id")) {
            toolbarMenu.add(Menu.NONE, MENU_LAYOUT_PREVIEW, Menu.NONE, Helper.getResString(R.string.code_editor_menu_layout_preview));
        }
        toolbarMenu.add(Menu.NONE, MENU_FIND_REPLACE, Menu.NONE, Helper.getResString(R.string.code_editor_menu_find_replace));
        toolbarMenu.add(Menu.NONE, MENU_WORD_WRAP, Menu.NONE, Helper.getResString(R.string.code_editor_menu_word_wrap)).setCheckable(true).setChecked(editorPrefs.getWordWrap());
        toolbarMenu.add(Menu.NONE, MENU_PRETTY_PRINT, Menu.NONE, Helper.getResString(R.string.code_editor_menu_pretty_print));
        toolbarMenu.add(Menu.NONE, MENU_FONT_SIZE, Menu.NONE, Helper.getResString(R.string.code_editor_menu_font_size));
        toolbarMenu.add(Menu.NONE, MENU_LINE_NUMBERS, Menu.NONE, Helper.getResString(R.string.code_editor_menu_line_numbers)).setCheckable(true).setChecked(editorPrefs.getLineNumbers());
        toolbarMenu.add(Menu.NONE, MENU_STICKY_SCROLL, Menu.NONE, Helper.getResString(R.string.code_editor_menu_sticky_scroll)).setCheckable(true).setChecked(editorPrefs.getStickyScroll());
        toolbarMenu.add(Menu.NONE, MENU_SELECT_LANGUAGE, Menu.NONE, Helper.getResString(R.string.code_editor_select_language));
        toolbarMenu.add(Menu.NONE, MENU_SELECT_THEME, Menu.NONE, Helper.getResString(R.string.code_editor_select_theme));
        toolbarMenu.add(Menu.NONE, MENU_AUTO_COMPLETE, Menu.NONE, Helper.getResString(R.string.code_editor_menu_auto_complete)).setCheckable(true).setChecked(editorPrefs.getAutoComplete());
        toolbarMenu.add(Menu.NONE, MENU_AUTO_COMPLETE_SYMBOL_PAIR, Menu.NONE, Helper.getResString(R.string.code_editor_menu_auto_complete_symbol_pair)).setCheckable(true).setChecked(editorPrefs.getSymbolPair());
        toolbarMenu.add(Menu.NONE, MENU_AI_HELPER, Menu.NONE, Helper.getResString(R.string.ai_help_button));

        binding.toolbar.setOnMenuItemClickListener(item -> {
            switch (item.getItemId()) {
                case MENU_UNDO:
                    binding.editor.undo();
                    break;

                case MENU_REDO:
                    binding.editor.redo();
                    break;

                case MENU_SAVE:
                    save();
                    break;

                case MENU_PRETTY_PRINT:
                    if (getIntent().hasExtra("java")) {
                        StringBuilder b = new StringBuilder();

                        for (String line : binding.editor.getText().toString().split("\n")) {
                            String trims = (line + "X").trim();
                            trims = trims.substring(0, trims.length() - 1);

                            b.append(trims);
                            b.append("\n");
                        }

                        boolean err = false;
                        String ss = b.toString();

                        try {
                            ss = ComponentCodeGenerator.formatCode(ss, true);
                        } catch (Exception e) {
                            err = true;
                            SketchwareUtil.toastError(Helper.getResString(R.string.error_incorrect_parentheses));
                        }

                        if (!err) binding.editor.setText(ss);

                    } else if (getIntent().hasExtra("xml")) {
                        String format = prettifyXml(binding.editor.getText().toString(), 4, getIntent());

                        if (format != null) {
                            binding.editor.setText(format);
                        } else {
                            SketchwareUtil.toastError(Helper.getResString(R.string.error_format_xml_failed), Toast.LENGTH_LONG);
                        }
                    } else {
                        SketchwareUtil.toast(Helper.getResString(R.string.toast_only_java_xml_format));
                    }
                    break;

                case MENU_SELECT_LANGUAGE:
                    showSwitchLanguageDialog(this, binding.editor, (dialog, which) -> {
                        selectLanguage(binding.editor, which);
                        installVoidAiAutocomplete(languageNameFromIndex(which));
                        dialog.dismiss();
                    });
                    break;

                case MENU_FIND_REPLACE:
                    binding.editor.getSearcher().stopSearch();
                    binding.editor.beginSearchMode();
                    break;

                case MENU_SELECT_THEME:
                    editorPrefs.showThemeDialog(SrcCodeEditor.this, binding.editor);
                    break;

                case MENU_WORD_WRAP:
                    item.setChecked(!item.isChecked());
                    binding.editor.setWordwrap(item.isChecked());
                    editorPrefs.setWordWrap(item.isChecked());
                    break;

                case MENU_FONT_SIZE:
                    editorPrefs.showFontSizeDialog(SrcCodeEditor.this, binding.editor, null);
                    break;

                case MENU_LINE_NUMBERS:
                    item.setChecked(!item.isChecked());
                    binding.editor.setLineNumberEnabled(item.isChecked());
                    editorPrefs.setLineNumbers(item.isChecked());
                    break;

                case MENU_STICKY_SCROLL:
                    item.setChecked(!item.isChecked());
                    binding.editor.getProps().stickyScroll = item.isChecked();
                    binding.editor.invalidate();
                    editorPrefs.setStickyScroll(item.isChecked());
                    break;

                case MENU_AUTO_COMPLETE_SYMBOL_PAIR:
                    item.setChecked(!item.isChecked());
                    binding.editor.getProps().symbolPairAutoCompletion = item.isChecked();
                    editorPrefs.setSymbolPair(item.isChecked());
                    break;

                case MENU_AUTO_COMPLETE:
                    item.setChecked(!item.isChecked());
                    binding.editor.getComponent(EditorAutoCompletion.class).setEnabled(item.isChecked());
                    editorPrefs.setAutoComplete(item.isChecked());
                    break;

                case MENU_LAYOUT_PREVIEW:
                    toLayoutPreview();
                    break;

                case MENU_AI_HELPER:
                    checkExistingAiHelpsAndHandle();
                    break;

                default:
                    return false;
            }
            return true;
        });
    }

    @Override
    public void onStop() {
        super.onStop();
        editorPrefs.saveTextSizeFromEditor(binding.editor, getResources().getDisplayMetrics().scaledDensity);
    }

    private boolean isFileInLayoutFolder() {
        String content = getIntent().getStringExtra("content");
        if (content != null) {
            File file = new File(content);
            if (content.contains("/resource/layout/")) {
                String layoutFolder = file.getParent();
                return layoutFolder != null && layoutFolder.endsWith("/resource/layout");
            }
        }
        return false;
    }

    private void installVoidAiAutocomplete(String languageName) {
        Language language = binding.editor.getEditorLanguage();
        if (language == null) {
            return;
        }
        binding.editor.setEditorLanguage(VoidPortAiAutocompleteLanguage.wrap(
                this,
                scId,
                getIntent().getStringExtra("content"),
                languageName,
                language
        ));
    }

    private String languageNameFromIndex(int which) {
        return switch (which) {
            case 1, 5 -> "kotlin";
            case 2 -> "xml";
            case 3 -> "json";
            case 4 -> "groovy";
            case 6 -> "c";
            case 7 -> "cpp";
            case 8 -> "shell";
            case 9 -> "cmake";
            case 10 -> "markdown";
            case 11 -> "properties";
            default -> "java";
        };
    }

    private void toLayoutPreview() {
        Intent intent = new Intent(getApplicationContext(), LayoutPreviewActivity.class);
        intent.putExtras(getIntent());
        intent.putExtra("xml", binding.editor.getText().toString());
        startActivity(intent);
    }

    private void checkExistingAiHelpsAndHandle() {
        if (scId == null || scId.isEmpty()) {
            explainCodeWithAI();
            return;
        }

        String aiHelpDirPath = SketchwarePaths.getAihelpPath(scId);
        File dir = new File(aiHelpDirPath);

        if (dir.exists() && dir.isDirectory()) {
            File[] files = dir.listFiles((d, name) -> name.endsWith(".md"));
            if (files != null && files.length > 0) {
                new MaterialAlertDialogBuilder(this)
                        .setTitle("AI Helper")
                        .setMessage("هذا المشروع يمتلك ردود ومساعدات سابقة بالذكاء الاصطناعي. ماذا تريد أن تفعل؟")
                        .setPositiveButton("طلب المساعدة", (dialog, which) -> explainCodeWithAI())
                        .setNeutralButton("عرض المساعدات السابقة", (dialog, which) -> showPreviousHelpsList(files))
                        .setNegativeButton(R.string.common_word_cancel, null)
                        .show();
                return;
            }
        }

        explainCodeWithAI();
    }

    private void showPreviousHelpsList(File[] files) {
        int n = files.length;
        CharSequence[] fileNames = new CharSequence[n];
        for (int i = 0; i < n; i++) {
            fileNames[i] = files[i].getName();
        }

        new MaterialAlertDialogBuilder(this)
                .setTitle("المساعدات السابقة")
                .setItems(fileNames, (dialog, which) -> {
                    String content = FileUtil.readFile(files[which].getAbsolutePath());
                    showScrollableDialog("AI Helper - " + files[which].getName(), content);
                })
                .setNegativeButton(R.string.common_word_cancel, null)
                .show();
    }

    private void explainCodeWithAI() {
        CharSequence cs = binding.editor.getText();
        String codeText = cs != null ? cs.toString().trim() : "";
        if (codeText.isEmpty()) {
            SketchwareUtil.toastError("No code to analyze.");
            return;
        }
        if (!SketchwareUtil.isConnected()) {
            SketchwareUtil.toastError(getString(R.string.common_message_check_network));
            return;
        }

        View loadingView = LayoutInflater.from(this).inflate(R.layout.dialog_ai_layout_loading, null);
        TextView titleView = loadingView.findViewById(R.id.text_loading_title);
        TextView subtitleView = loadingView.findViewById(R.id.text_loading_subtitle);

        if (titleView != null) titleView.setText(R.string.ai_help_loading_title);
        if (subtitleView != null) subtitleView.setText(R.string.ai_help_loading_subtitle);

        AtomicBoolean isCancelled = new AtomicBoolean(false);

        var progressDialog = new MaterialAlertDialogBuilder(this)
                .setView(loadingView)
                .setCancelable(false)
                .setNegativeButton(R.string.common_word_cancel, (dialog, which) -> {
                    isCancelled.set(true);
                    getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                })
                .create();

        progressDialog.show();

        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        new Thread(() -> {
            try {
                String deviceLanguage = Locale.getDefault().getLanguage();
                String systemInstruction = "You analyze source code and XML files for Sketchware Android projects. Respond in language code: " + deviceLanguage + ".";

                String[] lines = codeText.split("\n");
                int totalLines = lines.length;
                int chunkSize = 4000;
                int totalChunks = (int) Math.ceil((double) totalLines / chunkSize);

                String finalResponse = "";

                if (totalLines <= chunkSize) {
                    if (isCancelled.get()) return;
                    String prompt = "Analyze this source code / XML snippet from Sketchware. "
                            + "Explain its structure, functionality, and provide any useful suggestions or fixes if needed.\n\n"
                            + codeText;
                    finalResponse = AiProviderService.getInstance().sendTextMessage(systemInstruction, prompt);
                } else {
                    for (int i = 0; i < totalChunks; i++) {
                        if (isCancelled.get()) return;

                        int start = i * chunkSize;
                        int end = Math.min(start + chunkSize, totalLines);
                        StringBuilder chunkBuilder = new StringBuilder();
                        for (int j = start; j < end; j++) {
                            chunkBuilder.append(lines[j]).append("\n");
                        }

                        int partNum = i + 1;
                        String prompt;
                        if (partNum < totalChunks) {
                            prompt = "Here is part " + partNum + " of " + totalChunks + " of the source code/XML snippet from Sketchware. "
                                    + "Please DO NOT analyze, explain, or provide suggestions yet. Just acknowledge receipt and wait for the remaining parts.\n\n"
                                    + chunkBuilder.toString().trim();
                        } else {
                            prompt = "Here is the final part (" + partNum + " of " + totalChunks + ") of the source code/XML snippet from Sketchware. "
                                    + "Now that you have received all parts, please analyze its structure, functionality, and provide any useful suggestions or fixes if needed.\n\n"
                                    + chunkBuilder.toString().trim();
                        }

                        finalResponse = AiProviderService.getInstance().sendTextMessage(systemInstruction, prompt);
                    }
                }

                if (isCancelled.get()) return;

                if (scId != null && !scId.isEmpty()) {
                    String timeStamp = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.getDefault()).format(new Date());
                    String cleanTitle = (title != null && !title.isEmpty()) ? title.replaceAll("[^a-zA-Z0-9.-]", "_") : "code";
                    String fileName = cleanTitle + "_" + timeStamp + ".md";

                    String dirPath = SketchwarePaths.getAihelpPath(scId);
                    FileUtil.writeFile(dirPath + File.separator + fileName, finalResponse);
                }

                final String responseResult = finalResponse;
                runOnUiThread(() -> {
                    getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                    try {
                        progressDialog.dismiss();
                    } catch (Exception ignored) {
                    }
                    showScrollableDialog("AI Helper - Code Explanation", responseResult);
                });
            } catch (IOException e) {
                if (isCancelled.get()) return;
                runOnUiThread(() -> {
                    getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                    try {
                        progressDialog.dismiss();
                    } catch (Exception ignored) {
                    }
                    SketchwareUtil.showAnErrorOccurredDialog(this, e.getMessage());
                });
            } catch (Exception e) {
                if (isCancelled.get()) return;
                runOnUiThread(() -> {
                    getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                    try {
                        progressDialog.dismiss();
                    } catch (Exception ignored) {
                    }
                    SketchwareUtil.showAnErrorOccurredDialog(this, getString(R.string.ai_explain_error_processing_response));
                });
            }
        }).start();
    }

    private void showScrollableDialog(String title, String content) {
        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);

        TextView textView = new TextView(this);
        Markwon markwon = Markwon.create(this);
        markwon.setMarkdown(textView, content);
        textView.setTextIsSelectable(true);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        textView.setPadding(pad, pad, pad, pad);

        scrollView.addView(textView, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        var dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(title)
                .setView(scrollView)
                .setPositiveButton(R.string.common_word_close, null)
                .setNeutralButton(R.string.common_word_copy, null)
                .create();

        dialog.setOnShowListener(d -> {
            var btnCopy = dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_NEUTRAL);
            btnCopy.setOnClickListener(v -> {
                try {
                    ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) {
                        cm.setPrimaryClip(ClipData.newPlainText("ai_response", content));
                        SketchwareUtil.toast(getString(R.string.common_word_copied));
                    }
                } catch (Exception ignored) {
                }
            });
        });

        dialog.show();
    }
}
