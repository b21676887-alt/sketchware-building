package pro.sketchware.core.block.view;

import pro.sketchware.core.codegen.BlockColorMapper;

import android.content.Context;
import android.graphics.Typeface;
import android.text.TextPaint;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.RelativeLayout;
import android.widget.TextView;

public class FieldBlockView extends BaseBlockView {
  private static final int PREVIEW_TEXT_MAX_CHARS = 120;
  private static final int PREVIEW_FIELD_MAX_DP = 280;

  public Context fieldContext;

  public Object argValue = "";

  public TextView labelView;

  public TextView dropdownLabel;

  public int minSimpleWidth = 20;

  public int minHatWidth = 4;

  public int minCWidth = 2;

  public int spacing = 0;

  public int isDefinitionBlock = 0;

  public FieldBlockView(Context context, String blockType, String typeName) {
    super(context, blockType, typeName, true);
    fieldContext = context;
    initSs(context);
  }

  private void initSs(Context context) {
    String type = blockType;
    switch (type) {
      case "b":
        blockColor = 1342177280;
        minSimpleWidth = 25;
        break;
      case "d":
        blockColor = -657931;
        break;
      case "n":
        blockColor = -3155748;
        break;
      case "s":
        blockColor = -1;
        break;
      case "m":
        blockColor = 805306368;
        break;
    }
    float scale = density;
    minSimpleWidth = (int) (minSimpleWidth * scale);
    minHatWidth = (int) (minHatWidth * scale);
    minCWidth = (int) (minCWidth * scale);
    spacing = minCWidth;
    if ("m".equals(blockType) && getComponentLabel(componentType).length() > 0) {
      dropdownLabel = createLabelTextView(componentType);
      addView(dropdownLabel);
      spacing = getDropdownTypeWidth();
    }
    if ("m".equals(blockType) || "d".equals(blockType) || "n".equals(blockType) || "s".equals(blockType)) {
      labelView = createValueTextView("");
      addView(labelView);
    }
    setBlockSize((float) (minSimpleWidth + spacing), (float) textHeight, false);
  }

  private int getDropdownTypeWidth() {
    if (dropdownLabel == null) {
      return minCWidth * 2;
    }
    TextPaint textPaint = dropdownLabel.getPaint();
    String labelText = getComponentLabel(componentType);
    if (textPaint == null || labelText.isEmpty()) {
      return minCWidth * 2;
    }
    int textWidth = (int) Math.ceil(textPaint.measureText(labelText));
    return textWidth + minCWidth * 2;
  }

  private int getLabelWidth() {
    if (labelView == null) {
      return minHatWidth;
    }
    TextPaint paint = labelView.getPaint();
    CharSequence text = labelView.getText();
    if (paint == null || text == null || text.length() == 0) {
      return minHatWidth;
    }
    int textWidth = (int) Math.ceil(paint.measureText(text.toString()));
    return textWidth + minHatWidth;
  }

  public final String getComponentLabel(String componentId) {
    String displayName = BlockColorMapper.getComponentDisplayName(componentId);
    if (displayName != null && displayName.length() > 0) {
      return displayName + " : ";
    }
    return "";
  }

  public final TextView createLabelTextView(String componentId) {
    TextView textView = new TextView(fieldContext);
    textView.setText(getComponentLabel(componentId));
    textView.setTextSize(8.0F);
    textView.setIncludeFontPadding(true);
    textView.setTypeface(null, Typeface.BOLD);
    RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(
        ViewGroup.LayoutParams.WRAP_CONTENT, textHeight);
    int margin = minCWidth;
    layoutParams.setMargins(margin, 0, margin, 0);
    textView.setPadding(0, 0, 0, 0);
    textView.setLayoutParams(layoutParams);
    textView.setBackgroundColor(0);
    textView.setSingleLine();
    textView.setGravity(Gravity.CENTER);
    textView.setTextColor(-1);
    return textView;
  }

