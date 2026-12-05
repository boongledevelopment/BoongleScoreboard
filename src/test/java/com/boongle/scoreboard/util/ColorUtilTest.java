package com.boongle.scoreboard.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ColorUtilTest {

    @Test
    void unescapesCustomResourcePackUnicodeGlyphs() {
        assertEquals("\uE001 Hello", ColorUtil.unescapeUnicode("\\uE001 Hello"));
        assertEquals("A\uF801B", ColorUtil.unescapeUnicode("A\\uF801B"));
    }
}
