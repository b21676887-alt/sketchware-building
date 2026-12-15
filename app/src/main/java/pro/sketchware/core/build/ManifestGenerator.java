package pro.sketchware.core.build;

import pro.sketchware.core.codegen.ActivityConfigConstants;
import pro.sketchware.core.project.BuildConfig;
import pro.sketchware.core.codegen.ComponentCodeGenerator;
import pro.sketchware.core.codegen.LayoutGenerator;
import pro.sketchware.core.project.SketchwarePaths;

import static android.text.TextUtils.isEmpty;
import static pro.sketchware.core.build.BuildDefaults.VAR_DEFAULT_TARGET_SDK_VERSION;

import android.Manifest;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.util.Log;
import android.content.ComponentName;
import android.content.Intent;

import pro.sketchware.beans.ProjectFileBean;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

import pro.sketchware.core.codegen.EditorManifest;
import pro.sketchware.core.build.BuildSettings;
import pro.sketchware.core.project.ProjectSettings;
import pro.sketchware.util.Helper;
import pro.sketchware.core.codegen.AndroidManifestInjector;
import pro.sketchware.util.library.BuiltInLibraryManager;
import pro.sketchware.core.project.FileResConfig;
import pro.sketchware.util.FileUtil;
import pro.sketchware.util.xml.XmlBuilder;

/**
 * Generates the {@code AndroidManifest.xml} for a Sketchware project.
 * <p>
 * Assembles the base manifest from project configuration and user/component entries,
 * delegating library-provided components, permissions, and queries to manifest merging
 * at build time:
 * <ul>
 *   <li>Package name, version code/name, min/target SDK</li>
 *   <li>{@code <uses-permission>} tags based on project permissions and features</li>
 *   <li>{@code <activity>} tags for each project file with theme, orientation, and keyboard settings</li>
 *   <li>FileProvider, AdMob application ID, Google Maps API key, and custom components</li>
 *   <li>User-injected manifest entries via {@link AndroidManifestInjector}</li>
 * </ul>
 *
 * @see ProjectBuilder
 * @see LayoutGenerator
 * @see ComponentCodeGenerator
 */
public class ManifestGenerator {
    private final BuiltInLibraryManager builtInLibraryManager;
    public XmlBuilder manifestXml = new XmlBuilder("manifest");
    public ArrayList<ProjectFileBean> projectFiles;
    public BuildSettings buildSettings;
    public BuildConfig buildConfig;
    public FileResConfig fileResConfig;
    public ProjectSettings settings;
    private boolean targetsSdkVersion31OrHigher = false;
    private String packageName;
    private final Set<String> addedPermissions = new HashSet<>();

    /**
     * Creates a manifest generator for the given project configuration.
     *
     * @param buildConfig             the project build configuration
     * @param projectFileBeans        the list of project files (activities, fragments, etc.)
     * @param builtInLibraryManager   the built-in library manager for dependency resolution
     */
    public ManifestGenerator(BuildConfig buildConfig, ArrayList<ProjectFileBean> projectFileBeans, BuiltInLibraryManager builtInLibraryManager) {
        this.buildConfig = buildConfig;
        projectFiles = projectFileBeans;
        this.builtInLibraryManager = builtInLibraryManager;
        buildSettings = new BuildSettings(buildConfig.sc_id);
        fileResConfig = new FileResConfig(this.buildConfig.sc_id);
        this.settings = new ProjectSettings(buildConfig.sc_id);
        this.packageName = buildConfig.packageName;
        manifestXml.addAttribute("xmlns", "android", "http://schemas.android.com/apk/res/android");
    }

    /**
     * Adds FileProvider metadata to AndroidManifest.
     *
     * @param applicationTag AndroidManifest {@link XmlBuilder} object
     */
    private void writeFileProvider(XmlBuilder applicationTag) {
        XmlBuilder providerTag = new XmlBuilder("provider");
        providerTag.addAttribute("android", "authorities", buildConfig.packageName + ".provider");
        providerTag.addAttribute("android", "name", "androidx.core.content.FileProvider");
        providerTag.addAttribute("android", "exported", "false");
        providerTag.addAttribute("android", "grantUriPermissions", "true");
        XmlBuilder metadataTag = new XmlBuilder("meta-data");
        metadataTag.addAttribute("android", "name", "android.support.FILE_PROVIDER_PATHS");
        metadataTag.addAttribute("android", "resource", "@xml/provider_paths");
        providerTag.addChildNode(metadataTag);
        applicationTag.addChildNode(providerTag);
    }

