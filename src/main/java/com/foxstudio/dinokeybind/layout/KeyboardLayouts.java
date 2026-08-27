/*
 * Decompiled with CFR 0.2.1 (FabricMC 53fa44c9).
 */
package com.foxstudio.dinokeybind.layout;

import com.foxstudio.dinokeybind.AtlasText;
import com.foxstudio.dinokeybind.layout.KeyboardKey;
import com.foxstudio.dinokeybind.layout.KeyboardKeyShape;
import com.foxstudio.dinokeybind.layout.KeyboardLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

public final class KeyboardLayouts {
    private static final int BASE_KEY_WIDTH = 14;
    private static final int BASE_KEY_HEIGHT = 14;
    private static final int BASE_PADDING = 3;
    private static final int F_KEY_BASE_WIDTH = 16;
    private static final int F_KEY_GROUP_GAP = 15;
    private static final int F_ROW_EXTRA_GAP = 3;
    private static final int ISO_ENTER_LOWER_LEFT_INSET = 3;
    private static final int[] F_KEY_CODES = new int[]{290, 291, 292, 293, 294, 295, 296, 297, 298, 299, 300, 301};
    private static final String[] F_KEY_LABELS = new String[]{"F1", "F2", "F3", "F4", "F5", "F6", "F7", "F8", "F9", "F10", "F11", "F12"};
    private static final int ABNT2_BACKSPACE_BASE_WIDTH = 31;
    private static final int ABNT2_ENTER_TOP_BASE_WIDTH = 24;
    private static final int ABNT2_ENTER_BOTTOM_BASE_WIDTH = 21;
    private static final int ISO_BACKSPACE_BASE_WIDTH = 31;
    private static final int ISO_ENTER_TOP_BASE_WIDTH = 24;
    private static final int ISO_ENTER_BOTTOM_BASE_WIDTH = 21;
    private static final int ISO_LEFT_SHIFT_BASE_WIDTH = 18;
    private static final int ISO_SPACE_BASE_WIDTH = 97;
    private static final KeySpec ISO_TALL_ENTER_KEY = KeyboardLayouts.shape(KeyboardLayouts.spanRows(KeyboardLayouts.width(257, "ENTER", 24, false), 2), KeyShapeSpec.sectioned(17, 0, 0, 3, 0));
    private static final KeySpec ISO_ENTER_ROW_SPACER = KeyboardLayouts.spacer(21);
    private static final List<KeySpec> ISO_BOTTOM_ROW = KeyboardLayouts.row(KeyboardLayouts.width(341, "CTRL", 21, false), KeyboardLayouts.width(343, "WIN", 17, false), KeyboardLayouts.width(342, "ALT", 17, false), KeyboardLayouts.width(32, "SPACE", 97, false), KeyboardLayouts.width(346, "ALTGR", 17, false), KeyboardLayouts.width(347, "WIN", 17, false), KeyboardLayouts.width(348, "MENU", 17, false), KeyboardLayouts.fill(345, "CTRL", false));
    private static final List<List<KeySpec>> US_QWERTY_ROWS = List.of(KeyboardLayouts.row(KeyboardLayouts.width(96, "`", 14, false), KeyboardLayouts.width(49, "1", 14, true), KeyboardLayouts.width(50, "2", 14, true), KeyboardLayouts.width(51, "3", 14, true), KeyboardLayouts.width(52, "4", 14, true), KeyboardLayouts.width(53, "5", 14, true), KeyboardLayouts.width(54, "6", 14, true), KeyboardLayouts.width(55, "7", 14, true), KeyboardLayouts.width(56, "8", 14, true), KeyboardLayouts.width(57, "9", 14, true), KeyboardLayouts.width(48, "0", 14, false), KeyboardLayouts.width(45, "-", 14, false), KeyboardLayouts.width(61, "=", 14, false), KeyboardLayouts.width(259, "BKSP", 28, false)), KeyboardLayouts.row(KeyboardLayouts.width(258, "TAB", 21, false), KeyboardLayouts.width(81, "Q", 14, false), KeyboardLayouts.width(87, "W", 14, true), KeyboardLayouts.width(69, "E", 14, false), KeyboardLayouts.width(82, "R", 14, false), KeyboardLayouts.width(84, "T", 14, true), KeyboardLayouts.width(89, "Y", 14, false), KeyboardLayouts.width(85, "U", 14, false), KeyboardLayouts.width(73, "I", 14, false), KeyboardLayouts.width(79, "O", 14, false), KeyboardLayouts.width(80, "P", 14, false), KeyboardLayouts.width(91, "[", 14, false), KeyboardLayouts.width(93, "]", 14, false), KeyboardLayouts.width(92, "\\", 21, false)), KeyboardLayouts.row(KeyboardLayouts.width(280, "CAPS", 24, false), KeyboardLayouts.width(65, "A", 14, true), KeyboardLayouts.width(83, "S", 14, true), KeyboardLayouts.width(68, "D", 14, true), KeyboardLayouts.width(70, "F", 14, false), KeyboardLayouts.width(71, "G", 14, false), KeyboardLayouts.width(72, "H", 14, false), KeyboardLayouts.width(74, "J", 14, false), KeyboardLayouts.width(75, "K", 14, false), KeyboardLayouts.width(76, "L", 14, false), KeyboardLayouts.width(59, ";", 14, false), KeyboardLayouts.width(39, "'", 14, false), KeyboardLayouts.fill(257, "ENTER", false)), KeyboardLayouts.row(KeyboardLayouts.width(340, "SHIFT", 31, false), KeyboardLayouts.width(90, "Z", 14, false), KeyboardLayouts.width(88, "X", 14, false), KeyboardLayouts.width(67, "C", 14, false), KeyboardLayouts.width(86, "V", 14, false), KeyboardLayouts.width(66, "B", 14, false), KeyboardLayouts.width(78, "N", 14, false), KeyboardLayouts.width(77, "M", 14, false), KeyboardLayouts.width(44, ",", 14, false), KeyboardLayouts.width(46, ".", 14, false), KeyboardLayouts.width(47, "/", 14, true), KeyboardLayouts.fill(344, "SHIFT", false)), KeyboardLayouts.row(KeyboardLayouts.width(341, "CTRL", 21, false), KeyboardLayouts.width(342, "ALT", 17, false), KeyboardLayouts.width(343, "WIN", 17, false), KeyboardLayouts.width(32, "SPACE", 114, false), KeyboardLayouts.width(347, "WIN", 17, false), KeyboardLayouts.width(346, "ALT", 17, false), KeyboardLayouts.fill(345, "CTRL", false)));
    private static final List<List<KeySpec>> ABNT2_ROWS_TALL_ENTER = List.of(KeyboardLayouts.row(KeyboardLayouts.width(96, "'", 14, false), KeyboardLayouts.width(49, "1", 14, true), KeyboardLayouts.width(50, "2", 14, true), KeyboardLayouts.width(51, "3", 14, true), KeyboardLayouts.width(52, "4", 14, true), KeyboardLayouts.width(53, "5", 14, true), KeyboardLayouts.width(54, "6", 14, true), KeyboardLayouts.width(55, "7", 14, true), KeyboardLayouts.width(56, "8", 14, true), KeyboardLayouts.width(57, "9", 14, false), KeyboardLayouts.width(48, "0", 14, false), KeyboardLayouts.width(45, "-", 14, false), KeyboardLayouts.width(61, "=", 14, false), KeyboardLayouts.width(259, "BKSP", 31, false)), KeyboardLayouts.row(KeyboardLayouts.width(258, "TAB", 21, false), KeyboardLayouts.width(81, "Q", 14, false), KeyboardLayouts.width(87, "W", 14, true), KeyboardLayouts.width(69, "E", 14, false), KeyboardLayouts.width(82, "R", 14, false), KeyboardLayouts.width(84, "T", 14, true), KeyboardLayouts.width(89, "Y", 14, false), KeyboardLayouts.width(85, "U", 14, false), KeyboardLayouts.width(73, "I", 14, false), KeyboardLayouts.width(79, "O", 14, false), KeyboardLayouts.width(80, "P", 14, false), KeyboardLayouts.width(91, "\u00b4", 14, false), KeyboardLayouts.width(93, "[", 14, false), KeyboardLayouts.shape(KeyboardLayouts.spanRows(KeyboardLayouts.width(257, "ENTER", 24, false), 2), KeyShapeSpec.sectioned(17, 0, 0, 3, 0))), KeyboardLayouts.row(KeyboardLayouts.width(280, "CAPS", 24, false), KeyboardLayouts.width(65, "A", 14, true), KeyboardLayouts.width(83, "S", 14, true), KeyboardLayouts.width(68, "D", 14, true), KeyboardLayouts.width(70, "F", 14, false), KeyboardLayouts.width(71, "G", 14, false), KeyboardLayouts.width(72, "H", 14, false), KeyboardLayouts.width(74, "J", 14, false), KeyboardLayouts.width(75, "K", 14, false), KeyboardLayouts.width(76, "L", 14, false), KeyboardLayouts.width(59, "\u00c7", 14, false), KeyboardLayouts.width(39, "~", 14, false), KeyboardLayouts.width(92, "]", 14, false), KeyboardLayouts.spacer(21)), KeyboardLayouts.row(KeyboardLayouts.width(340, "SHIFT", 18, false), KeyboardLayouts.width(162, "\\", 14, false), KeyboardLayouts.width(90, "Z", 14, false), KeyboardLayouts.width(88, "X", 14, false), KeyboardLayouts.width(67, "C", 14, false), KeyboardLayouts.width(86, "V", 14, false), KeyboardLayouts.width(66, "B", 14, false), KeyboardLayouts.width(78, "N", 14, false), KeyboardLayouts.width(77, "M", 14, false), KeyboardLayouts.width(44, ",", 14, false), KeyboardLayouts.width(46, ".", 14, false), KeyboardLayouts.width(47, ";", 14, false), KeyboardLayouts.width(161, "/", 14, true), KeyboardLayouts.fill(344, "SHIFT", false)), KeyboardLayouts.row(KeyboardLayouts.width(341, "CTRL", 21, false), KeyboardLayouts.width(343, "WIN", 17, false), KeyboardLayouts.width(342, "ALT", 17, false), KeyboardLayouts.width(32, "SPACE", 97, false), KeyboardLayouts.width(346, "ALTGR", 17, false), KeyboardLayouts.width(347, "WIN", 17, false), KeyboardLayouts.width(348, "MENU", 17, false), KeyboardLayouts.fill(345, "CTRL", false)));
    private static final List<List<KeySpec>> UK_QWERTY_ROWS_TALL_ENTER = List.of(KeyboardLayouts.row(KeyboardLayouts.width(96, "`", 14, false), KeyboardLayouts.width(49, "1", 14, true), KeyboardLayouts.width(50, "2", 14, true), KeyboardLayouts.width(51, "3", 14, true), KeyboardLayouts.width(52, "4", 14, true), KeyboardLayouts.width(53, "5", 14, true), KeyboardLayouts.width(54, "6", 14, true), KeyboardLayouts.width(55, "7", 14, true), KeyboardLayouts.width(56, "8", 14, true), KeyboardLayouts.width(57, "9", 14, false), KeyboardLayouts.width(48, "0", 14, false), KeyboardLayouts.width(45, "-", 14, false), KeyboardLayouts.width(61, "=", 14, false), KeyboardLayouts.width(259, "BKSP", 31, false)), KeyboardLayouts.row(KeyboardLayouts.width(258, "TAB", 21, false), KeyboardLayouts.width(81, "Q", 14, false), KeyboardLayouts.width(87, "W", 14, true), KeyboardLayouts.width(69, "E", 14, false), KeyboardLayouts.width(82, "R", 14, false), KeyboardLayouts.width(84, "T", 14, true), KeyboardLayouts.width(89, "Y", 14, false), KeyboardLayouts.width(85, "U", 14, false), KeyboardLayouts.width(73, "I", 14, false), KeyboardLayouts.width(79, "O", 14, false), KeyboardLayouts.width(80, "P", 14, false), KeyboardLayouts.width(91, "[", 14, false), KeyboardLayouts.width(93, "]", 14, false), ISO_TALL_ENTER_KEY), KeyboardLayouts.row(KeyboardLayouts.width(280, "CAPS", 24, false), KeyboardLayouts.width(65, "A", 14, true), KeyboardLayouts.width(83, "S", 14, true), KeyboardLayouts.width(68, "D", 14, true), KeyboardLayouts.width(70, "F", 14, false), KeyboardLayouts.width(71, "G", 14, false), KeyboardLayouts.width(72, "H", 14, false), KeyboardLayouts.width(74, "J", 14, false), KeyboardLayouts.width(75, "K", 14, false), KeyboardLayouts.width(76, "L", 14, false), KeyboardLayouts.width(59, ";", 14, false), KeyboardLayouts.width(39, "@", 14, false), KeyboardLayouts.width(92, "#", 14, false), ISO_ENTER_ROW_SPACER), KeyboardLayouts.row(KeyboardLayouts.width(340, "SHIFT", 18, false), KeyboardLayouts.width(162, "\\", 14, false), KeyboardLayouts.width(90, "Z", 14, false), KeyboardLayouts.width(88, "X", 14, false), KeyboardLayouts.width(67, "C", 14, false), KeyboardLayouts.width(86, "V", 14, false), KeyboardLayouts.width(66, "B", 14, false), KeyboardLayouts.width(78, "N", 14, false), KeyboardLayouts.width(77, "M", 14, false), KeyboardLayouts.width(44, ",", 14, false), KeyboardLayouts.width(46, ".", 14, false), KeyboardLayouts.width(47, "/", 14, true), KeyboardLayouts.fill(344, "SHIFT", false)), ISO_BOTTOM_ROW);
    private static final List<List<KeySpec>> FRENCH_AZERTY_ROWS_TALL_ENTER = List.of(KeyboardLayouts.row(KeyboardLayouts.width(96, "\u00b2", 14, false), KeyboardLayouts.width(49, "&", 14, true), KeyboardLayouts.width(50, "\u00e9", 14, true), KeyboardLayouts.width(51, "\"", 14, true), KeyboardLayouts.width(52, "'", 14, true), KeyboardLayouts.width(53, "(", 14, true), KeyboardLayouts.width(54, "-", 14, true), KeyboardLayouts.width(55, "\u00e8", 14, true), KeyboardLayouts.width(56, "_", 14, true), KeyboardLayouts.width(57, "\u00e7", 14, false), KeyboardLayouts.width(48, "\u00e0", 14, false), KeyboardLayouts.width(45, ")", 14, false), KeyboardLayouts.width(61, "=", 14, false), KeyboardLayouts.width(259, "BKSP", 31, false)), KeyboardLayouts.row(KeyboardLayouts.width(258, "TAB", 21, false), KeyboardLayouts.width(81, "A", 14, false), KeyboardLayouts.width(87, "Z", 14, true), KeyboardLayouts.width(69, "E", 14, false), KeyboardLayouts.width(82, "R", 14, false), KeyboardLayouts.width(84, "T", 14, true), KeyboardLayouts.width(89, "Y", 14, false), KeyboardLayouts.width(85, "U", 14, false), KeyboardLayouts.width(73, "I", 14, false), KeyboardLayouts.width(79, "O", 14, false), KeyboardLayouts.width(80, "P", 14, false), KeyboardLayouts.width(91, "^", 14, false), KeyboardLayouts.width(93, "$", 14, false), ISO_TALL_ENTER_KEY), KeyboardLayouts.row(KeyboardLayouts.width(280, "CAPS", 24, false), KeyboardLayouts.width(65, "Q", 14, true), KeyboardLayouts.width(83, "S", 14, true), KeyboardLayouts.width(68, "D", 14, true), KeyboardLayouts.width(70, "F", 14, false), KeyboardLayouts.width(71, "G", 14, false), KeyboardLayouts.width(72, "H", 14, false), KeyboardLayouts.width(74, "J", 14, false), KeyboardLayouts.width(75, "K", 14, false), KeyboardLayouts.width(76, "L", 14, false), KeyboardLayouts.width(59, "M", 14, false), KeyboardLayouts.width(39, "\u00d9", 14, false), KeyboardLayouts.width(92, "*", 14, false), ISO_ENTER_ROW_SPACER), KeyboardLayouts.row(KeyboardLayouts.width(340, "SHIFT", 18, false), KeyboardLayouts.width(162, "<", 14, false), KeyboardLayouts.width(90, "W", 14, false), KeyboardLayouts.width(88, "X", 14, false), KeyboardLayouts.width(67, "C", 14, false), KeyboardLayouts.width(86, "V", 14, false), KeyboardLayouts.width(66, "B", 14, false), KeyboardLayouts.width(78, "N", 14, false), KeyboardLayouts.width(77, ",", 14, false), KeyboardLayouts.width(44, ";", 14, false), KeyboardLayouts.width(46, ":", 14, false), KeyboardLayouts.width(47, "!", 14, true), KeyboardLayouts.fill(344, "SHIFT", false)), ISO_BOTTOM_ROW);
    private static final List<List<KeySpec>> BELGIAN_AZERTY_ROWS_TALL_ENTER = List.of(KeyboardLayouts.row(KeyboardLayouts.width(96, "\u00b2", 14, false), KeyboardLayouts.width(49, "&", 14, true), KeyboardLayouts.width(50, "\u00e9", 14, true), KeyboardLayouts.width(51, "\"", 14, true), KeyboardLayouts.width(52, "'", 14, true), KeyboardLayouts.width(53, "(", 14, true), KeyboardLayouts.width(54, "\u00a7", 14, true), KeyboardLayouts.width(55, "\u00e8", 14, true), KeyboardLayouts.width(56, "!", 14, true), KeyboardLayouts.width(57, "\u00e7", 14, false), KeyboardLayouts.width(48, "\u00e0", 14, false), KeyboardLayouts.width(45, ")", 14, false), KeyboardLayouts.width(61, "-", 14, false), KeyboardLayouts.width(259, "BKSP", 31, false)), KeyboardLayouts.row(KeyboardLayouts.width(258, "TAB", 21, false), KeyboardLayouts.width(81, "A", 14, false), KeyboardLayouts.width(87, "Z", 14, true), KeyboardLayouts.width(69, "E", 14, false), KeyboardLayouts.width(82, "R", 14, false), KeyboardLayouts.width(84, "T", 14, true), KeyboardLayouts.width(89, "Y", 14, false), KeyboardLayouts.width(85, "U", 14, false), KeyboardLayouts.width(73, "I", 14, false), KeyboardLayouts.width(79, "O", 14, false), KeyboardLayouts.width(80, "P", 14, false), KeyboardLayouts.width(91, "^", 14, false), KeyboardLayouts.width(93, "$", 14, false), ISO_TALL_ENTER_KEY), KeyboardLayouts.row(KeyboardLayouts.width(280, "CAPS", 24, false), KeyboardLayouts.width(65, "Q", 14, true), KeyboardLayouts.width(83, "S", 14, true), KeyboardLayouts.width(68, "D", 14, true), KeyboardLayouts.width(70, "F", 14, false), KeyboardLayouts.width(71, "G", 14, false), KeyboardLayouts.width(72, "H", 14, false), KeyboardLayouts.width(74, "J", 14, false), KeyboardLayouts.width(75, "K", 14, false), KeyboardLayouts.width(76, "L", 14, false), KeyboardLayouts.width(59, "M", 14, false), KeyboardLayouts.width(39, "\u00f9", 14, false), KeyboardLayouts.width(92, "\u00b5", 14, false), ISO_ENTER_ROW_SPACER), KeyboardLayouts.row(KeyboardLayouts.width(340, "SHIFT", 18, false), KeyboardLayouts.width(162, "<", 14, false), KeyboardLayouts.width(90, "W", 14, false), KeyboardLayouts.width(88, "X", 14, false), KeyboardLayouts.width(67, "C", 14, false), KeyboardLayouts.width(86, "V", 14, false), KeyboardLayouts.width(66, "B", 14, false), KeyboardLayouts.width(78, "N", 14, false), KeyboardLayouts.width(77, ",", 14, false), KeyboardLayouts.width(44, ";", 14, false), KeyboardLayouts.width(46, ":", 14, false), KeyboardLayouts.width(47, "=", 14, true), KeyboardLayouts.fill(344, "SHIFT", false)), ISO_BOTTOM_ROW);
    private static final List<List<KeySpec>> GERMAN_QWERTZ_ROWS_TALL_ENTER = List.of(KeyboardLayouts.row(KeyboardLayouts.width(96, "^", 14, false), KeyboardLayouts.width(49, "1", 14, true), KeyboardLayouts.width(50, "2", 14, true), KeyboardLayouts.width(51, "3", 14, true), KeyboardLayouts.width(52, "4", 14, true), KeyboardLayouts.width(53, "5", 14, true), KeyboardLayouts.width(54, "6", 14, true), KeyboardLayouts.width(55, "7", 14, true), KeyboardLayouts.width(56, "8", 14, true), KeyboardLayouts.width(57, "9", 14, false), KeyboardLayouts.width(48, "0", 14, false), KeyboardLayouts.width(45, "\u00df", 14, false), KeyboardLayouts.width(61, "\u00b4", 14, false), KeyboardLayouts.width(259, "BKSP", 31, false)), KeyboardLayouts.row(KeyboardLayouts.width(258, "TAB", 21, false), KeyboardLayouts.width(81, "Q", 14, false), KeyboardLayouts.width(87, "W", 14, true), KeyboardLayouts.width(69, "E", 14, false), KeyboardLayouts.width(82, "R", 14, false), KeyboardLayouts.width(84, "T", 14, true), KeyboardLayouts.width(89, "Z", 14, false), KeyboardLayouts.width(85, "U", 14, false), KeyboardLayouts.width(73, "I", 14, false), KeyboardLayouts.width(79, "O", 14, false), KeyboardLayouts.width(80, "P", 14, false), KeyboardLayouts.width(91, "\u00dc", 14, false), KeyboardLayouts.width(93, "+", 14, false), ISO_TALL_ENTER_KEY), KeyboardLayouts.row(KeyboardLayouts.width(280, "CAPS", 24, false), KeyboardLayouts.width(65, "A", 14, true), KeyboardLayouts.width(83, "S", 14, true), KeyboardLayouts.width(68, "D", 14, true), KeyboardLayouts.width(70, "F", 14, false), KeyboardLayouts.width(71, "G", 14, false), KeyboardLayouts.width(72, "H", 14, false), KeyboardLayouts.width(74, "J", 14, false), KeyboardLayouts.width(75, "K", 14, false), KeyboardLayouts.width(76, "L", 14, false), KeyboardLayouts.width(59, "\u00d6", 14, false), KeyboardLayouts.width(39, "\u00c4", 14, false), KeyboardLayouts.width(92, "#", 14, false), ISO_ENTER_ROW_SPACER), KeyboardLayouts.row(KeyboardLayouts.width(340, "SHIFT", 18, false), KeyboardLayouts.width(162, "<", 14, false), KeyboardLayouts.width(90, "Y", 14, false), KeyboardLayouts.width(88, "X", 14, false), KeyboardLayouts.width(67, "C", 14, false), KeyboardLayouts.width(86, "V", 14, false), KeyboardLayouts.width(66, "B", 14, false), KeyboardLayouts.width(78, "N", 14, false), KeyboardLayouts.width(77, "M", 14, false), KeyboardLayouts.width(44, ",", 14, false), KeyboardLayouts.width(46, ".", 14, false), KeyboardLayouts.width(47, "-", 14, true), KeyboardLayouts.fill(344, "SHIFT", false)), ISO_BOTTOM_ROW);
    private static final List<List<KeySpec>> SWISS_QWERTZ_ROWS_TALL_ENTER = List.of(KeyboardLayouts.row(KeyboardLayouts.width(96, "\u00a7", 14, false), KeyboardLayouts.width(49, "1", 14, true), KeyboardLayouts.width(50, "2", 14, true), KeyboardLayouts.width(51, "3", 14, true), KeyboardLayouts.width(52, "4", 14, true), KeyboardLayouts.width(53, "5", 14, true), KeyboardLayouts.width(54, "6", 14, true), KeyboardLayouts.width(55, "7", 14, true), KeyboardLayouts.width(56, "8", 14, true), KeyboardLayouts.width(57, "9", 14, false), KeyboardLayouts.width(48, "0", 14, false), KeyboardLayouts.width(45, "'", 14, false), KeyboardLayouts.width(61, "^", 14, false), KeyboardLayouts.width(259, "BKSP", 31, false)), KeyboardLayouts.row(KeyboardLayouts.width(258, "TAB", 21, false), KeyboardLayouts.width(81, "Q", 14, false), KeyboardLayouts.width(87, "W", 14, true), KeyboardLayouts.width(69, "E", 14, false), KeyboardLayouts.width(82, "R", 14, false), KeyboardLayouts.width(84, "T", 14, true), KeyboardLayouts.width(89, "Z", 14, false), KeyboardLayouts.width(85, "U", 14, false), KeyboardLayouts.width(73, "I", 14, false), KeyboardLayouts.width(79, "O", 14, false), KeyboardLayouts.width(80, "P", 14, false), KeyboardLayouts.width(91, "\u00dc", 14, false), KeyboardLayouts.width(93, "\u00a8", 14, false), ISO_TALL_ENTER_KEY), KeyboardLayouts.row(KeyboardLayouts.width(280, "CAPS", 24, false), KeyboardLayouts.width(65, "A", 14, true), KeyboardLayouts.width(83, "S", 14, true), KeyboardLayouts.width(68, "D", 14, true), KeyboardLayouts.width(70, "F", 14, false), KeyboardLayouts.width(71, "G", 14, false), KeyboardLayouts.width(72, "H", 14, false), KeyboardLayouts.width(74, "J", 14, false), KeyboardLayouts.width(75, "K", 14, false), KeyboardLayouts.width(76, "L", 14, false), KeyboardLayouts.width(59, "\u00d6", 14, false), KeyboardLayouts.width(39, "\u00c4", 14, false), KeyboardLayouts.width(92, "$", 14, false), ISO_ENTER_ROW_SPACER), KeyboardLayouts.row(KeyboardLayouts.width(340, "SHIFT", 18, false), KeyboardLayouts.width(162, "<", 14, false), KeyboardLayouts.width(90, "Y", 14, false), KeyboardLayouts.width(88, "X", 14, false), KeyboardLayouts.width(67, "C", 14, false), KeyboardLayouts.width(86, "V", 14, false), KeyboardLayouts.width(66, "B", 14, false), KeyboardLayouts.width(78, "N", 14, false), KeyboardLayouts.width(77, "M", 14, false), KeyboardLayouts.width(44, ",", 14, false), KeyboardLayouts.width(46, ".", 14, false), KeyboardLayouts.width(47, "-", 14, true), KeyboardLayouts.fill(344, "SHIFT", false)), ISO_BOTTOM_ROW);
    private static final List<List<KeySpec>> SPANISH_ROWS_TALL_ENTER = List.of(KeyboardLayouts.row(KeyboardLayouts.width(96, "\u00ba", 14, false), KeyboardLayouts.width(49, "1", 14, true), KeyboardLayouts.width(50, "2", 14, true), KeyboardLayouts.width(51, "3", 14, true), KeyboardLayouts.width(52, "4", 14, true), KeyboardLayouts.width(53, "5", 14, true), KeyboardLayouts.width(54, "6", 14, true), KeyboardLayouts.width(55, "7", 14, true), KeyboardLayouts.width(56, "8", 14, true), KeyboardLayouts.width(57, "9", 14, false), KeyboardLayouts.width(48, "0", 14, false), KeyboardLayouts.width(45, "'", 14, false), KeyboardLayouts.width(61, "\u00a1", 14, false), KeyboardLayouts.width(259, "BKSP", 31, false)), KeyboardLayouts.row(KeyboardLayouts.width(258, "TAB", 21, false), KeyboardLayouts.width(81, "Q", 14, false), KeyboardLayouts.width(87, "W", 14, true), KeyboardLayouts.width(69, "E", 14, false), KeyboardLayouts.width(82, "R", 14, false), KeyboardLayouts.width(84, "T", 14, true), KeyboardLayouts.width(89, "Y", 14, false), KeyboardLayouts.width(85, "U", 14, false), KeyboardLayouts.width(73, "I", 14, false), KeyboardLayouts.width(79, "O", 14, false), KeyboardLayouts.width(80, "P", 14, false), KeyboardLayouts.width(91, "\u00b4", 14, false), KeyboardLayouts.width(93, "+", 14, false), ISO_TALL_ENTER_KEY), KeyboardLayouts.row(KeyboardLayouts.width(280, "CAPS", 24, false), KeyboardLayouts.width(65, "A", 14, true), KeyboardLayouts.width(83, "S", 14, true), KeyboardLayouts.width(68, "D", 14, true), KeyboardLayouts.width(70, "F", 14, false), KeyboardLayouts.width(71, "G", 14, false), KeyboardLayouts.width(72, "H", 14, false), KeyboardLayouts.width(74, "J", 14, false), KeyboardLayouts.width(75, "K", 14, false), KeyboardLayouts.width(76, "L", 14, false), KeyboardLayouts.width(59, "\u00d1", 14, false), KeyboardLayouts.width(39, "\u00b4", 14, false), KeyboardLayouts.width(92, "\u00c7", 14, false), ISO_ENTER_ROW_SPACER), KeyboardLayouts.row(KeyboardLayouts.width(340, "SHIFT", 18, false), KeyboardLayouts.width(162, "<", 14, false), KeyboardLayouts.width(90, "Z", 14, false), KeyboardLayouts.width(88, "X", 14, false), KeyboardLayouts.width(67, "C", 14, false), KeyboardLayouts.width(86, "V", 14, false), KeyboardLayouts.width(66, "B", 14, false), KeyboardLayouts.width(78, "N", 14, false), KeyboardLayouts.width(77, "M", 14, false), KeyboardLayouts.width(44, ",", 14, false), KeyboardLayouts.width(46, ".", 14, false), KeyboardLayouts.width(47, "-", 14, true), KeyboardLayouts.fill(344, "SHIFT", false)), ISO_BOTTOM_ROW);
    private static final List<List<KeySpec>> ITALIAN_ROWS_TALL_ENTER = List.of(KeyboardLayouts.row(KeyboardLayouts.width(96, "\\", 14, false), KeyboardLayouts.width(49, "1", 14, true), KeyboardLayouts.width(50, "2", 14, true), KeyboardLayouts.width(51, "3", 14, true), KeyboardLayouts.width(52, "4", 14, true), KeyboardLayouts.width(53, "5", 14, true), KeyboardLayouts.width(54, "6", 14, true), KeyboardLayouts.width(55, "7", 14, true), KeyboardLayouts.width(56, "8", 14, true), KeyboardLayouts.width(57, "9", 14, false), KeyboardLayouts.width(48, "0", 14, false), KeyboardLayouts.width(45, "'", 14, false), KeyboardLayouts.width(61, "\u00ec", 14, false), KeyboardLayouts.width(259, "BKSP", 31, false)), KeyboardLayouts.row(KeyboardLayouts.width(258, "TAB", 21, false), KeyboardLayouts.width(81, "Q", 14, false), KeyboardLayouts.width(87, "W", 14, true), KeyboardLayouts.width(69, "E", 14, false), KeyboardLayouts.width(82, "R", 14, false), KeyboardLayouts.width(84, "T", 14, true), KeyboardLayouts.width(89, "Y", 14, false), KeyboardLayouts.width(85, "U", 14, false), KeyboardLayouts.width(73, "I", 14, false), KeyboardLayouts.width(79, "O", 14, false), KeyboardLayouts.width(80, "P", 14, false), KeyboardLayouts.width(91, "\u00e8", 14, false), KeyboardLayouts.width(93, "+", 14, false), ISO_TALL_ENTER_KEY), KeyboardLayouts.row(KeyboardLayouts.width(280, "CAPS", 24, false), KeyboardLayouts.width(65, "A", 14, true), KeyboardLayouts.width(83, "S", 14, true), KeyboardLayouts.width(68, "D", 14, true), KeyboardLayouts.width(70, "F", 14, false), KeyboardLayouts.width(71, "G", 14, false), KeyboardLayouts.width(72, "H", 14, false), KeyboardLayouts.width(74, "J", 14, false), KeyboardLayouts.width(75, "K", 14, false), KeyboardLayouts.width(76, "L", 14, false), KeyboardLayouts.width(59, "\u00f2", 14, false), KeyboardLayouts.width(39, "\u00e0", 14, false), KeyboardLayouts.width(92, "\u00f9", 14, false), ISO_ENTER_ROW_SPACER), KeyboardLayouts.row(KeyboardLayouts.width(340, "SHIFT", 18, false), KeyboardLayouts.width(162, "<", 14, false), KeyboardLayouts.width(90, "Z", 14, false), KeyboardLayouts.width(88, "X", 14, false), KeyboardLayouts.width(67, "C", 14, false), KeyboardLayouts.width(86, "V", 14, false), KeyboardLayouts.width(66, "B", 14, false), KeyboardLayouts.width(78, "N", 14, false), KeyboardLayouts.width(77, "M", 14, false), KeyboardLayouts.width(44, ",", 14, false), KeyboardLayouts.width(46, ".", 14, false), KeyboardLayouts.width(47, "-", 14, true), KeyboardLayouts.fill(344, "SHIFT", false)), ISO_BOTTOM_ROW);
    private static final List<List<KeySpec>> NORDIC_ISO_ROWS_TALL_ENTER = List.of(KeyboardLayouts.row(KeyboardLayouts.width(96, "\u00a7", 14, false), KeyboardLayouts.width(49, "1", 14, true), KeyboardLayouts.width(50, "2", 14, true), KeyboardLayouts.width(51, "3", 14, true), KeyboardLayouts.width(52, "4", 14, true), KeyboardLayouts.width(53, "5", 14, true), KeyboardLayouts.width(54, "6", 14, true), KeyboardLayouts.width(55, "7", 14, true), KeyboardLayouts.width(56, "8", 14, true), KeyboardLayouts.width(57, "9", 14, false), KeyboardLayouts.width(48, "0", 14, false), KeyboardLayouts.width(45, "+", 14, false), KeyboardLayouts.width(61, "\u00a8", 14, false), KeyboardLayouts.width(259, "BKSP", 31, false)), KeyboardLayouts.row(KeyboardLayouts.width(258, "TAB", 21, false), KeyboardLayouts.width(81, "Q", 14, false), KeyboardLayouts.width(87, "W", 14, true), KeyboardLayouts.width(69, "E", 14, false), KeyboardLayouts.width(82, "R", 14, false), KeyboardLayouts.width(84, "T", 14, true), KeyboardLayouts.width(89, "Y", 14, false), KeyboardLayouts.width(85, "U", 14, false), KeyboardLayouts.width(73, "I", 14, false), KeyboardLayouts.width(79, "O", 14, false), KeyboardLayouts.width(80, "P", 14, false), KeyboardLayouts.width(91, "\u00c5", 14, false), KeyboardLayouts.width(93, "^", 14, false), ISO_TALL_ENTER_KEY), KeyboardLayouts.row(KeyboardLayouts.width(280, "CAPS", 24, false), KeyboardLayouts.width(65, "A", 14, true), KeyboardLayouts.width(83, "S", 14, true), KeyboardLayouts.width(68, "D", 14, true), KeyboardLayouts.width(70, "F", 14, false), KeyboardLayouts.width(71, "G", 14, false), KeyboardLayouts.width(72, "H", 14, false), KeyboardLayouts.width(74, "J", 14, false), KeyboardLayouts.width(75, "K", 14, false), KeyboardLayouts.width(76, "L", 14, false), KeyboardLayouts.width(59, "\u00d6", 14, false), KeyboardLayouts.width(39, "\u00c4", 14, false), KeyboardLayouts.width(92, "'", 14, false), ISO_ENTER_ROW_SPACER), KeyboardLayouts.row(KeyboardLayouts.width(340, "SHIFT", 18, false), KeyboardLayouts.width(162, "<", 14, false), KeyboardLayouts.width(90, "Z", 14, false), KeyboardLayouts.width(88, "X", 14, false), KeyboardLayouts.width(67, "C", 14, false), KeyboardLayouts.width(86, "V", 14, false), KeyboardLayouts.width(66, "B", 14, false), KeyboardLayouts.width(78, "N", 14, false), KeyboardLayouts.width(77, "M", 14, false), KeyboardLayouts.width(44, ",", 14, false), KeyboardLayouts.width(46, ".", 14, false), KeyboardLayouts.width(47, "-", 14, true), KeyboardLayouts.fill(344, "SHIFT", false)), ISO_BOTTOM_ROW);
    public static final int MOUSE_SCROLL_UP = -200;
    public static final int MOUSE_SCROLL_DOWN = -201;

