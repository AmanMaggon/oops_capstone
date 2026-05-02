package com.codeshield.util;

import javax.swing.JTextPane;
import javax.swing.text.*;
import java.awt.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import com.codeshield.ui.ThemeManager;

public class SyntaxHighlighter {

    private static final String[] KEYWORDS = {
            "abstract", "assert", "boolean", "break", "byte", "case", "catch", "char", "class", "const",
            "continue", "default", "do", "double", "else", "enum", "extends", "final", "finally", "float",
            "for", "goto", "if", "implements", "import", "instanceof", "int", "interface", "long", "native",
            "new", "package", "private", "protected", "public", "return", "short", "static", "strictfp", "super",
            "switch", "synchronized", "this", "throw", "throws", "transient", "try", "void", "volatile", "while", "String"
    };

    private static final String KEYWORD_PATTERN = "\\b(" + String.join("|", KEYWORDS) + ")\\b";

    public static void highlight(JTextPane textPane) {
        StyledDocument doc = textPane.getStyledDocument();
        String text;
        try {
            text = doc.getText(0, doc.getLength());
        } catch (BadLocationException e) {
            return;
        }

        // Reset text style
        SimpleAttributeSet defaultAttr = new SimpleAttributeSet();
        Color defaultColor = ThemeManager.isDarkMode ? Color.WHITE : Color.BLACK;
        StyleConstants.setForeground(defaultAttr, defaultColor);
        StyleConstants.setBold(defaultAttr, false);
        doc.setCharacterAttributes(0, text.length(), defaultAttr, true);

        // Highlight Keywords
        SimpleAttributeSet keywordAttr = new SimpleAttributeSet();
        Color keywordColor = ThemeManager.isDarkMode ? new Color(100, 150, 255) : new Color(0, 0, 255);
        StyleConstants.setForeground(keywordAttr, keywordColor);
        StyleConstants.setBold(keywordAttr, true);

        Pattern pattern = Pattern.compile(KEYWORD_PATTERN);
        Matcher matcher = pattern.matcher(text);

        while (matcher.find()) {
            doc.setCharacterAttributes(matcher.start(), matcher.end() - matcher.start(), keywordAttr, false);
        }

        // Highlight Strings
        SimpleAttributeSet stringAttr = new SimpleAttributeSet();
        Color stringColor = ThemeManager.isDarkMode ? new Color(100, 200, 100) : new Color(0, 128, 0);
        StyleConstants.setForeground(stringAttr, stringColor);
        Pattern strPattern = Pattern.compile("\".*?\"");
        Matcher strMatcher = strPattern.matcher(text);
        while (strMatcher.find()) {
            doc.setCharacterAttributes(strMatcher.start(), strMatcher.end() - strMatcher.start(), stringAttr, false);
        }
    }
}