    /**
     * Adds a permission to AndroidManifest.
     *
     * @param manifestTag    AndroidManifest {@link XmlBuilder} object
     * @param permissionName The {@code uses-permission} {@link XmlBuilder} tag
     */
    private void writePermission(XmlBuilder manifestTag, String permissionName) {
        if (addedPermissions.contains(permissionName)) {
            return;
        }
        XmlBuilder usesPermissionTag = new XmlBuilder("uses-permission");
        usesPermissionTag.addAttribute("android", "name", permissionName);
        manifestTag.addChildNode(usesPermissionTag);
        addedPermissions.add(permissionName);
    }

    /**
     * Adds the Google Maps SDK API key metadata to AndroidManifest.
     *
     * @param applicationTag AndroidManifest {@link XmlBuilder} object
     */
    private void writeGoogleMapMetaData(XmlBuilder applicationTag) {
        XmlBuilder metadataTag = new XmlBuilder("meta-data");
        metadataTag.addAttribute("android", "name", "com.google.android.geo.API_KEY");
        metadataTag.addAttribute("android", "value", "@string/google_maps_key");
        applicationTag.addChildNode(metadataTag);
    }

    /**
     * Specifies in AndroidManifest that the app uses Apache HTTP legacy library.
     *
     * @param applicationTag AndroidManifest {@link XmlBuilder} object
     */
    private void writeLegacyLibrary(XmlBuilder applicationTag) {
        XmlBuilder usesLibraryTag = new XmlBuilder("uses-library");
        usesLibraryTag.addAttribute("android", "name", "org.apache.http.legacy");
        usesLibraryTag.addAttribute("android", "required", "false");
        applicationTag.addChildNode(usesLibraryTag);
    }

    /**
     * Registers a {@link BroadcastReceiver} in AndroidManifest.
     *
     * @param applicationTag AndroidManifest {@link XmlBuilder} object
     * @param receiverName   The component name of the broadcast
     * @see ComponentName
     */
    private void writeBroadcast(XmlBuilder applicationTag, String receiverName) {
        XmlBuilder receiverTag = new XmlBuilder("receiver");
        receiverTag.addAttribute("android", "name", receiverName);
        XmlBuilder intentFilterTag = new XmlBuilder("intent-filter");
        XmlBuilder actionTag = new XmlBuilder("action");
        actionTag.addAttribute("android", "name", receiverName);
        intentFilterTag.addChildNode(actionTag);
        if (targetsSdkVersion31OrHigher) {
            receiverTag.addAttribute("android", "exported", "true");
        }
        receiverTag.addChildNode(intentFilterTag);
        applicationTag.addChildNode(receiverTag);
    }

    private void writeAdmobAppId(XmlBuilder applicationTag) {
        XmlBuilder metadataTag = new XmlBuilder("meta-data");
        metadataTag.addAttribute("android", "name", "com.google.android.gms.ads.APPLICATION_ID");
        metadataTag.addAttribute("android", "value", buildConfig.appId);
        applicationTag.addChildNode(metadataTag);
    }

    /**
     * Registers a {@link Service} in AndroidManifest.
     *
     * @param applicationTag AndroidManifest {@link XmlBuilder} object
     * @param serviceName    The component name of the service
     */
    private void writeService(XmlBuilder applicationTag, String serviceName) {
        XmlBuilder serviceTag = new XmlBuilder("service");
        serviceTag.addAttribute("android", "name", serviceName);
        serviceTag.addAttribute("android", "enabled", "true");
        applicationTag.addChildNode(serviceTag);
    }