    private KeyboardLayouts() {
    }

    public static List<String> defaultHiddenBindingLabels() {
        return KeyboardLayouts.defaultHiddenBindingLabels(MainLayoutPreset.US_QWERTY);
    }

    public static List<String> defaultHiddenBindingLabels(MainLayoutPreset preset) {
        ArrayList<String> labels = new ArrayList<String>();
        for (List<KeySpec> row : preset.rows()) {
            for (KeySpec spec : row) {
                if (spec.spacer || !spec.isDefault || labels.contains(spec.label)) continue;
                labels.add(spec.label);
            }
        }
        return List.copyOf(labels);
    }

    public static String canonicalHiddenBindingLabel(int glfwKey) {
        String label = KeyboardLayouts.keyLabelForGlfwKey(US_QWERTY_ROWS, glfwKey);
        if (label == null || label.isBlank()) {
            return "";
        }
        return label;
    }

    private static String keyLabelForGlfwKey(List<List<KeySpec>> rows, int glfwKey) {
        for (List<KeySpec> row : rows) {
            for (KeySpec spec : row) {
                if (spec.spacer || spec.glfwKey != glfwKey) continue;
                return spec.label;
            }
        }
        return null;
    }

    public static KeyboardLayout buildCenteredUsQwerty(int screenWidth, int screenHeight, int scale, boolean showFKeys) {
        return KeyboardLayouts.buildCenteredMainLayout(screenWidth, screenHeight, scale, showFKeys, MainLayoutPreset.US_QWERTY);
    }

