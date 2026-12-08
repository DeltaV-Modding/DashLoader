package dev.notalpha.dashloader.misc;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Regression: languages without a key showed the raw key, and switching kept stale entries.
class TranslationHelperTest {
	private static TranslationHelper load(TranslationHelper helper, String lang) throws Exception {
		Method loadLang = TranslationHelper.class.getDeclaredMethod("loadLang", String.class);
		loadLang.setAccessible(true);
		loadLang.invoke(helper, lang);
		return helper;
	}

	private static TranslationHelper create() throws Exception {
		Constructor<TranslationHelper> ctor = TranslationHelper.class.getDeclaredConstructor();
		ctor.setAccessible(true);
		return ctor.newInstance();
	}

	@Test
	void missingKeysFallBackToEnglish() throws Exception {
		// ru_ru has no entry for the translation cache option
		var helper = load(create(), "ru_ru");
		assertEquals("Translation Cache", helper.get("config.CACHE_LANGUAGE"));
	}

	@Test
	void switchingLanguageReplacesEntries() throws Exception {
		var helper = load(create(), "ru_ru");
		String russian = helper.get("config.CACHE_FONT");
		load(helper, "en_us");
		assertEquals("Font Cache", helper.get("config.CACHE_FONT"));
		assertTrue(!russian.equals("Font Cache"));
	}
}
