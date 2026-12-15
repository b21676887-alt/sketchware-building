package pro.sketchware.core.codegen;

import static pro.sketchware.util.GsonUtils.getGson;

import com.google.gson.JsonParseException;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

import pro.sketchware.util.Helper;
import pro.sketchware.R;
import pro.sketchware.core.project.SketchwarePaths;
import pro.sketchware.util.FileUtil;
import pro.sketchware.util.SketchwareUtil;
import pro.sketchware.util.xml.XmlBuilder;

public class AndroidManifestInjector {

    public static final String MODE_DEFAULT = "default";
    public static final String MODE_CUSTOM = "custom";

    public static File getPathAndroidManifestAttributeInjection(String sc_id) {
        return new File(SketchwarePaths.getAndroidManifestAttributesPath(sc_id));
    }

    public static File getPathAndroidManifestLauncherActivity(String sc_id) {
        return new File(SketchwarePaths.getAndroidManifestLauncherActivityPath(sc_id));
    }

    public static File getPathAndroidManifestActivitiesComponents(String sc_id) {
        return new File(SketchwarePaths.getAndroidManifestActivitiesComponentsPath(sc_id));
    }

    public static File getPathAndroidManifestAppComponents(String sc_id) {
        return new File(SketchwarePaths.getAndroidManifestAppComponentsPath(sc_id));
    }

    public static File getPathAndroidManifestMode(String sc_id) {
        return new File(SketchwarePaths.getAndroidManifestModePath(sc_id));
    }

    public static File getPathCustomAndroidManifest(String sc_id) {
        return new File(SketchwarePaths.getCustomAndroidManifestPath(sc_id));
    }

    public static String getManifestMode(String sc_id) {
        File modeFile = getPathAndroidManifestMode(sc_id);
        if (modeFile.exists()) {
            String mode = FileUtil.readFile(modeFile.getAbsolutePath());
            if (mode != null) {
                String trimmed = mode.trim();
                if (MODE_CUSTOM.equalsIgnoreCase(trimmed)) {
                    return MODE_CUSTOM;
                }
            }
        }
        return MODE_DEFAULT;
    }

    public static void setManifestMode(String sc_id, String mode) {
        String normalized = MODE_CUSTOM.equalsIgnoreCase(mode) ? MODE_CUSTOM : MODE_DEFAULT;
        FileUtil.writeFile(getPathAndroidManifestMode(sc_id).getAbsolutePath(), normalized);
    }

    public static boolean isCustomManifestEnabled(String sc_id) {
        return MODE_CUSTOM.equals(getManifestMode(sc_id));
    }

    public static String getCustomManifestContent(String sc_id) {
        File customFile = getPathCustomAndroidManifest(sc_id);
        if (customFile.exists()) {
            String content = FileUtil.readFile(customFile.getAbsolutePath());
            return content != null ? content : "";
        }
        return "";
    }

    public static void setCustomManifestContent(String sc_id, String xmlContent) {
        FileUtil.writeFile(getPathCustomAndroidManifest(sc_id).getAbsolutePath(),
                xmlContent != null ? xmlContent : "");
    }

    private static String normalizeClassName(String actName) {
        if (actName == null) {
            return "";
        }
        int javaIdx = actName.indexOf(".java");
        return javaIdx >= 0 ? actName.substring(0, javaIdx) : actName;
    }

    private static ArrayList<HashMap<String, Object>> readAndroidManifestAttributeInjections(String sc_id) {
        ArrayList<HashMap<String, Object>> attributes;

        parseAttributes:
        {
            String errorMessage;

            try {
                File injections = getPathAndroidManifestAttributeInjection(sc_id);

                if (injections.exists()) {
                    attributes = getGson().fromJson(FileUtil.readFile(injections.getAbsolutePath()), Helper.TYPE_MAP_LIST);

                    if (attributes == null) {
                        errorMessage = "result == null";
                        // fall-through for shared error handling
                    } else {
                        break parseAttributes;
                    }
                } else {
                    return new ArrayList<>();
                }
            } catch (JsonParseException e) {
                errorMessage = e.toString();
                // fall-through for shared error handling
            }

            attributes = new ArrayList<>();
            SketchwareUtil.toastError(String.format(Helper.getResString(R.string.manifest_error_parse_failed), errorMessage));
        }

        return attributes;
    }

