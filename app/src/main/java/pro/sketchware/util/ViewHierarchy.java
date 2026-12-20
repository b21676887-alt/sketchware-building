package pro.sketchware.util;

import androidx.annotation.NonNull;

import pro.sketchware.beans.ViewBean;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Provides stable tree ordering and subtree collection for a layout's views. */
public final class ViewHierarchy {

    private ViewHierarchy() {
    }

    /** Returns root views and their descendants in tree order; orphaned views are omitted. */
    @NonNull
    public static ArrayList<ViewBean> sorted(List<ViewBean> views) {
        ArrayList<ViewBean> result = new ArrayList<>();
        if (views == null) return result;

        Map<String, List<ViewBean>> children = childrenByParent(views);
        List<ViewBean> roots = children.getOrDefault("root", new ArrayList<>());
        Set<String> visited = new HashSet<>();
        visited.add("root");
        List<ViewBean> uniqueRoots = new ArrayList<>();
        for (ViewBean root : roots) {
            if (root.id != null && visited.add(root.id)) {
                result.add(root);
                uniqueRoots.add(root);
            }
        }
        for (ViewBean root : uniqueRoots) {
            addDescendants(root, children, visited, result);
        }
        return result;
    }

    /** Returns {@code view} followed by its descendants in tree order. */
    @NonNull
    public static ArrayList<ViewBean> withDescendants(@NonNull List<ViewBean> views, @NonNull ViewBean view) {
        ArrayList<ViewBean> result = new ArrayList<>();
        result.add(view);
        Set<String> visited = new HashSet<>();
        if (view.id != null) visited.add(view.id);
        addDescendants(view, childrenByParent(views), visited, result);
        return result;
    }

    private static Map<String, List<ViewBean>> childrenByParent(List<ViewBean> views) {
        Map<String, List<ViewBean>> children = new HashMap<>();
        for (ViewBean view : views) {
            if (view == null || view.parent == null) continue;
            children.computeIfAbsent(view.parent, key -> new ArrayList<>()).add(view);
        }
        Comparator<ViewBean> byIndex = Comparator.comparingInt(view -> view.index);
        for (List<ViewBean> siblings : children.values()) {
            siblings.sort(byIndex);
        }
        return children;
    }

    private static void addDescendants(ViewBean parent, Map<String, List<ViewBean>> children, Set<String> visited,
                                       List<ViewBean> out) {
        if (parent.id == null) return;
        List<ViewBean> direct = children.get(parent.id);
        if (direct == null) return;

        List<ViewBean> added = new ArrayList<>();
        for (ViewBean child : direct) {
            if (child.id != null && visited.add(child.id)) {
                out.add(child);
                added.add(child);
            }
        }
        for (ViewBean child : added) {
            addDescendants(child, children, visited, out);
        }
    }
}
