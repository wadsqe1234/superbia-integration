package com.superbia.integration.pinyin;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class PinyinMatcherTest {
    private static PinyinMatcher matcher;

    @BeforeAll
    static void loadDictionary() {
        matcher = PinyinMatcher.loadDefault();
    }

    @Test
    void bundledDictionaryIsLoaded() {
        assertTrue(matcher.dictionarySize() > 20000, "expected a large bundled dictionary");
        assertTrue(PinyinDictionary.loadDefault().contains('铁'));
    }

    @Test
    void fullPinyinSpacesAndInitials() {
        assertTrue(matcher.matches("铁锭", "tieding"));
        assertTrue(matcher.matches("铁锭", "tie ding"));
        assertTrue(matcher.matches("铁锭", "td"));
        assertTrue(matcher.matches("铁锭", "eding"), "substring inside a syllable sequence");
        assertTrue(matcher.matches("羊毛", "yangmao"));
        assertTrue(matcher.matches("羊毛", "yang mao"));
        assertTrue(matcher.matches("羊毛", "ym"));
        assertFalse(matcher.matches("铁锭", "yangmao"));
        assertFalse(matcher.matches("羊毛", "td"));
    }

    @Test
    void initialsSubstringOfLongName() {
        // 下界合金锭 -> xia jie he jin ding, initials x j h j d
        assertTrue(matcher.matches("下界合金锭", "xjhjd"));
        assertTrue(matcher.matches("下界合金锭", "hjd"));
        assertTrue(matcher.matches("下界合金锭", "xiajie"));
        assertTrue(matcher.matches("下界合金锭", "hejinding"));
        assertTrue(matcher.matches("下界合金锭", "ejin"), "substring across syllable boundary");
        assertFalse(matcher.matches("下界合金锭", "zhongwen"));
    }

    @Test
    void polyphonicCharactersMatchAllReadings() {
        assertTrue(matcher.matches("长", "chang"));
        assertTrue(matcher.matches("长", "zhang"));
        assertTrue(matcher.matches("重", "zhong"));
        assertTrue(matcher.matches("重", "chong"));
        assertTrue(matcher.matches("行", "xing"));
        assertTrue(matcher.matches("行", "hang"));
        assertTrue(matcher.matches("乐", "le"));
        assertTrue(matcher.matches("乐", "yue"));
        assertTrue(matcher.matches("长剑", "changjian"));
        assertTrue(matcher.matches("长剑", "zhangjian"));
        assertTrue(matcher.matches("重复", "chongfu"));
        assertTrue(matcher.matches("音乐", "yinyue"));
    }

    @Test
    void mixedChineseAndLatinNames() {
        assertTrue(matcher.matches("铁锭 Ingot", "tieding"));
        assertTrue(matcher.matches("铁锭 Ingot", "ingot"));
        assertTrue(matcher.matches("铁锭 Ingot", "tieding ingot"));
        assertFalse(matcher.matches("铁锭 Ingot", "iron"));
    }

    @Test
    void casePunctuationAndToneMarksAreNormalized() {
        assertTrue(matcher.matches("铁锭", "  TIE DING "));
        assertTrue(matcher.matches("铁锭", "tie-ding"));
        assertTrue(matcher.matches("铁锭", "tiě dìng"));
        assertTrue(matcher.matches("羊毛", "YángMáo!"));
        assertTrue(matcher.matches("女", "nv"));
        assertTrue(matcher.matches("女", "nu"), "v/u style input for ü is accepted");
    }

    @Test
    void emptySymbolOnlyAndNonHanInputsAreRejected() {
        assertFalse(matcher.matches("铁锭", ""));
        assertFalse(matcher.matches("铁锭", "   "));
        assertFalse(matcher.matches("铁锭", "!!!"));
        assertFalse(matcher.matches("铁锭", "铁锭"), "Chinese characters are matched by the built-in search");
        assertFalse(matcher.matches("Iron Ingot", "iron"), "names without Han characters defer to built-in search");
        assertFalse(matcher.matches("TNT", "tnt"));
        assertFalse(matcher.matches("", "tieding"));
        assertFalse(matcher.matches("铁锭", null));
    }
}
