package pro.sketchware.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import pro.sketchware.beans.ViewBean;
import pro.sketchware.beans.ViewBeans;

public class IncludedViewsTest {

    @Test
    public void resolvesNestedIncludesWithUniqueScreenScopedNames() {
        ViewBean rootInclude = include("include1", "header");
        ViewBean rootButton = view("button", ViewBean.VIEW_TYPE_WIDGET_BUTTON);
        ViewBean headerInclude = include("nested", "footer");
        ViewBean headerTitle = view("title", ViewBean.VIEW_TYPE_WIDGET_TEXTVIEW);
        ViewBean footerTitle = view("title", ViewBean.VIEW_TYPE_WIDGET_TEXTVIEW);

        Map<String, List<ViewBean>> layouts = new HashMap<>();
        layouts.put("header.xml", Arrays.asList(headerInclude, headerTitle));
        layouts.put("footer.xml", List.of(footerTitle));

        IncludedViews.Result result = IncludedViews.resolve("main.xml",
                List.of(rootInclude, rootButton), layouts::get);

        assertEquals(2, result.entries.size());
        IncludedViews.Entry nestedTitle = result.find("include1_nested_title");
        assertNotNull(nestedTitle);
        assertEquals(Arrays.asList("include1", "nested", "title"), nestedTitle.path);
        assertEquals(Arrays.asList("main.xml", "header.xml", "footer.xml"), nestedTitle.layouts);
        assertEquals("include1_nested_title", nestedTitle.view.id);
        assertEquals("title", nestedTitle.source.id);
        assertEquals("include1_nested_title",
                result.reference("include1_nested_title", false));
        assertEquals(2, result.under("include1").size());
    }

    @Test
    public void reportsCyclesMissingLayoutsAndNameCollisions() {
        ViewBean include = include("include1", "loop");
        ViewBean collisionInclude = include("include2", "loop");
        ViewBean rootCollision = view("include2_button", ViewBean.VIEW_TYPE_WIDGET_TEXTVIEW);
        ViewBean loop = include("nested", "loop");
        ViewBean button = view("button", ViewBean.VIEW_TYPE_WIDGET_BUTTON);
        ViewBean missing = include("missingInclude", "not_found");

        Map<String, List<ViewBean>> layouts = new HashMap<>();
        layouts.put("loop.xml", Arrays.asList(loop, button));
        IncludedViews.Result result = IncludedViews.resolve("main.xml",
                Arrays.asList(include, collisionInclude, rootCollision, missing), layouts::get);

        assertNull(result.find("include2_button"));
        assertEquals(4, result.problems.size());
        assertEquals(IncludedViews.Problem.Kind.CYCLE, result.problems.get(0).kind);
        assertEquals(IncludedViews.Problem.Kind.CYCLE, result.problems.get(1).kind);
        assertEquals(IncludedViews.Problem.Kind.NAME_TAKEN, result.problems.get(2).kind);
        assertEquals("not_found.xml", result.problems.get(3).detail);
    }

    @Test
    public void ignoresIncludesWhoseXmlIdIsReplaced() {
        ViewBean include = include("include1", "header");
        include.inject += "\ntools:replace=\"android:id\"";

        IncludedViews.Result result = IncludedViews.resolve("main.xml", List.of(include),
                xmlName -> List.of(view("button", ViewBean.VIEW_TYPE_WIDGET_BUTTON)));

        assertEquals(0, result.entries.size());
        assertEquals(0, result.problems.size());
    }

    private static ViewBean include(String id, String layout) {
        ViewBean view = new ViewBean(id, ViewBeans.VIEW_TYPE_LAYOUT_INCLUDE);
        view.inject = "android:id=\"@+id/" + id + "\"\nlayout=\"@layout/" + layout + "\"";
        return view;
    }

    private static ViewBean view(String id, int type) {
        return new ViewBean(id, type);
    }
}