    public static KeyboardLayout buildCenteredMainLayout(int screenWidth, int screenHeight, int scale, boolean showFKeys, MainLayoutPreset preset) {
        List<List<KeySpec>> rows = preset.rows();
        int screenCenterX = screenWidth / 2;
        int screenCenterY = screenHeight / 2;
        int keyHeight = 14 * scale;
        int gap = KeyboardLayouts.scaledPadding(scale);
        int rowStep = keyHeight + gap;
        int totalWidth = KeyboardLayouts.computeReferenceRowWidth(scale, gap, rows);
        int baseTotalWidth = KeyboardLayouts.computeReferenceRowWidth(1, 3, rows);
        int baseCenteredHeight = rows.size() * 14 + (rows.size() - 1) * 3 + 17;
        if (showFKeys) {
            baseCenteredHeight += 20;
        }
        int baseStartX = (screenWidth - baseTotalWidth) / 2;
        int baseStartY = (screenHeight - baseCenteredHeight) / 2;
        int startX = screenCenterX + (baseStartX - screenCenterX) * scale;
        int fRowGap = 6 * scale;
        int layoutTopY = screenCenterY + (baseStartY - screenCenterY) * scale;
        int startY = showFKeys ? layoutTopY + keyHeight + fRowGap : layoutTopY;
        ArrayList<KeyboardKey> keys = new ArrayList<KeyboardKey>();
        if (showFKeys) {
            KeyboardLayouts.buildFKeyRow(keys, startX, layoutTopY, scale, gap);
        }
        int currentY = startY;
        for (List<KeySpec> row : rows) {
            int currentX = startX;
            for (int i = 0; i < row.size(); ++i) {
                KeySpec spec = row.get(i);
                int width = spec.fillRemaining ? totalWidth - (currentX - startX) : spec.baseWidth * scale;
                int height = KeyboardLayouts.scaledHeight(spec, keyHeight, gap);
                KeyboardKeyShape shape = spec.shapeSpec.scale(scale);
                if (!spec.spacer) {
                    keys.add(new KeyboardKey(currentX, currentY, width, height, spec.glfwKey, spec.label, spec.isDefault, false, shape));
                }
                currentX += width;
                if (i >= row.size() - 1) continue;
                currentX += gap;
            }
            currentY += rowStep;
        }
        return KeyboardLayouts.createLayout(keys, 3 * scale);
    }

