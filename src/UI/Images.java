package UI;

import java.awt.Image;
import java.awt.image.BufferedImage;
import java.util.ArrayDeque;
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
		Image img = raw.get(path);
		if (img == null) {
			img = new ImageIcon(path).getImage();
			raw.put(path, img);
		}
		return img;
	}

	// 원본 이미지를 w x h 로 줄인 아이콘
	public static ImageIcon icon(String path, int w, int h) {
		String key = path + "@" + w + "x" + h;
		ImageIcon icon = scaledByPath.get(key);
		if (icon == null) {
			icon = new ImageIcon(get(path).getScaledInstance(w, h, Image.SCALE_SMOOTH));
			scaledByPath.put(key, icon);
		}
		return icon;
	}

	// 이미 가진 Image(말의 getImage() 등)를 size x size 로 줄인 아이콘
	public static ImageIcon icon(Image img, int size) {
		if (img == null) return null;
		Map<Integer, ImageIcon> sizes = sizeMap(img);
		ImageIcon icon = sizes.get(size);
		if (icon == null) {
			icon = new ImageIcon(img.getScaledInstance(size, size, Image.SCALE_SMOOTH));
			sizes.put(size, icon);
		}
		return icon;
	}

	// 흰 배경을 투명하게 만든 이미지 (가장자리에서 이어진 흰색만 지운다 → 캐릭터 안의 흰색은 남는다)
	public static Image withoutWhiteBackground(String path) {
		String key = path + "#cut";
		Image cached = raw.get(key);
		if (cached != null) return cached;   //이미 만든 적 있으면 그대로

		ImageIcon icon = new ImageIcon(path);
		int w = icon.getIconWidth(), h = icon.getIconHeight();
		if (w <= 0 || h <= 0) {
			raw.put(key, icon.getImage());
			return icon.getImage();
		}
		BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
		img.getGraphics().drawImage(icon.getImage(), 0, 0, null);

		boolean[] seen = new boolean[w * h];
		ArrayDeque<Integer> queue = new ArrayDeque<>();
		for (int x = 0; x < w; x++) { queue.add(x); queue.add((h - 1) * w + x); }
		for (int y = 0; y < h; y++) { queue.add(y * w); queue.add(y * w + w - 1); }
		while (!queue.isEmpty()) {
			int i = queue.poll();
			if (seen[i]) continue;
			seen[i] = true;
			int rgb = img.getRGB(i % w, i / w);
			int r = (rgb >> 16) & 255, g = (rgb >> 8) & 255, b = rgb & 255;
			if (r < 235 || g < 235 || b < 235) continue; // 흰색이 아니면 멈춤
			img.setRGB(i % w, i / w, 0);
			int x = i % w, y = i / w;
			if (x > 0) queue.add(i - 1);
			if (x < w - 1) queue.add(i + 1);
			if (y > 0) queue.add(i - w);
			if (y < h - 1) queue.add(i + w);
		}
		raw.put(key, img);
		return img;
	}

	// 같은 이미지를 w x h 로 줄인 아이콘 (원본이 Image 일 때)
	public static ImageIcon icon(Image img, int w, int h) {
		if (img == null) return null;
		Map<Integer, ImageIcon> sizes = sizeMap(img);
		int key = w * 100000 + h;
		ImageIcon icon = sizes.get(key);
		if (icon == null) {
			icon = new ImageIcon(img.getScaledInstance(w, h, Image.SCALE_SMOOTH));
			sizes.put(key, icon);
		}
		return icon;
	}

	// 이미지별 크기 저장소 (없으면 새로 만든다)
	private static Map<Integer, ImageIcon> sizeMap(Image img) {
		Map<Integer, ImageIcon> sizes = scaledByImage.get(img);
		if (sizes == null) {
			sizes = new HashMap<>();
			scaledByImage.put(img, sizes);
		}
		return sizes;
	}

	// 말 사진. name 은 "king", "queen", "rook", "bishop", "knight", "pawn"
	public static Image piece(String name, int team) {
		return get("images/" + (team == Piece.WHITE ? "white_" : "black_") + name + ".png");
	}
}
