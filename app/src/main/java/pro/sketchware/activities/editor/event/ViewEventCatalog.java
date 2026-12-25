package pro.sketchware.editor.event;

import androidx.annotation.NonNull;

import pro.sketchware.beans.EventBean;
import pro.sketchware.beans.ProjectFileBean;
import pro.sketchware.beans.ViewBean;
import pro.sketchware.beans.ViewBeans;
import pro.sketchware.core.codegen.EventRegistry;
import pro.sketchware.core.codegen.LayoutGenerator;
import pro.sketchware.core.project.BuildConfig;
import pro.sketchware.core.project.ProjectDataManager;

import java.util.ArrayList;
import java.util.List;

/**
 * The events a widget can have. Every screen that lists or adds widget events goes through here, so
 * they all follow the rules of the Java generator: an {@code <include>} and a widget whose id is
 * replaced with {@code tools:replace="android:id"} have no field in the activity, so they get no
 * events, and onBindCustomView only exists for a list with a custom item layout.
 */
public final class ViewEventCatalog {

    private ViewEventCatalog() {
    }

    /** Whether the generated activity has a field for this widget that events can attach to. */
    public static boolean hasEvents(@NonNull ProjectFileBean file, ViewBean view) {
        if (view == null || view.id == null || view.id.isEmpty()) return false;
        if (view.type == ViewBeans.VIEW_TYPE_LAYOUT_INCLUDE || "include".equalsIgnoreCase(view.convert)) return false;
        return !new LayoutGenerator(new BuildConfig(), file).readAttributesToReplace(view).contains("android:id");
    }

    /** Event names of the widget's real class that apply to this widget. */
    @NonNull
    public static List<String> eventNames(@NonNull ProjectFileBean file, ViewBean view) {
        List<String> names = new ArrayList<>();
        if (!hasEvents(file, view)) return names;
        for (String event : EventRegistry.getEventsForClass(view.getClassInfo())) {
            if (event.equals("onBindCustomView")
                    && (view.customView == null || view.customView.isEmpty() || view.customView.equals("none"))) {
                continue;
            }
            names.add(event);
        }
        return names;
    }

    /** Whether {@code event} of {@code view} is already in the activity of {@code file}. */
    public static boolean isAdded(@NonNull String scId, @NonNull ProjectFileBean file, @NonNull ViewBean view,
                                  @NonNull String event, int eventType) {
        ArrayList<EventBean> events = ProjectDataManager.getProjectDataManager(scId).getEvents(file.getJavaName());
        if (events == null) return false;
        for (EventBean existing : events) {
            if (existing.eventType == eventType && view.id.equals(existing.targetId) && event.equals(existing.eventName)) {
                return true;
            }
        }
        return false;
    }

    /** Events of {@code view} that aren't in the activity yet, ready to be added. */
    @NonNull
    public static List<EventBean> addable(@NonNull String scId, @NonNull ProjectFileBean file, ViewBean view, int eventType) {
        List<EventBean> result = new ArrayList<>();
        for (String event : eventNames(file, view)) {
            if (!isAdded(scId, file, view, event, eventType)) {
                result.add(new EventBean(eventType, view.type, view.id, event));
            }
        }
        return result;
    }
}