    public static KeyboardLayout buildAuxiliaryKeysLayout(int screenWidth, int screenHeight, int scale) {
        int keyW = 14 * scale;
        int keyH = 14 * scale;
        int gap = KeyboardLayouts.scaledPadding(scale);
        int centerX = screenWidth / 2;
        int centerY = screenHeight / 2;
        ArrayList<KeyboardKey> keys = new ArrayList<KeyboardKey>();
        int cols = 7;
        int rows = 5;
        int extraGap = gap * 2;
        int numpadStartCol = 3;
        int mouseGridW = 62;
        int mouseGridH = 82;
        int mouseW = mouseGridW * scale;
        int mouseH = mouseGridH * scale;
        int baseGap = 3;
        int baseKeyW = 14;
        int baseExtraGap = baseGap * 2;
        int baseKbWidth = cols * baseKeyW + (cols - 1) * baseGap + baseExtraGap;
        int baseKbHeight = rows * 14 + (rows - 1) * baseGap;
        int baseTotalH = Math.max(baseKbHeight, mouseGridH);
        int baseMouseRightMargin = baseGap * 12;
        int baseKbOffsetFromCenter = baseGap * 6;
        int baseKbStartX = Math.max(baseGap * 3, centerX - baseKbWidth - baseKbOffsetFromCenter);
        int baseMouseX = Math.max(baseKbStartX + baseKbWidth + baseGap * 8, screenWidth - baseMouseRightMargin - mouseGridW);
        int baseStartY = centerY - baseTotalH / 2;
        int baseKbStartY = baseStartY + (baseTotalH - baseKbHeight) / 2;
        int baseMouseY = baseStartY + (baseTotalH - mouseGridH) / 2;
        int kbStartX = centerX + (baseKbStartX - centerX) * scale;
        int mouseX = centerX + (baseMouseX - centerX) * scale;
        int kbStartY = centerY + (baseKbStartY - centerY) * scale;
        int mouseY = centerY + (baseMouseY - centerY) * scale;
        int startX = kbStartX;
        IntFunction<Integer> cellX = col -> {
            int base = startX + col * (keyW + gap);
            if (col >= numpadStartCol) {
                return base + extraGap;
            }
            return base;
        };
        IntFunction<Integer> cellY = row -> kbStartY + row * (keyH + gap);
        keys.add(new KeyboardKey(cellX.apply(0), cellY.apply(0), keyW, keyH, 260, "INS", false));
        keys.add(new KeyboardKey(cellX.apply(1), cellY.apply(0), keyW, keyH, 268, "HOME", false));
        keys.add(new KeyboardKey(cellX.apply(2), cellY.apply(0), keyW, keyH, 266, "PGUP", false));
        keys.add(new KeyboardKey(cellX.apply(3), cellY.apply(0), keyW, keyH, 282, "NUM", false));
        keys.add(new KeyboardKey(cellX.apply(4), cellY.apply(0), keyW, keyH, 331, "/", false));
        keys.add(new KeyboardKey(cellX.apply(5), cellY.apply(0), keyW, keyH, 332, "*", false));
        keys.add(new KeyboardKey(cellX.apply(6), cellY.apply(0), keyW, keyH, 333, "-", false));
        keys.add(new KeyboardKey(cellX.apply(0), cellY.apply(1), keyW, keyH, 261, "DEL", false));
        keys.add(new KeyboardKey(cellX.apply(1), cellY.apply(1), keyW, keyH, 269, "END", false));
        keys.add(new KeyboardKey(cellX.apply(2), cellY.apply(1), keyW, keyH, 267, "PGDN", false));
        keys.add(new KeyboardKey(cellX.apply(3), cellY.apply(1), keyW, keyH, 327, "7", false));
        keys.add(new KeyboardKey(cellX.apply(4), cellY.apply(1), keyW, keyH, 328, "8", false));
        keys.add(new KeyboardKey(cellX.apply(5), cellY.apply(1), keyW, keyH, 329, "9", false));
        keys.add(new KeyboardKey(cellX.apply(6), cellY.apply(1), keyW, keyH * 2 + gap, 334, "+", false));
        keys.add(new KeyboardKey(cellX.apply(3), cellY.apply(2), keyW, keyH, 324, "4", false));
        keys.add(new KeyboardKey(cellX.apply(4), cellY.apply(2), keyW, keyH, 325, "5", false));
        keys.add(new KeyboardKey(cellX.apply(5), cellY.apply(2), keyW, keyH, 326, "6", false));
        keys.add(new KeyboardKey(cellX.apply(1), cellY.apply(3), keyW, keyH, 265, "^", false));
        keys.add(new KeyboardKey(cellX.apply(3), cellY.apply(3), keyW, keyH, 321, "1", false));
        keys.add(new KeyboardKey(cellX.apply(4), cellY.apply(3), keyW, keyH, 322, "2", false));
        keys.add(new KeyboardKey(cellX.apply(5), cellY.apply(3), keyW, keyH, 323, "3", false));
        keys.add(new KeyboardKey(cellX.apply(6), cellY.apply(3), keyW, keyH * 2 + gap, 335, "Enter", false));
        keys.add(new KeyboardKey(cellX.apply(0), cellY.apply(4), keyW, keyH, 263, "<", false));
        keys.add(new KeyboardKey(cellX.apply(1), cellY.apply(4), keyW, keyH, 264, "v", false));
        keys.add(new KeyboardKey(cellX.apply(2), cellY.apply(4), keyW, keyH, 262, ">", false));
        int zeroX = cellX.apply(3);
        keys.add(new KeyboardKey(zeroX, cellY.apply(4), keyW * 2 + gap, keyH, 320, "0", false));
        keys.add(new KeyboardKey(cellX.apply(5), cellY.apply(4), keyW, keyH, 330, ".", false));
        int mbo = -100;
        int cw = scale;
        int ch = scale;
        keys.add(new KeyboardKey(mouseX + 7 * cw, mouseY + 32 * ch, 4 * cw, 10 * ch, mbo + 4, "MB5", false, true));
        keys.add(new KeyboardKey(mouseX + 7 * cw, mouseY + 43 * ch, 4 * cw, 10 * ch, mbo + 3, "MB4", false, true));
        keys.add(new KeyboardKey(mouseX + 12 * cw, mouseY + 1 * ch, 16 * cw, 16 * ch, -200, "S^", false, true));
        keys.add(new KeyboardKey(mouseX + 29 * cw, mouseY + 18 * ch, 4 * cw, 13 * ch, mbo + 2, "MMB", false, true));
        keys.add(new KeyboardKey(mouseX + 12 * cw, mouseY + 32 * ch, 16 * cw, 13 * ch, -201, "Sv", false, true));
        keys.add(new KeyboardKey(mouseX + 12 * cw, mouseY + 1 * ch, 16 * cw, 44 * ch, mbo + 0, "LMB", false, true));
        keys.add(new KeyboardKey(mouseX + 34 * cw, mouseY + 1 * ch, 16 * cw, 44 * ch, mbo + 1, "RMB", false, true));
        int[] mouseDevice = new int[]{mouseX, mouseY, mouseW, mouseH};
        return KeyboardLayouts.createLayout(keys, 3 * scale, mouseDevice);
    }