    public static void injectManifestPermissions(XmlBuilder manifestRoot, String sc_id) {
        ArrayList<HashMap<String, Object>> attributes = readAndroidManifestAttributeInjections(sc_id);

        for (int i = 0; i < attributes.size(); i++) {
            HashMap<String, Object> attribute = attributes.get(i);
            if (attribute == null) {
                SketchwareUtil.toastError(String.format(Helper.getResString(R.string.manifest_error_invalid_name), i + 1));
                continue;
            }
            Object name = attribute.get("name");

            if (name instanceof String) {
                Object value = attribute.get("value");

                if (value instanceof String) {
                    if ("_application_permissions".equals(name)) {
                        XmlBuilder usesPermissionTag = new XmlBuilder("uses-permission");
                        usesPermissionTag.addAttributeValue((String) value);
                        manifestRoot.addChildNode(usesPermissionTag);
                    }
                } else {
                    SketchwareUtil.toastError(String.format(Helper.getResString(R.string.manifest_error_invalid_value), i + 1));
                }
            } else {
                SketchwareUtil.toastError(String.format(Helper.getResString(R.string.manifest_error_invalid_name), i + 1));
            }
        }
    }

    public static void injectApplicationAttributes(XmlBuilder applicationTag, String sc_id) {
        applyApplicationAttributeInjections(applicationTag, sc_id);
    }

    public static boolean injectActivityAttributes(XmlBuilder activityTag, String sc_id, String actName) {
        ArrayList<HashMap<String, Object>> attributes = readAndroidManifestAttributeInjections(sc_id);
        String className = normalizeClassName(actName);
        boolean matchedAny = false;

        for (int i = 0; i < attributes.size(); i++) {
            HashMap<String, Object> attribute = attributes.get(i);
            if (attribute == null) {
                SketchwareUtil.toastError(String.format(Helper.getResString(R.string.manifest_error_invalid_name), i + 1));
                continue;
            }
            Object name = attribute.get("name");

            if (name instanceof String) {
                if (className.equals(name) || "_apply_for_all_activities".equals(name)) {
                    matchedAny = true;
                }
            } else {
                SketchwareUtil.toastError(String.format(Helper.getResString(R.string.manifest_error_invalid_name), i + 1));
            }
        }

        if (matchedAny) {
            applyActivityAttributeInjections(activityTag, sc_id, actName);
            return true;
        }

        return false;
    }

    public static boolean isActivityThemeUsed(String projectId, String actName) {
        return isActivityAttributeUsed("android:theme", projectId, actName);
    }

    public static boolean isActivityOrientationUsed(String projectId, String actName) {
        return isActivityAttributeUsed("android:screenOrientation", projectId, actName);
    }

    public static boolean isActivityKeyboardUsed(String projectId, String actName) {
        return isActivityAttributeUsed("android:windowSoftInputMode", projectId, actName);
    }

    public static boolean isActivityExportedUsed(String sc_id, String activityName) {
        return isActivityAttributeUsed("android:exported", sc_id, activityName);
    }

    public static boolean isActivityAttributeUsed(String attribute, String sc_id, String activityName) {
        ArrayList<HashMap<String, Object>> attributes = readAndroidManifestAttributeInjections(sc_id);
        String className = normalizeClassName(activityName);

        for (int i = 0; i < attributes.size(); i++) {
            HashMap<String, Object> attributeMap = attributes.get(i);
            if (attributeMap == null) {
                SketchwareUtil.toastError(String.format(Helper.getResString(R.string.manifest_error_invalid_name), i + 1));
                continue;
            }
            Object name = attributeMap.get("name");

            if (name instanceof String) {
                if (className.equals(name) || "_apply_for_all_activities".equals(name)) {
                    Object value = attributeMap.get("value");

                    if (value instanceof String) {
                        if (((String) value).contains(attribute)) {
                            return true;
                        }
                    } else {
                        SketchwareUtil.toastError(String.format(Helper.getResString(R.string.manifest_error_invalid_value), i + 1));
                    }
                }
            } else {
                SketchwareUtil.toastError(String.format(Helper.getResString(R.string.manifest_error_invalid_name), i + 1));
            }
        }

        return false;
    }

