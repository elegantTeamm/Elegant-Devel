package card;

import java.awt.Image;
import game.GameManager;
import game.Player;

public interface Card {
	// 등급 상수
	int NORMAL = 0;      // 일반
	int RARE = 1;        // 희귀
	int EPIC = 2;        // 전설
	int LEGENDARY = 3;   // 레전더리
	int DANGER = 4;      // 위험
	int FATAL = 5;       // 치명
	int DESPAIR = 6;     // 절망
	
	// 대상 종류 (getTargetType의 반환값)
	int TARGET_NONE = 0;           // 대상 필요 없음
	int TARGET_OWN_PIECE = 1;      // 내 말
	int TARGET_ENEMY_PIECE = 2;    // 상대 말
	int TARGET_EMPTY_CELL = 3;     // 빈 칸
	int TARGET_ROW = 4;            // 행 (아무 칸이나 눌러서 그 행 선택)

	int getTargetType();
	boolean canTarget(GameManager gm, Player player, int r, int c);   // 클릭한 칸이 대상으로 맞는지
	void useOn(GameManager gm, Player player, int r, int c);          // 고른 칸에 효과 적용
	
	boolean isOpponentPick();   // 뽑은 사람이 아니라 상대가 대상을 고르는 즉시 카드인가
	
	String getName();
	int getGrade();
	boolean isNow();     // true = 즉시 발동, false = 보관
	Image getImage();
	void use(GameManager gm, Player player);
	boolean isReady();   // false = 아직 효과 구현 안 됨
	
	boolean isTwoStep();   // 대상을 두 번 지정하는 카드인가
	boolean canTarget2(GameManager gm, Player player, int r1, int c1, int r2, int c2);
	void useOn2(GameManager gm, Player player, int r1, int c1, int r2, int c2);
}