    public static int scaledPadding(int scale) {
        return 3 * scale;
    }

    private static void buildFKeyRow(List<KeyboardKey> keys, int startX, int y, int scale, int innerGap) {
        int fKeyW = 16 * scale;
        int fKeyH = 14 * scale;
        int groupGap = 15 * scale;
        int currentX = startX;
        for (int i = 0; i < F_KEY_CODES.length; ++i) {
            if (i == 4 || i == 8) {
                currentX += groupGap;
            } else if (i > 0) {
                currentX += innerGap;
            }
            keys.add(new KeyboardKey(currentX, y, fKeyW, fKeyH, F_KEY_CODES[i], F_KEY_LABELS[i], false));
            currentX += fKeyW;
        }
    }

    private static KeyboardLayout createLayout(List<KeyboardKey> keys, int housingPad) {
        return KeyboardLayouts.createLayout(keys, housingPad, null);
    }

    private static KeyboardLayout createLayout(List<KeyboardKey> keys, int housingPad, int[] mouseDeviceBounds) {
        if (keys.isEmpty()) {
            return new KeyboardLayout(List.of(), 0, 0, 0, 0, 0, 0, 0, 0);
        }
        int minX = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int minY = Integer.MAX_VALUE;
        int maxY = Integer.MIN_VALUE;
        for (KeyboardKey key : keys) {
            if (key.isMouseKey) continue;
            minX = Math.min(minX, key.x);
            maxX = Math.max(maxX, key.x + key.width);
            minY = Math.min(minY, key.y);
            maxY = Math.max(maxY, key.y + key.height);
        }
        if (minX == Integer.MAX_VALUE) {
            return new KeyboardLayout(keys, 0, 0, 0, 0, 0, 0, 0, 0, mouseDeviceBounds);
        }
        int housingX = minX - housingPad;
        int housingY = minY - housingPad;
        int housingWidth = maxX - minX + housingPad * 2;
        int housingHeight = maxY - minY + housingPad * 2;
        return new KeyboardLayout(keys, minX, maxX, minY, maxY, housingX, housingY, housingWidth, housingHeight, mouseDeviceBounds);
    }

