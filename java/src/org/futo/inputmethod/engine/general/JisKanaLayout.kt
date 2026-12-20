package org.futo.inputmethod.engine.general

import android.view.KeyEvent

/** The kana printed on one key of a JIS keyboard, without and with Shift. */
internal data class JisKanaKey(val unshifted: String, val shifted: String = unshifted)

/**
 * Kana input (かな入力) as in JIS X 6002, keyed by Android key code. Android
 * derives key codes from the physical key position, so this table holds no
 * matter which character layout the system has chosen for the keyboard.
 */
internal val jisKanaKeys: Map<Int, JisKanaKey> = mapOf(
    KeyEvent.KEYCODE_1 to JisKanaKey("ぬ"),
    KeyEvent.KEYCODE_2 to JisKanaKey("ふ"),
    KeyEvent.KEYCODE_3 to JisKanaKey("あ", "ぁ"),
    KeyEvent.KEYCODE_4 to JisKanaKey("う", "ぅ"),
    KeyEvent.KEYCODE_5 to JisKanaKey("え", "ぇ"),
    KeyEvent.KEYCODE_6 to JisKanaKey("お", "ぉ"),
    KeyEvent.KEYCODE_7 to JisKanaKey("や", "ゃ"),
    KeyEvent.KEYCODE_8 to JisKanaKey("ゆ", "ゅ"),
    KeyEvent.KEYCODE_9 to JisKanaKey("よ", "ょ"),
    KeyEvent.KEYCODE_0 to JisKanaKey("わ", "を"),
    KeyEvent.KEYCODE_MINUS to JisKanaKey("ほ"),
    // The ^ key, where US keyboards have =.
    KeyEvent.KEYCODE_EQUALS to JisKanaKey("へ"),
    KeyEvent.KEYCODE_YEN to JisKanaKey("ー"),

    KeyEvent.KEYCODE_Q to JisKanaKey("た"),
    KeyEvent.KEYCODE_W to JisKanaKey("て"),
    KeyEvent.KEYCODE_E to JisKanaKey("い", "ぃ"),
    KeyEvent.KEYCODE_R to JisKanaKey("す"),
    KeyEvent.KEYCODE_T to JisKanaKey("か"),
    KeyEvent.KEYCODE_Y to JisKanaKey("ん"),
    KeyEvent.KEYCODE_U to JisKanaKey("な"),
    KeyEvent.KEYCODE_I to JisKanaKey("に"),
    KeyEvent.KEYCODE_O to JisKanaKey("ら"),
    KeyEvent.KEYCODE_P to JisKanaKey("せ"),
    // The @ key, where US keyboards have [.
    KeyEvent.KEYCODE_LEFT_BRACKET to JisKanaKey("゛"),
    // The [ key, where US keyboards have ].
    KeyEvent.KEYCODE_RIGHT_BRACKET to JisKanaKey("゜", "「"),

    KeyEvent.KEYCODE_A to JisKanaKey("ち"),
    KeyEvent.KEYCODE_S to JisKanaKey("と"),
    KeyEvent.KEYCODE_D to JisKanaKey("し"),
    KeyEvent.KEYCODE_F to JisKanaKey("は"),
    KeyEvent.KEYCODE_G to JisKanaKey("き"),
    KeyEvent.KEYCODE_H to JisKanaKey("く"),
    KeyEvent.KEYCODE_J to JisKanaKey("ま"),
    KeyEvent.KEYCODE_K to JisKanaKey("の"),
    KeyEvent.KEYCODE_L to JisKanaKey("り"),
    KeyEvent.KEYCODE_SEMICOLON to JisKanaKey("れ"),
    // The : key, where US keyboards have '.
    KeyEvent.KEYCODE_APOSTROPHE to JisKanaKey("け"),
    // The ] key, which JIS keyboards have left of Enter.
    KeyEvent.KEYCODE_BACKSLASH to JisKanaKey("む", "」"),

    KeyEvent.KEYCODE_Z to JisKanaKey("つ", "っ"),
    KeyEvent.KEYCODE_X to JisKanaKey("さ"),
    KeyEvent.KEYCODE_C to JisKanaKey("そ"),
    KeyEvent.KEYCODE_V to JisKanaKey("ひ"),
    KeyEvent.KEYCODE_B to JisKanaKey("こ"),
    KeyEvent.KEYCODE_N to JisKanaKey("み"),
    KeyEvent.KEYCODE_M to JisKanaKey("も"),
    KeyEvent.KEYCODE_COMMA to JisKanaKey("ね", "、"),
    KeyEvent.KEYCODE_PERIOD to JisKanaKey("る", "。"),
    KeyEvent.KEYCODE_SLASH to JisKanaKey("め", "・"),
    KeyEvent.KEYCODE_RO to JisKanaKey("ろ"),
)

/** 無変換 on PC keyboards and 英数 on Mac keyboards, left of the spacebar. */
internal val jisAlphanumericModeKeys = setOf(
    KeyEvent.KEYCODE_MUHENKAN,
    KeyEvent.KEYCODE_EISU,
)

/**
 * 変換 on PC keyboards and かな on Mac keyboards, right of the spacebar, and
 * カタカナ/ひらがな, which compact PC keyboards put there instead of 変換.
 */
internal val jisKanaModeKeys = setOf(
    KeyEvent.KEYCODE_HENKAN,
    KeyEvent.KEYCODE_KANA,
    KeyEvent.KEYCODE_KATAKANA_HIRAGANA,
)
