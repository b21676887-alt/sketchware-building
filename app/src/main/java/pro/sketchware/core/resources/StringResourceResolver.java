package pro.sketchware.core.resources;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import pro.sketchware.util.LogUtil;
import pro.sketchware.util.XmlUtil;

public class StringResourceResolver {

    private static final String TAG = "StringResourceResolver";

    public boolean isDataLoadingFailed;
    public boolean hasAppNameKey;
    public HashMap<Integer, String> notesMap = new HashMap<>();

    public void convertXmlStringsToListMap(final String xmlString, final ArrayList<HashMap<String, Object>> listMap) {
        isDataLoadingFailed = false;
        hasAppNameKey = false;
        String safeXmlString = xmlString == null ? "" : xmlString;
        try {
            listMap.clear();
            notesMap.clear();
            DocumentBuilderFactory factory = XmlUtil.newSecureDocumentBuilderFactory();
            DocumentBuilder builder = factory.newDocumentBuilder();
            ByteArrayInputStream input = new ByteArrayInputStream(safeXmlString.getBytes(StandardCharsets.UTF_8));
            Document doc = builder.parse(new InputSource(input));
            Element root = doc.getDocumentElement();
            if (root == null) return;
            root.normalize();
            NodeList childNodes = root.getChildNodes();
            HashMap<Integer, String> rawCommentsByNodeIndex = new HashMap<>();
            ArrayList<Integer> entryCommentSlots = new ArrayList<>();
            boolean hasAppNameNode = false;

            for (int i = 0; i < childNodes.getLength(); i++) {
                Node node = childNodes.item(i);
                if (node.getNodeType() == Node.COMMENT_NODE) {
                    String commentValue = node.getNodeValue();
                    if (commentValue != null && !commentValue.trim().isEmpty()) {
                        int slot = listMap.size();
                        rawCommentsByNodeIndex.merge(slot, commentValue.trim(), (a, b) -> a + "\n" + b);
                    }
                } else if (node.getNodeType() == Node.ELEMENT_NODE && node.getNodeName().equals("string")) {
                    Element element = (Element) node;
                    String key = element.getAttribute("name");
                    int targetIndex = addToListMap(listMap, element);
                    entryCommentSlots.add(targetIndex);
                    if ("app_name".equals(key)) {
                        hasAppNameNode = true;
                    }
                }
            }

            rebuildResolvedNotesMap(listMap, rawCommentsByNodeIndex, entryCommentSlots, hasAppNameNode);
        } catch (Exception e) {
            LogUtil.w(TAG, "Failed to parse strings XML", e);
            isDataLoadingFailed = !safeXmlString.trim().isEmpty();
        }
    }

    private void rebuildResolvedNotesMap(ArrayList<HashMap<String, Object>> listMap,
                                         HashMap<Integer, String> rawCommentsByNodeIndex,
                                         ArrayList<Integer> entryCommentSlots,
                                         boolean hasAppNameNode) {
        notesMap.clear();
        if (rawCommentsByNodeIndex.isEmpty()) {
            return;
        }

        int finalSize = listMap.size();
        for (Map.Entry<Integer, String> entry : rawCommentsByNodeIndex.entrySet()) {
            int rawSlot = entry.getKey();
            String commentText = entry.getValue();

            if (rawSlot >= finalSize) {
                notesMap.merge(finalSize, commentText, (a, b) -> a + "\n" + b);
                continue;
            }

            int targetIndex = rawSlot;
            if (rawSlot < entryCommentSlots.size()) {
                targetIndex = entryCommentSlots.get(rawSlot);
            } else if (hasAppNameNode && rawSlot == 0) {
                targetIndex = 1;
            }

            if (targetIndex < 0) {
                targetIndex = 0;
            } else if (targetIndex > finalSize) {
                targetIndex = finalSize;
            }

            notesMap.merge(targetIndex, commentText, (a, b) -> a + "\n" + b);
        }
    }

    private int addToListMap(ArrayList<HashMap<String, Object>> list, Element node) {
        HashMap<String, Object> map = new HashMap<>();
        String key = node.getAttribute("name");
        String rawValue = node.getTextContent();
        String value = normalizeStringValue(rawValue);
        map.put("key", key);
        map.put("text", value);

        for (int i = 0; i < node.getAttributes().getLength(); i++) {
            Node attr = node.getAttributes().item(i);
            String attrName = attr.getNodeName();
            String attrValue = attr.getNodeValue();

            if (!attrName.equals("name")) {
                map.put(attrName, attrValue);
            }
        }

        if ("app_name".equals(key)) {
            hasAppNameKey = true;
            list.add(0, map);
            return 0;
        } else {
            list.add(map);
            return list.size() - 1;
        }
    }

    private String normalizeStringValue(String rawValue) {
        if (rawValue == null) {
            return "";
        }
        return rawValue.replace("\r\n", "\n")
                .replace("\r", "\n")
                .replace("\\n", "\n");
    }

    public boolean isXmlStringsExist(ArrayList<HashMap<String, Object>> listMap, String value) {
        for (Map<String, Object> map : listMap) {
            if (map.containsKey("key") && value.equals(map.get("key"))) {
                return true;
            }
        }
        return false;
    }

    public String convertListMapToXmlStrings(final ArrayList<HashMap<String, Object>> listMap, HashMap<Integer, String> notesMap) {
        StringBuilder xmlString = new StringBuilder();
        xmlString.append("<resources>\n");
        for (int i = 0; i < listMap.size(); i++) {
            if (notesMap != null && notesMap.containsKey(i)) {
                for (String comment : notesMap.get(i).split("\n")) {
                    xmlString.append("    <!-- ").append(XmlUtil.escapeXmlAttribute(comment)).append(" -->\n");
                }
            }
            HashMap<String, Object> map = listMap.get(i);
            Object keyValue = map.get("key");
            String key = XmlUtil.escapeXmlAttribute(keyValue != null ? keyValue.toString() : "");
            Object textValue = map.getOrDefault("text", "");
            String text = textValue != null ? textValue.toString() : "";
            String escapedText = XmlUtil.escapeXml(text);
            xmlString.append("    <string name=\"").append(key).append("\"");
            for (String mapKey : map.keySet()) {
                if (mapKey.equals("text") || mapKey.equals("key")) continue;
                Object translatableValue = map.get(mapKey);
                String translatable = XmlUtil.escapeXmlAttribute(translatableValue != null ? translatableValue.toString() : "");
                String safeAttrName = XmlUtil.escapeXmlAttribute(mapKey);
                xmlString.append(" ").append(safeAttrName).append("=\"").append(translatable).append("\"");
            }
            xmlString.append(">").append(escapedText).append("</string>\n");
        }
        if (notesMap != null && notesMap.containsKey(listMap.size())) {
            for (String comment : notesMap.get(listMap.size()).split("\n")) {
                xmlString.append("    <!-- ").append(XmlUtil.escapeXmlAttribute(comment)).append(" -->\n");
            }
        }

        xmlString.append("</resources>");
        return xmlString.toString();
    }
}