    private static int computeReferenceRowWidth(int scale, int gap, List<List<KeySpec>> rows) {
        int widest = 0;
        for (List<KeySpec> row : rows) {
            int width = 0;
            for (int i = 0; i < row.size(); ++i) {
                KeySpec spec = row.get(i);
                if (!spec.fillRemaining) {
                    width += spec.baseWidth * scale;
                }
                if (i >= row.size() - 1) continue;
                width += gap;
            }
            widest = Math.max(widest, width);
        }
        return widest;
    }

    private static List<KeySpec> row(KeySpec ... keys) {
        return List.of(keys);
    }

    private static int scaledHeight(KeySpec spec, int keyHeight, int gap) {
        return keyHeight * spec.rowSpan + gap * (spec.rowSpan - 1);
    }

    private static KeySpec width(int glfwKey, String label, int baseWidth, boolean isDefault) {
        return new KeySpec(glfwKey, label, baseWidth, false, isDefault);
    }

    private static KeySpec fill(int glfwKey, String label, boolean isDefault) {
        return new KeySpec(glfwKey, label, 0, true, isDefault, false);
    }

    private static KeySpec spacer(int baseWidth) {
        return new KeySpec(-1, "", baseWidth, false, false, true);
    }

    private static KeySpec shape(KeySpec spec, KeyShapeSpec shapeSpec) {
        return spec.withShape(shapeSpec);
    }

