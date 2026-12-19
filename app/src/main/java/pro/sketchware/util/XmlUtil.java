package pro.sketchware.util;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

public class XmlUtil {
    private static final String TAG = "XmlUtil";
    private static final Set<String> UNSUPPORTED_FEATURES =
            Collections.newSetFromMap(new ConcurrentHashMap<String, Boolean>());
    private static volatile boolean xIncludeUnsupported = false;

    public static String escapeXml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;")
                .replace("\r\n", "\n")
                .replace("\r", "\n")
                .replace("\n", "\\n");
    }

    public static String escapeXmlAttribute(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;")
                .replace("\r", "")
                .replace("\n", "&#10;");
    }

    public static DocumentBuilderFactory newSecureDocumentBuilderFactory() {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        setFeatureIfSupported(factory, XMLConstants.FEATURE_SECURE_PROCESSING, true);
        setFeatureIfSupported(factory, "http://apache.org/xml/features/disallow-doctype-decl", true);
        setFeatureIfSupported(factory, "http://xml.org/sax/features/external-general-entities", false);
        setFeatureIfSupported(factory, "http://xml.org/sax/features/external-parameter-entities", false);
        setFeatureIfSupported(factory, "http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
        factory.setExpandEntityReferences(false);
        if (!xIncludeUnsupported) {
            try {
                factory.setXIncludeAware(false);
            } catch (UnsupportedOperationException | AbstractMethodError e) {
                xIncludeUnsupported = true;
                LogUtil.d(TAG, "XML parser does not support disabling XInclude");
            }
        }
        return factory;
    }

    private static void setFeatureIfSupported(DocumentBuilderFactory factory, String feature, boolean value) {
        if (UNSUPPORTED_FEATURES.contains(feature)) {
            return;
        }
        try {
            factory.setFeature(feature, value);
        } catch (ParserConfigurationException | AbstractMethodError e) {
            if (UNSUPPORTED_FEATURES.add(feature)) {
                LogUtil.d(TAG, "XML parser does not support feature: " + feature);
            }
        }
    }

    public static String replaceXml(String text) {
        return text.replace("<?xml version=\"1.0\" encoding=\"utf-8\"?>", "")
                .replace("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\" ?>", "")
                .replace("\r", "")
                .replace("\n", "")
                .replace(" ", "")
                .replace("\t", "");
    }

    public static void saveXml(String path, String xml) {
        FileUtil.writeFile(path, xml);
    }
}