    /**
     * Initializes project settings and package name from the project file paths.
     * Must be called before {@link #generateManifest()}.
     *
     * @param projectFilePaths the project file paths configuration
     */
    public void setProjectFilePaths(ProjectFilePaths projectFilePaths) {
        settings = new ProjectSettings(projectFilePaths.sc_id);
        int targetSdkVersion;
        try {
            targetSdkVersion = Integer.parseInt(settings.getValue(ProjectSettings.SETTING_TARGET_SDK_VERSION, String.valueOf(VAR_DEFAULT_TARGET_SDK_VERSION)));
        } catch (NumberFormatException ignored) {
            targetSdkVersion = VAR_DEFAULT_TARGET_SDK_VERSION;
        }
        targetsSdkVersion31OrHigher = targetSdkVersion >= 31;
        packageName = !isEmpty(projectFilePaths.packageName) ? projectFilePaths.packageName : buildConfig.packageName;
    }

    private String resolvePackageName() {
        if (!isEmpty(packageName)) {
            return packageName;
        }
        return buildConfig.packageName != null ? buildConfig.packageName : "";
    }

    private String finalizeManifestString(String rawManifest) {
        if (rawManifest == null) {
            return "";
        }
        String resolvedPkg = resolvePackageName();
        String withComponents = AndroidManifestInjector.injectCustomComponents(rawManifest, buildConfig.sc_id);
        return withComponents.replace("${applicationId}", resolvedPkg);
    }