    private static KeySpec spanRows(KeySpec spec, int rowSpan) {
        return spec.withRowSpan(rowSpan);
    }

    public static enum MainLayoutPreset {
        US_QWERTY("ui.layout.us_qwerty", "US", US_QWERTY_ROWS, true),
        UK_QWERTY("ui.layout.uk_qwerty", "UK", UK_QWERTY_ROWS_TALL_ENTER, true),
        ABNT2("ui.layout.abnt2", "BR", ABNT2_ROWS_TALL_ENTER, true),
        FRENCH_AZERTY("ui.layout.french_azerty", "FR", FRENCH_AZERTY_ROWS_TALL_ENTER, true),
        BELGIAN_AZERTY("ui.layout.belgian_azerty", "BE", BELGIAN_AZERTY_ROWS_TALL_ENTER, true),
        GERMAN_QWERTZ("ui.layout.german_qwertz", "DE", GERMAN_QWERTZ_ROWS_TALL_ENTER, true),
        SWISS_QWERTZ("ui.layout.swiss_qwertz", "CH", SWISS_QWERTZ_ROWS_TALL_ENTER, true),
        SPANISH("ui.layout.spanish", "ES", SPANISH_ROWS_TALL_ENTER, true),
        ITALIAN("ui.layout.italian", "IT", ITALIAN_ROWS_TALL_ENTER, true),
        NORDIC_ISO("ui.layout.nordic_iso", "NORD", NORDIC_ISO_ROWS_TALL_ENTER, true),
        AZERTY("ui.layout.french_azerty", "FR", FRENCH_AZERTY_ROWS_TALL_ENTER, false),
        QWERTZ("ui.layout.german_qwertz", "DE", GERMAN_QWERTZ_ROWS_TALL_ENTER, false);

