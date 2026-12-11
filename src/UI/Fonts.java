package UI;

import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

// 한글과 영문/기호가 모두 들어 있는 글꼴을 고른다. (맥: Apple SD Gothic Neo, 윈도우: 맑은 고딕)
// 기본 "SansSerif" 는 컴퓨터에 따라 '!' 같은 기호가 안 그려지는 경우가 있다.
public class Fonts {
	private static final String[] CANDIDATES = { "Apple SD Gothic Neo", "Malgun Gothic", "맑은 고딕", "NanumGothic", "나눔고딕" };
	private static String family;

	public static Font get(int style, int size) {
		if (family == null) {
			Set<String> installed = new HashSet<>(Arrays.asList(
					GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
			family = "SansSerif";
			for (String name : CANDIDATES) {
				if (installed.contains(name)) { family = name; break; }
			}
		}
		return new Font(family, style, size);
	}
}
