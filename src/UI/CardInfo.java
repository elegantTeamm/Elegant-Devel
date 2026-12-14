package UI;

import java.awt.Color;
import java.io.File;
import java.util.HashMap;
import java.util.Map;

import card.Card;

// 카드를 화면에 보여줄 때 필요한 정보 (등급 이름, 색, 뒷면 사진, 효과 설명)
public class CardInfo {
	private static final String[] GRADE_NAMES = { "일반", "희귀", "전설", "레전더리", "위험", "치명", "절망" };

	private static final Color[] GRADE_COLORS = {
		new Color(70, 130, 230),   // 일반: 파랑
		new Color(150, 90, 220),   // 희귀: 보라
		new Color(230, 180, 40),   // 전설: 금색
		new Color(40, 180, 120),   // 레전더리: 초록
		new Color(240, 140, 40),   // 위험: 주황
		new Color(220, 50, 50),    // 치명: 빨강
		new Color(170, 40, 140),   // 절망: 진보라
	};

	private static final String[] BACK_IMAGES = {
		"images/card_back_common.jpg", "images/card_back_rare.jpg", "images/card_back_legend.jpg",
		"images/card_back_legendary.jpg", "images/card_back_danger.jpg", "images/card_back_fatal.jpg",
		"images/card_back_despair.jpg",
	};

	private static final Map<String, String> DESCRIPTIONS = new HashMap<>();
	static {
		DESCRIPTIONS.put("SneakStepCard", "아군 말 1개를 방향 상관없이 1칸 이동한다.");
		DESCRIPTIONS.put("IceCard", "상대 말 1개(퀸·킹 제외)를 다음 턴 동안 움직이지 못하게 한다.");
		DESCRIPTIONS.put("MarchCard", "자신의 모든 폰이 한 칸 앞으로 전진한다.");
		DESCRIPTIONS.put("PawnReviveCard", "잡힌 폰 하나를 자기 시작 구역의 빈 칸에 부활시킨다.");
		DESCRIPTIONS.put("PromotionCard", "자신의 폰 하나를 나이트 또는 비숍으로 즉시 승급한다.");
		DESCRIPTIONS.put("WallCard", "가로로 이어진 빈 칸 3개에 2턴 동안 성벽을 세운다. 어떤 말도 들어가거나 지나갈 수 없다.");
		DESCRIPTIONS.put("DemoteCard", "상대 말 하나(킹 제외)를 3턴 동안 폰처럼만 움직이게 한다.");
		DESCRIPTIONS.put("SkipTurnCard", "상대의 다음 턴을 건너뛴다. 이 카드로 얻은 추가 턴에는 체크메이트할 수 없다.");
		DESCRIPTIONS.put("SacrificeCard", "자신의 말 하나를 희생하고 상대 룩 또는 퀸 하나를 즉시 제거한다.");
		DESCRIPTIONS.put("ShieldCard", "자신의 말 하나(킹·퀸 제외)에 보호막을 씌운다. 상대 공격 1회를 막는다.");
		DESCRIPTIONS.put("EarthquakeCard", "지정한 행 하나에 있는 상대 말을 전부 제거한다.");
		DESCRIPTIONS.put("HolePocketCard", "자신의 보관 카드 하나를 무작위로 버린다.");
		DESCRIPTIONS.put("PawnRunawayCard", "자신의 폰 하나가 랜덤으로 사라진다.");
		DESCRIPTIONS.put("CastawayCard", "자신의 다음 턴을 건너뛴다. 체크 상태라면 킹만 움직일 수 있다.");
		DESCRIPTIONS.put("BurnoutCard", "자신의 말 중 랜덤 하나(퀸·킹 제외)가 게임 끝까지 전진하지 못한다.");
		DESCRIPTIONS.put("BetrayalCard", "상대가 내 폰 하나를 골라 자기 말로 만든다. 이동 방향도 반대가 된다.");
		DESCRIPTIONS.put("FallenQueenCard", "자신의 퀸이 그 자리에서 폰으로 강등된다. 퀸이 없으면 룩 하나가 강등된다.");
	}

	// 카드 앞면 그림 (이름, 능력, 일러스트가 합쳐진 완성본)
	private static final Map<String, String> FRONT_IMAGES = new HashMap<>();
	static {
		FRONT_IMAGES.put("SneakStepCard", "images/card_common_sneak_step.jpg");
		FRONT_IMAGES.put("IceCard", "images/card_common_ice.jpg");
		FRONT_IMAGES.put("MarchCard", "images/card_common_march.jpg");
		FRONT_IMAGES.put("PawnReviveCard", "images/card_common_pawn_revive.jpg");
		FRONT_IMAGES.put("PromotionCard", "images/card_rare_promotion.jpg");
		FRONT_IMAGES.put("WallCard", "images/card_rare_wall.jpg");
		FRONT_IMAGES.put("DemoteCard", "images/card_rare_demote.jpg");
		FRONT_IMAGES.put("SkipTurnCard", "images/card_legend_skip_turn.jpg");
		FRONT_IMAGES.put("SacrificeCard", "images/card_legend_sacrifice.jpg");
		FRONT_IMAGES.put("ShieldCard", "images/card_legend_shield.jpg");
		FRONT_IMAGES.put("EarthquakeCard", "images/card_legendary_earthquake.jpg");
		FRONT_IMAGES.put("HolePocketCard", "images/card_danger_hole_pocket.jpg");
		FRONT_IMAGES.put("PawnRunawayCard", "images/card_danger_pawn_runaway.jpg");
		FRONT_IMAGES.put("CastawayCard", "images/card_danger_castaway.jpg");
		FRONT_IMAGES.put("BurnoutCard", "images/card_fatal_burnout.jpg");
		FRONT_IMAGES.put("BetrayalCard", "images/card_despair_betrayal.jpg");
		FRONT_IMAGES.put("FallenQueenCard", "images/card_despair_fallen_queen.jpg");
	}

	// 카드 앞면 그림 경로. 그림 파일이 없으면 null (그때는 코드로 앞면을 그린다)
	public static String frontImage(Card card) {
		String path = FRONT_IMAGES.get(card.getClass().getSimpleName());
		if (path == null || !new File(path).exists()) return null;
		return path;
	}

	private static int safe(int grade) {
		return (grade >= 0 && grade < GRADE_NAMES.length) ? grade : 0;
	}

	public static String gradeName(int grade) { return GRADE_NAMES[safe(grade)]; }
	public static Color gradeColor(int grade) { return GRADE_COLORS[safe(grade)]; }
	public static String backImage(int grade) { return BACK_IMAGES[safe(grade)]; }

	// 해로운 카드(위험, 치명, 절망)인지
	public static boolean isHarmful(int grade) { return grade >= Card.DANGER; }

	public static String description(Card card) {
		return DESCRIPTIONS.getOrDefault(card.getClass().getSimpleName(), "");
	}
}