        private static final List<MainLayoutPreset> SELECTABLE;
        private final String displayNameKey;
        private final String buttonLabel;
        private final List<List<KeySpec>> rows;
        private final boolean selectable;

        private MainLayoutPreset(String displayNameKey, String buttonLabel, List<List<KeySpec>> rows, boolean selectable) {
            this.displayNameKey = displayNameKey;
            this.buttonLabel = buttonLabel;
            this.rows = rows;
            this.selectable = selectable;
        }

        public String displayName() {
            return AtlasText.text(this.displayNameKey, new Object[0]);
        }

        public String buttonLabel() {
            return this.buttonLabel;
        }

        public boolean selectable() {
            return this.selectable;
        }

        public static List<MainLayoutPreset> selectableValues() {
            return SELECTABLE;
        }

        public MainLayoutPreset next() {
            MainLayoutPreset current;
            List<MainLayoutPreset> presets = MainLayoutPreset.selectableValues();
            int index = presets.indexOf((Object)(current = this.selectableEquivalent()));
            int nextIndex = index < 0 ? 0 : (index + 1) % presets.size();
            return presets.get(nextIndex);
        }

        public MainLayoutPreset selectableEquivalent() {
            switch (this) {
                case AZERTY: {
                    return FRENCH_AZERTY;
                }
                case QWERTZ: {
                    return GERMAN_QWERTZ;
                }
            }
            return this;
        }

        private List<List<KeySpec>> rows() {
            return this.rows;
        }

        static {
            SELECTABLE = List.of(US_QWERTY, UK_QWERTY, ABNT2, FRENCH_AZERTY, BELGIAN_AZERTY, GERMAN_QWERTZ, SWISS_QWERTZ, SPANISH, ITALIAN, NORDIC_ISO);
        }
    }

    private static final class KeySpec {
        final int glfwKey;
        final String label;
        final int baseWidth;
        final boolean fillRemaining;
        final boolean isDefault;
        final boolean spacer;
        final int rowSpan;
        final KeyShapeSpec shapeSpec;

        KeySpec(int glfwKey, String label, int baseWidth, boolean fillRemaining, boolean isDefault) {
            this(glfwKey, label, baseWidth, fillRemaining, isDefault, false, 1, KeyShapeSpec.rectangle());
        }

        KeySpec(int glfwKey, String label, int baseWidth, boolean fillRemaining, boolean isDefault, boolean spacer) {
            this(glfwKey, label, baseWidth, fillRemaining, isDefault, spacer, 1, KeyShapeSpec.rectangle());
        }

        KeySpec(int glfwKey, String label, int baseWidth, boolean fillRemaining, boolean isDefault, boolean spacer, int rowSpan, KeyShapeSpec shapeSpec) {
            this.glfwKey = glfwKey;
            this.label = label;
            this.baseWidth = baseWidth;
            this.fillRemaining = fillRemaining;
            this.isDefault = isDefault;
            this.spacer = spacer;
            this.rowSpan = Math.max(1, rowSpan);
            this.shapeSpec = shapeSpec == null ? KeyShapeSpec.rectangle() : shapeSpec;
        }

        KeySpec withRowSpan(int rowSpan) {
            return new KeySpec(this.glfwKey, this.label, this.baseWidth, this.fillRemaining, this.isDefault, this.spacer, rowSpan, this.shapeSpec);
        }

        KeySpec withShape(KeyShapeSpec shapeSpec) {
            return new KeySpec(this.glfwKey, this.label, this.baseWidth, this.fillRemaining, this.isDefault, this.spacer, this.rowSpan, shapeSpec);
        }
    }

    private static final class KeyShapeSpec {
        private static final KeyShapeSpec RECTANGLE = new KeyShapeSpec(0, 0, 0, 0, 0);
        final int splitBaseY;
        final int topInsetLeft;
        final int topInsetRight;
        final int bottomInsetLeft;
        final int bottomInsetRight;

        private KeyShapeSpec(int splitBaseY, int topInsetLeft, int topInsetRight, int bottomInsetLeft, int bottomInsetRight) {
            this.splitBaseY = Math.max(0, splitBaseY);
            this.topInsetLeft = Math.max(0, topInsetLeft);
            this.topInsetRight = Math.max(0, topInsetRight);
            this.bottomInsetLeft = Math.max(0, bottomInsetLeft);
            this.bottomInsetRight = Math.max(0, bottomInsetRight);
        }

        static KeyShapeSpec rectangle() {
            return RECTANGLE;
        }

        static KeyShapeSpec sectioned(int splitBaseY, int topInsetLeft, int topInsetRight, int bottomInsetLeft, int bottomInsetRight) {
            if (splitBaseY <= 0 && topInsetLeft == 0 && topInsetRight == 0 && bottomInsetLeft == 0 && bottomInsetRight == 0) {
                return RECTANGLE;
            }
            return new KeyShapeSpec(splitBaseY, topInsetLeft, topInsetRight, bottomInsetLeft, bottomInsetRight);
        }

        KeyboardKeyShape scale(int scale) {
            if (this == RECTANGLE) {
                return KeyboardKeyShape.rectangle();
            }
            return KeyboardKeyShape.sectioned(this.splitBaseY * scale, this.topInsetLeft * scale, this.topInsetRight * scale, this.bottomInsetLeft * scale, this.bottomInsetRight * scale);
        }
    }
}