  public final TextView createValueTextView(String text) {
    TextView textView = new TextView(fieldContext);
    textView.setText(text);
    textView.setTextSize(9.0F);
    textView.setIncludeFontPadding(true);
    RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(minSimpleWidth, textHeight);
    layoutParams.setMargins(spacing, 0, isDefinitionBlock, 0);
    textView.setPadding(0, 0, 0, 0);
    textView.setLayoutParams(layoutParams);
    textView.setBackgroundColor(0);
    textView.setSingleLine();
    if (isPreviewLimitedTextField()) {
      textView.setEllipsize(TextUtils.TruncateAt.END);
    }
    textView.setGravity(Gravity.CENTER);
    if (!"m".equals(blockType)) {
      textView.setTextColor(-268435456);
    } else {
      textView.setTextColor(-251658241);
    }
    return textView;
  }

  public Object getArgValue() {
    if (isPreviewLimitedTextField()) {
      return argValue;
    }
    return ("d".equals(blockType) || "m".equals(blockType) || "s".equals(blockType)) && labelView != null
        ? labelView.getText()
        : argValue;
  }

  public boolean matchesSearchQuery(String lowerQuery) {
    return containsSearchQuery(lowerQuery, blockType)
        || containsSearchQuery(lowerQuery, componentType)
        || containsSearchQuery(lowerQuery, getComponentLabel(componentType))
        || containsSearchQuery(lowerQuery, dropdownLabel != null ? dropdownLabel.getText() : null)
        || containsSearchQuery(lowerQuery, labelView != null ? labelView.getText() : null)
        || containsSearchQuery(lowerQuery, getArgValue());
  }

  public String getMenuName() {
    return componentType;
  }

  private boolean isPreviewLimitedTextField() {
    return "s".equals(blockType)
        && ("inputOnly".equals(componentType)
        || "inputCode".equals(componentType)
        || "import".equals(componentType));
  }

  private String getDisplayValue(Object value) {
    String text = value == null ? "" : value.toString();
    if (!isPreviewLimitedTextField()) {
      return text;
    }
    text = text.replace('\r', ' ').replace('\n', ' ');
    if (text.length() > PREVIEW_TEXT_MAX_CHARS) {
      return text.substring(0, PREVIEW_TEXT_MAX_CHARS - 3) + "...";
    }
    return text;
  }

  private int getMaxLabelWidth() {
    if (!isPreviewLimitedTextField()) {
      return Integer.MAX_VALUE;
    }
    return (int) (PREVIEW_FIELD_MAX_DP * density);
  }

  public void setArgValue(Object value) {
    argValue = value == null ? "" : value;
    if (("d".equals(blockType) || "m".equals(blockType) || "s".equals(blockType)) && labelView != null) {
      labelView.setText(getDisplayValue(argValue));
      int labelWidth = Math.max(minSimpleWidth, getLabelWidth());
      labelWidth = Math.min(labelWidth, getMaxLabelWidth());
      ViewGroup.LayoutParams lp = labelView.getLayoutParams();
      if (lp instanceof RelativeLayout.LayoutParams) {
        RelativeLayout.LayoutParams rlp = (RelativeLayout.LayoutParams) lp;
        rlp.width = labelWidth;
        rlp.height = textHeight;
        rlp.setMargins(spacing, 0, isDefinitionBlock, 0);
      } else if (lp != null) {
        lp.width = labelWidth;
        lp.height = textHeight;
      }
      labelView.requestLayout();
      setBlockSize((float) (labelWidth + spacing), (float) textHeight, true);
      if (parentBlock != null) {
        parentBlock.recalculateToRoot();
        BlockView root = parentBlock.getRootBlock();
        if (root != null) {
          root.layoutChain();
        }
        if (parentBlock.blockPane != null) {
          parentBlock.blockPane.updatePaneSize();
        }
      }
    }
  }

  private boolean containsSearchQuery(String lowerQuery, Object value) {
    if (value == null) {
      return false;
    }
    String text = value.toString().trim();
    return !text.isEmpty() && text.toLowerCase(java.util.Locale.ROOT).contains(lowerQuery);
  }
}
