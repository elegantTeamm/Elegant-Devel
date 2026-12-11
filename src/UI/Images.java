package UI;

import java.awt.Image;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;

import javax.swing.ImageIcon;

import chessPiece.Piece;

// 이미지 불러오기 + 크기 맞춘 아이콘 캐시. 같은 사진을 여러 번 읽거나 매번 축소하지 않게 한다.
public class Images {
	private static final Map<String, Image> raw = new HashMap<>();
	private static final Map<String, ImageIcon> scaledByPath = new HashMap<>();
	private static final Map<Image, Map<Integer, ImageIcon>> scaledByImage = new IdentityHashMap<>();

	// 원본 이미지 (예: "images/ice.png")
	public static Image get(String path) {
		return raw.computeIfAbsent(path, p -> new ImageIcon(p).getImage());
	}

	// 원본 이미지를 w x h 로 줄인 아이콘
	public static ImageIcon icon(String path, int w, int h) {
		return scaledByPath.computeIfAbsent(path + "@" + w + "x" + h,
				k -> new ImageIcon(get(path).getScaledInstance(w, h, Image.SCALE_SMOOTH)));
	}

	// 이미 가진 Image(말의 getImage() 등)를 size x size 로 줄인 아이콘
	public static ImageIcon icon(Image img, int size) {
		if (img == null) return null;
		return scaledByImage.computeIfAbsent(img, k -> new HashMap<>())
				.computeIfAbsent(size, s -> new ImageIcon(img.getScaledInstance(s, s, Image.SCALE_SMOOTH)));
	}

	// 말 사진. name 은 "king", "queen", "rook", "bishop", "knight", "pawn"
	public static Image piece(String name, int team) {
		return get("images/" + (team == Piece.WHITE ? "white_" : "black_") + name + ".png");
	}
}