    /**
     * Builds an AndroidManifest.
     *
     * @return The AndroidManifest as {@link String}
     */
    public String generateManifest() {
        if (settings == null) {
            settings = new ProjectSettings(buildConfig.sc_id);
        }
        String effectivePackageName = resolvePackageName();

        if (AndroidManifestInjector.isCustomManifestEnabled(buildConfig.sc_id)) {
            String customContent = AndroidManifestInjector.getCustomManifestContent(buildConfig.sc_id);
            if (!customContent.trim().isEmpty()) {
                return finalizeManifestString(customContent);
            }
        }

        int targetSdkVersion;
        try {
            targetSdkVersion = Integer.parseInt(settings.getValue(ProjectSettings.SETTING_TARGET_SDK_VERSION, String.valueOf(VAR_DEFAULT_TARGET_SDK_VERSION)));
        } catch (NumberFormatException ignored) {
            targetSdkVersion = VAR_DEFAULT_TARGET_SDK_VERSION;
        }
        targetsSdkVersion31OrHigher = targetSdkVersion >= 31;
        boolean addRequestLegacyExternalStorage = targetSdkVersion >= 28;

        manifestXml.addAttribute("", "package", effectivePackageName);

        if (!buildConfig.hasPermissions()) {
            if (buildConfig.hasPermission(BuildConfig.PERMISSION_CALL_PHONE)) {
                writePermission(manifestXml, Manifest.permission.CALL_PHONE);
            }
            if (buildConfig.hasPermission(BuildConfig.PERMISSION_INTERNET)) {
                writePermission(manifestXml, Manifest.permission.INTERNET);
            }
            if (buildConfig.hasPermission(BuildConfig.PERMISSION_VIBRATE)) {
                writePermission(manifestXml, Manifest.permission.VIBRATE);
            }
            if (buildConfig.hasPermission(BuildConfig.PERMISSION_ACCESS_NETWORK_STATE)) {
                writePermission(manifestXml, Manifest.permission.ACCESS_NETWORK_STATE);
            }
            if (buildConfig.hasPermission(BuildConfig.PERMISSION_CAMERA)) {
                writePermission(manifestXml, Manifest.permission.CAMERA);
            }
            if (buildConfig.hasPermission(BuildConfig.PERMISSION_READ_EXTERNAL_STORAGE)) {
                writePermission(manifestXml, Manifest.permission.READ_EXTERNAL_STORAGE);
            }
            if (buildConfig.hasPermission(BuildConfig.PERMISSION_WRITE_EXTERNAL_STORAGE)) {
                writePermission(manifestXml, Manifest.permission.WRITE_EXTERNAL_STORAGE);
            }
            if (buildConfig.hasPermission(BuildConfig.PERMISSION_RECORD_AUDIO)) {
                writePermission(manifestXml, Manifest.permission.RECORD_AUDIO);
            }
            if (buildConfig.hasPermission(BuildConfig.PERMISSION_BLUETOOTH)) {
                writePermission(manifestXml, Manifest.permission.BLUETOOTH);
            }
            if (buildConfig.hasPermission(BuildConfig.PERMISSION_BLUETOOTH_ADMIN)) {
                writePermission(manifestXml, Manifest.permission.BLUETOOTH_ADMIN);
            }
            if (buildConfig.hasPermission(BuildConfig.PERMISSION_BLUETOOTH_CONNECT)) {
                writePermission(manifestXml, Manifest.permission.BLUETOOTH_CONNECT);
            }
            if (buildConfig.hasPermission(BuildConfig.PERMISSION_READ_MEDIA_IMAGES)) {
                writePermission(manifestXml, Manifest.permission.READ_MEDIA_IMAGES);
            }
            if (buildConfig.hasPermission(BuildConfig.PERMISSION_READ_MEDIA_VIDEO)) {
                writePermission(manifestXml, Manifest.permission.READ_MEDIA_VIDEO);
            }
            if (buildConfig.hasPermission(BuildConfig.PERMISSION_READ_MEDIA_AUDIO)) {
                writePermission(manifestXml, Manifest.permission.READ_MEDIA_AUDIO);
            }
            if (buildConfig.hasPermission(BuildConfig.PERMISSION_ACCESS_FINE_LOCATION)) {
                writePermission(manifestXml, Manifest.permission.ACCESS_FINE_LOCATION);
            }
        }
        if (buildConfig.isNotificationUsed) {
            writePermission(manifestXml, "android.permission.POST_NOTIFICATIONS");
        }
        if (FileUtil.isExistFile(SketchwarePaths.getProjectPermissionPath(buildConfig.sc_id))) {
            for (String s : fileResConfig.getPermissionList()) {
                writePermission(manifestXml, s);
            }
        }
        AndroidManifestInjector.injectManifestPermissions(manifestXml, buildConfig.sc_id);

        if (buildConfig.isTextToSpeechUsed || buildConfig.isSpeechToTextUsed) {
            XmlBuilder queries = new XmlBuilder("queries");
            if (buildConfig.isTextToSpeechUsed && targetSdkVersion >= 30) {
                XmlBuilder intent = new XmlBuilder("intent");
                XmlBuilder action = new XmlBuilder("action");
                action.addAttribute("android", "name", "android.intent.action.TTS_SERVICE");
                intent.addChildNode(action);
                queries.addChildNode(intent);
            }
            if (buildConfig.isSpeechToTextUsed && targetSdkVersion >= 30) {
                XmlBuilder intent = new XmlBuilder("intent");
                XmlBuilder action = new XmlBuilder("action");
                action.addAttribute("android", "name", "android.speech.RecognitionService");
                intent.addChildNode(action);
                queries.addChildNode(intent);
            }
            manifestXml.addChildNode(queries);
        }

        XmlBuilder applicationTag = new XmlBuilder("application");
        applicationTag.addAttribute("android", "allowBackup", "true");
        applicationTag.addAttribute("android", "icon", "@mipmap/ic_launcher");
        applicationTag.addAttribute("android", "label", "@string/app_name");

        String applicationClassName = settings.getValue(ProjectSettings.SETTING_APPLICATION_CLASS, ".SketchApplication");
        applicationTag.addAttribute("android", "name", applicationClassName);
        if (addRequestLegacyExternalStorage) {
            applicationTag.addAttribute("android", "requestLegacyExternalStorage", "true");
        }
        if (!buildSettings.getValue(BuildSettings.SETTING_NO_HTTP_LEGACY, BuildSettings.SETTING_GENERIC_VALUE_FALSE)
                .equals(BuildSettings.SETTING_GENERIC_VALUE_TRUE)) {
            applicationTag.addAttribute("android", "usesCleartextTraffic", "true");
        }
        applicationTag.addAttribute("android", "forceDarkAllowed", "false");
        AndroidManifestInjector.injectApplicationAttributes(applicationTag, buildConfig.sc_id);

        boolean hasDebugActivity = false;
        if (projectFiles != null) {
            for (ProjectFileBean projectFileBean : projectFiles) {
                if (!projectFileBean.fileName.contains("_fragment")) {
                    XmlBuilder activityTag = new XmlBuilder("activity");

                    String javaName = projectFileBean.getJavaName();
                    int dotJavaIdx = javaName.indexOf(".java");
                    String baseName = dotJavaIdx >= 0 ? javaName.substring(0, dotJavaIdx) : javaName;
                    activityTag.addAttribute("android", "name", "." + baseName);

                    if (!AndroidManifestInjector.injectActivityAttributes(activityTag, buildConfig.sc_id, projectFileBean.getJavaName())) {
                        activityTag.addAttribute("android", "configChanges", "orientation|screenSize|keyboardHidden|smallestScreenSize|screenLayout");
                        activityTag.addAttribute("android", "hardwareAccelerated", "true");
                        activityTag.addAttribute("android", "supportsPictureInPicture", "true");
                    }
                    if (!AndroidManifestInjector.isActivityThemeUsed(buildConfig.sc_id, projectFileBean.getJavaName())) {
                        if (buildConfig.isAppCompatEnabled) {
                            if (projectFileBean.hasActivityOption(ProjectFileBean.OPTION_ACTIVITY_FULLSCREEN)) {
                                activityTag.addAttribute("android", "theme", "@style/AppTheme.FullScreen");
                            }
                        } else if (projectFileBean.hasActivityOption(ProjectFileBean.OPTION_ACTIVITY_FULLSCREEN)) {
                            if (projectFileBean.hasActivityOption(ProjectFileBean.OPTION_ACTIVITY_TOOLBAR)) {
                                activityTag.addAttribute("android", "theme", "@style/NoStatusBar");
                            } else {
                                activityTag.addAttribute("android", "theme", "@style/FullScreen");
                            }
                        } else if (!projectFileBean.hasActivityOption(ProjectFileBean.OPTION_ACTIVITY_TOOLBAR)) {
                            activityTag.addAttribute("android", "theme", "@style/NoActionBar");
                        }
                    }
                    if (!AndroidManifestInjector.isActivityOrientationUsed(buildConfig.sc_id, projectFileBean.getJavaName())) {
                        int orientation = projectFileBean.orientation;
                        if (orientation == ProjectFileBean.ORIENTATION_PORTRAIT) {
                            activityTag.addAttribute("android", "screenOrientation", "portrait");
                        } else if (orientation == ProjectFileBean.ORIENTATION_LANDSCAPE) {
                            activityTag.addAttribute("android", "screenOrientation", "landscape");
                        }
                    }
                    if (!AndroidManifestInjector.isActivityKeyboardUsed(buildConfig.sc_id, projectFileBean.getJavaName())) {
                        String keyboardSetting = ActivityConfigConstants.getKeyboardSettingName(projectFileBean.keyboardSetting);
                        if (!keyboardSetting.isEmpty()) {
                            activityTag.addAttribute("android", "windowSoftInputMode", keyboardSetting);
                        }
                    }
                    if (projectFileBean.fileName.equals(AndroidManifestInjector.getLauncherActivity(buildConfig.sc_id))) {
                        XmlBuilder intentFilterTag = new XmlBuilder("intent-filter");
                        XmlBuilder actionTag = new XmlBuilder("action");
                        actionTag.addAttribute("android", "name", Intent.ACTION_MAIN);
                        intentFilterTag.addChildNode(actionTag);
                        XmlBuilder categoryTag = new XmlBuilder("category");
                        categoryTag.addAttribute("android", "name", Intent.CATEGORY_LAUNCHER);
                        intentFilterTag.addChildNode(categoryTag);
                        if (targetsSdkVersion31OrHigher && !AndroidManifestInjector.isActivityExportedUsed(buildConfig.sc_id, javaName)) {
                            activityTag.addAttribute("android", "exported", "true");
                        }
                        activityTag.addChildNode(intentFilterTag);
                    }
                    applicationTag.addChildNode(activityTag);
                }
                if (projectFileBean.fileName.equals("debug")) {
                    hasDebugActivity = true;
                }
            }
        }

        if (!hasDebugActivity) {
            XmlBuilder activityTag = new XmlBuilder("activity");
            activityTag.addAttribute("android", "name", ".DebugActivity");
            activityTag.addAttribute("android", "screenOrientation", "portrait");
            activityTag.addAttribute("android", "theme", "@style/AppTheme.DebugActivity");
            applicationTag.addChildNode(activityTag);
        }

        // Library components, permissions, and queries (Firebase, AdMob, WorkManager, Room,
        // AndroidX Startup, etc.) are merged from each library's AndroidManifest.xml via
        // LibraryManifestMerger during resource linking.
        if (buildConfig.isFileProviderUsed) {
            writeFileProvider(applicationTag);
        }
        if (buildConfig.isAdMobEnabled && !isEmpty(buildConfig.appId)) {
            writeAdmobAppId(applicationTag);
        }
        if (buildConfig.isMapUsed) {
            writeGoogleMapMetaData(applicationTag);
        }
        if (buildConfig.constVarComponent.isFCMUsed) {
            EditorManifest.writeDefFCM(applicationTag);
        }
        if (buildConfig.constVarComponent.isFBGoogleUsed) {
            EditorManifest.manifestFBGoogleLogin(applicationTag);
        }
        if (FileUtil.isExistFile(SketchwarePaths.getProjectJavaManifestPath(buildConfig.sc_id))) {
            ArrayList<HashMap<String, Object>> activityAttrs = getActivityAttrs();
            for (String activityName : fileResConfig.getJavaManifestList()) {
                writeJava(applicationTag, activityName, activityAttrs);
            }
        }
        if (buildSettings.getValue(BuildSettings.SETTING_NO_HTTP_LEGACY, BuildSettings.SETTING_GENERIC_VALUE_FALSE)
                .equals(BuildSettings.SETTING_GENERIC_VALUE_FALSE)) {
            writeLegacyLibrary(applicationTag);
        }
        if (FileUtil.isExistFile(SketchwarePaths.getProjectServiceManifestPath(buildConfig.sc_id))) {
            for (String serviceName : fileResConfig.getServiceManifestList()) {
                writeService(applicationTag, serviceName);
            }
        }
        if (FileUtil.isExistFile(SketchwarePaths.getProjectBroadcastManifestPath(buildConfig.sc_id))) {
            for (String receiverName : fileResConfig.getBroadcastManifestList()) {
                writeBroadcast(applicationTag, receiverName);
            }
        }
        manifestXml.addChildNode(applicationTag);
        // Needed, as crashing on my SM-A526B with Android 12 / One UI 4.1 / firmware build A526BFXXS1CVD1 otherwise
        //noinspection RegExpRedundantEscape
        return finalizeManifestString(manifestXml.toCode());
    }

