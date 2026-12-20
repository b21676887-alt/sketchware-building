package pro.sketchware.util;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import pro.sketchware.beans.ViewBean;

public class ViewHierarchyTest {

    @Test
    public void sortsEveryParentByIndexAndIncludesChildrenOfAnyViewType() {
        ViewBean rootLater = view("rootLater", "root", 2, ViewBean.VIEW_TYPE_LAYOUT_LINEAR);
        ViewBean childLater = view("childLater", "rootEarly", 2, ViewBean.VIEW_TYPE_WIDGET_BUTTON);
        ViewBean grandchild = view("grandchild", "childEarly", 0, ViewBean.VIEW_TYPE_WIDGET_TEXTVIEW);
        ViewBean rootEarly = view("rootEarly", "root", 1, ViewBean.VIEW_TYPE_WIDGET_BUTTON);
        ViewBean childEarly = view("childEarly", "rootEarly", 1, ViewBean.VIEW_TYPE_WIDGET_TEXTVIEW);
        ViewBean otherChild = view("otherChild", "rootLater", 0, ViewBean.VIEW_TYPE_WIDGET_TEXTVIEW);
        ViewBean orphan = view("orphan", "missingParent", 0, ViewBean.VIEW_TYPE_WIDGET_TEXTVIEW);

        ArrayList<ViewBean> sorted = ViewHierarchy.sorted(Arrays.asList(
                rootLater, childLater, grandchild, rootEarly, childEarly, otherChild, orphan));

        assertIds(sorted, "rootEarly", "rootLater", "childEarly", "childLater", "grandchild", "otherChild");
    }

    @Test
    public void includesWholeSubtreeAndStopsOnRepeatedIds() {
        ViewBean parent = view("parent", "root", 0, ViewBean.VIEW_TYPE_WIDGET_BUTTON);
        ViewBean child = view("child", "parent", 0, ViewBean.VIEW_TYPE_WIDGET_TEXTVIEW);
        ViewBean grandchild = view("grandchild", "child", 0, ViewBean.VIEW_TYPE_WIDGET_TEXTVIEW);
        ViewBean repeatedParentId = view("parent", "grandchild", 0, ViewBean.VIEW_TYPE_WIDGET_TEXTVIEW);

        ArrayList<ViewBean> subtree = ViewHierarchy.withDescendants(
                Arrays.asList(parent, child, grandchild, repeatedParentId), parent);

        assertIds(subtree, "parent", "child", "grandchild");
    }

    @Test
    public void returnsEmptyForNullViews() {
        assertEquals(0, ViewHierarchy.sorted(null).size());
    }

    private static ViewBean view(String id, String parent, int index, int type) {
        ViewBean view = new ViewBean(id, type);
        view.parent = parent;
        view.index = index;
        return view;
    }

    private static void assertIds(List<ViewBean> views, String... ids) {
        List<String> actual = new ArrayList<>();
        for (ViewBean view : views) actual.add(view.id);
        assertEquals(Arrays.asList(ids), actual);
    }
}