    public static String getLauncherActivity(String projectId) {
        File launcherActivityFile = getPathAndroidManifestLauncherActivity(projectId);

        if (launcherActivityFile.exists()) {
            String launcherActivity = FileUtil.readFile(launcherActivityFile.getAbsolutePath());

            if (launcherActivity != null) {
                launcherActivity = launcherActivity.trim();
                if (!launcherActivity.isEmpty() && !launcherActivity.contains(" ") && !launcherActivity.contains(".")) {
                    return launcherActivity;
                }
            }
        }

        return "main";
    }

    public static void setLauncherActivity(String projectId, String launcherActivityName) {
        FileUtil.writeFile(getPathAndroidManifestLauncherActivity(projectId).getAbsolutePath(),
                launcherActivityName != null ? launcherActivityName.trim() : "");
    }

    public static String injectCustomComponents(String manifestXml, String projectId) {
        if (manifestXml == null || manifestXml.isEmpty()) {
            return manifestXml;
        }

        ArrayList<String> manifestLines = new ArrayList<>(Arrays.asList(manifestXml.split("\\r?\\n", -1)));

        String path = getPathAndroidManifestActivitiesComponents(projectId).getAbsolutePath();
        if (FileUtil.isExistFile(path)) {
            ArrayList<HashMap<String, Object>> data;
            try {
                data = getGson().fromJson(FileUtil.readFile(path), Helper.TYPE_MAP_LIST);
            } catch (JsonParseException e) {
                data = null;
            }
            if (data != null) {
                for (int i = 0; i < data.size(); i++) {
                    HashMap<String, Object> activityComponents = data.get(i);
                    if (activityComponents == null) continue;

                    Object name = activityComponents.get("name");
                    Object value = activityComponents.get("value");

                    if (name instanceof String && value instanceof String) {
                        String componentName = ((String) name).trim();
                        String componentXml = ((String) value).trim();
                        if (!componentName.isEmpty() && !componentXml.isEmpty()) {
                            injectIntoMatchingActivity(manifestLines, componentName, componentXml);
                        }
                    }
                }
            }
        }

        File appComponents = getPathAndroidManifestAppComponents(projectId);
        if (appComponents.exists()) {
            String appComponentsContent = FileUtil.readFile(appComponents.getAbsolutePath());
            if (appComponentsContent != null && !appComponentsContent.trim().isEmpty()) {
                injectIntoApplicationTag(manifestLines, appComponentsContent.trim());
            }
        }

        StringBuilder returnValue = new StringBuilder();
        for (int i = 0; i < manifestLines.size(); i++) {
            if (i > 0) {
                returnValue.append("\n");
            }
            returnValue.append(manifestLines.get(i));
        }
        return returnValue.toString();
    }

    private static void injectIntoMatchingActivity(ArrayList<String> manifestLines, String activityName, String componentXml) {
        for (int k = 0; k < manifestLines.size(); k++) {
            String line = manifestLines.get(k);
            boolean sameLineActivity = line.contains("<activity") && containsActivityName(line, activityName);
            boolean nextLineActivity = k > 0
                    && manifestLines.get(k - 1).contains("<activity")
                    && containsActivityName(line, activityName);

            if (!sameLineActivity && !nextLineActivity) {
                continue;
            }

            for (int q = k; q < manifestLines.size(); q++) {
                String currentLine = manifestLines.get(q);
                if (currentLine.contains("</activity>")) {
                    int closeIdx = currentLine.indexOf("</activity>");
                    String before = currentLine.substring(0, closeIdx);
                    String after = currentLine.substring(closeIdx);
                    manifestLines.set(q, before + "\n" + componentXml + "\n" + after);
                    return;
                }

                if (currentLine.trim().endsWith("/>")) {
                    int slashIdx = currentLine.lastIndexOf("/>");
                    String beforeSlash = currentLine.substring(0, slashIdx).replaceFirst("\\s+$", "");
                    manifestLines.set(q, beforeSlash + ">\n" + componentXml + "\n</activity>");
                    return;
                }
            }
        }
    }

