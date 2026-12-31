package net.vsh33.craftableendportal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;

class LangParityTest {
	private static final Gson GSON = new Gson();
	private static final Path LANG = Path.of("src/main/resources/assets/craftableendportal/lang");

	@Test
	void languageKeysMatch() throws IOException {
		Map<String, String> en = read("en_us.json");
		assertFalse(en.isEmpty());
		for (String file : new String[] {"pl_pl.json", "zh_cn.json", "de_de.json", "fr_fr.json"}) {
			Map<String, String> other = read(file);
			assertEquals(new TreeSet<>(en.keySet()), new TreeSet<>(other.keySet()), "Key mismatch in " + file);
			for (String key : en.keySet()) {
				assertEquals(placeholders(en.get(key)), placeholders(other.get(key)), "Placeholder mismatch for " + key + " in " + file);
				assertFalse(other.get(key).isBlank(), "Empty translation for " + key + " in " + file);
			}
		}
	}

	private static Map<String, String> read(String name) throws IOException {
		try (Reader reader = Files.newBufferedReader(LANG.resolve(name))) {
			return GSON.fromJson(reader, new TypeToken<Map<String, String>>() {}.getType());
		}
	}

	private static Set<String> placeholders(String value) {
		Set<String> found = new TreeSet<>();
		java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("%(?:\\d+\\$)?[a-zA-Z%]").matcher(value);
		while (matcher.find()) {
			found.add(matcher.group());
		}
		return found;
	}
}