    private void writeJava(XmlBuilder applicationTag, String activityName, ArrayList<HashMap<String, Object>> activityAttrs) {
        XmlBuilder activityTag = new XmlBuilder("activity");
        boolean specifiedActivityName = false;
        boolean specifiedConfigChanges = false;
        for (HashMap<String, Object> attrMap : activityAttrs) {
            if (attrMap.containsKey("name") && attrMap.containsKey("value")) {
                Object nameObject = attrMap.get("name");
                Object valueObject = attrMap.get("value");
                if (nameObject instanceof String && valueObject instanceof String) {
                    String name = nameObject.toString();
                    String value = valueObject.toString();
                    if (name.equals(activityName)) {
                        activityTag.addAttributeValue(value);
                        if (value.contains("android:name=")) {
                            specifiedActivityName = true;
                        } else if (value.contains("android:configChanges=")) {
                            specifiedConfigChanges = true;
                        }
                    }
                }
            }
        }
        if (!specifiedActivityName) {
            activityTag.addAttribute("android", "name", activityName);
        }
        if (!specifiedConfigChanges) {
            activityTag.addAttribute("android", "configChanges", "orientation|screenSize");
        }
        applicationTag.addChildNode(activityTag);
    }

    private ArrayList<HashMap<String, Object>> getActivityAttrs() {
        String activityAttributesPath = SketchwarePaths.getAndroidManifestAttributesPath(buildConfig.sc_id);
        if (FileUtil.isExistFile(activityAttributesPath)) {
            try {
                return new Gson().fromJson(FileUtil.readFile(activityAttributesPath), Helper.TYPE_MAP_LIST);
            } catch (JsonSyntaxException e) {
                Log.w("ManifestGenerator", "Failed to parse activity attributes from: " + activityAttributesPath, e);
            }
        }
        return new ArrayList<>();
    }
}