    private static boolean containsActivityName(String line, String activityName) {
        return line.contains("android:name=\"" + activityName + "\"")
                || line.contains("android:name=\"." + activityName + "\"")
                || (line.contains("android:name=\"") && line.contains(activityName));
    }

    private static void injectIntoApplicationTag(ArrayList<String> manifestLines, String appComponentsContent) {
        for (int i = manifestLines.size() - 1; i >= 0; i--) {
            String line = manifestLines.get(i);
            if (line.contains("</application>")) {
                int closeIdx = line.indexOf("</application>");
                String before = line.substring(0, closeIdx);
                String after = line.substring(closeIdx);
                manifestLines.set(i, before + "\n" + appComponentsContent + "\n" + after);
                return;
            }
        }
        if (manifestLines.size() >= 3) {
            int targetIdx = manifestLines.size() - 3;
            manifestLines.set(targetIdx, manifestLines.get(targetIdx) + "\n" + appComponentsContent);
        }
    }

    private static void applyApplicationAttributeInjections(XmlBuilder applicationTag, String sc_id) {
        ArrayList<HashMap<String, Object>> attributes = readAndroidManifestAttributeInjections(sc_id);

        boolean themeInjected = false;
        for (int i = 0; i < attributes.size(); i++) {
            HashMap<String, Object> attribute = attributes.get(i);
            if (attribute == null) {
                SketchwareUtil.toastError(String.format(Helper.getResString(R.string.manifest_error_invalid_name), i + 1));
                continue;
            }
            Object name = attribute.get("name");

            if (name instanceof String) {
                if ("_application_attrs".equals(name)) {
                    Object value = attribute.get("value");

                    if (value instanceof String) {
                        applicationTag.addAttributeValue((String) value);

                        if (!themeInjected && ((String) value).contains("android:theme")) {
                            themeInjected = true;
                        }
                    } else {
                        SketchwareUtil.toastError(String.format(Helper.getResString(R.string.manifest_error_invalid_value), i + 1));
                    }
                }
            } else {
                SketchwareUtil.toastError(String.format(Helper.getResString(R.string.manifest_error_invalid_name), i + 1));
            }
        }

        if (!themeInjected) {
            applicationTag.addAttributeValue("android:theme=\"@style/AppTheme\"");
        }
    }

    private static void applyActivityAttributeInjections(XmlBuilder activityTag, String sc_id, String actName) {
        ArrayList<HashMap<String, Object>> attributes = readAndroidManifestAttributeInjections(sc_id);
        String className = normalizeClassName(actName);

        for (int i = 0; i < attributes.size(); i++) {
            HashMap<String, Object> attribute = attributes.get(i);
            if (attribute == null) {
                SketchwareUtil.toastError(String.format(Helper.getResString(R.string.manifest_error_invalid_name), i + 1));
                continue;
            }
            Object name = attribute.get("name");

            if (name instanceof String) {
                if (className.equals(name) || "_apply_for_all_activities".equals(name)) {
                    Object value = attribute.get("value");

                    if (value instanceof String) {
                        activityTag.addAttributeValue((String) value);
                    } else {
                        SketchwareUtil.toastError(String.format(Helper.getResString(R.string.manifest_error_invalid_value), i + 1));
                    }
                }
            } else {
                SketchwareUtil.toastError(String.format(Helper.getResString(R.string.manifest_error_invalid_name), i + 1));
            }
        }
    }
}
