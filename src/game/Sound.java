package game;

import chessPiece.Bishop;
import chessPiece.Knight;
import chessPiece.Pawn;
import chessPiece.Piece;
import chessPiece.Queen;
import chessPiece.Rook;

// 효과음 종류. 파일은 프로젝트 루트의 sounds/ 폴더에 있다. (tools/make_sounds.py 로 생성)
public enum Sound {
	// 1차: 기본 진행
	GAME_START("game_start.wav"),   // 시작 화면에서 스페이스바
	CLICK("click.wav"),             // 버튼, 보관함 카드 클릭
	SELECT("select.wav"),           // 말 선택
	MOVE("move.wav"),               // 말 이동
	CAPTURE("capture.wav"),         // 상대 말 잡기 (전용 소리가 없는 말)
	INVALID("invalid.wav"),         // 불가 동작 (얼음 걸린 말 선택 등)
	TURN_CHANGE("turn_change.wav"), // 턴 넘김
	CHECK("check.wav"),             // 체크
	CHECKMATE("checkmate.wav"),     // 체크메이트, 승리
	CARD_CELL("card_cell.wav"),     // 숨은 발판 밟음
	CARD_FLIP("card_flip.wav"),     // 카드 팝업 뒤집힘

	// 2차: 카드 등급 연출 (Card 의 등급 상수 순서와 같게 둔다)
	GRADE_NORMAL("grade_normal.wav"),
	GRADE_RARE("grade_rare.wav"),
	GRADE_EPIC("grade_epic.wav"),
	GRADE_LEGENDARY("grade_legendary.wav"),
	GRADE_DANGER("grade_danger.wav"),
	GRADE_FATAL("grade_fatal.wav"),
	GRADE_DESPAIR("grade_despair.wav"),

	// 3차: 카드 효과
	CARD_USE("card_use.wav"),         // 전용 소리가 없는 카드 공통
	ICE("ice.wav"),                   // 얼음!
	WALL("wall.wav"),                 // 성벽
	SHIELD("shield.wav"),             // 천사의 가호 (보호막이 막을 때도)
	EARTHQUAKE("earthquake.wav"),     // 땅울림
	MARCH("march.wav"),               // 각개전투
	PROMOTION("promotion.wav"),       // 벼락출세
	PIECE_REMOVE("piece_remove.wav"), // 말이 사라질 때 (폰 가출, 물귀신, 몰락한 여왕 등)

	// 4차: 잡힌 말별 소리
	CAPTURE_PAWN("capture_pawn.wav"),     // 폰: 가벼운 '톡'
	CAPTURE_KNIGHT("capture_knight.wav"), // 나이트: 말발굽 '따각 따각'
	CAPTURE_BISHOP("capture_bishop.wav"), // 비숍: 종소리
	CAPTURE_ROOK("capture_rook.wav"),     // 룩: 돌탑 무너지는 소리
	CAPTURE_QUEEN("capture_queen.wav");   // 퀸: 쿵! + 흩어지는 유리 소리

	private final String file;

	Sound(String file) {
		this.file = file;
	}

	public String getFile() {
		return file;
	}

	// 등급 상수(Card.NORMAL=0 ~ Card.DESPAIR=6)에 맞는 등급 효과음
	public static Sound ofGrade(int grade) {
		Sound[] grades = { GRADE_NORMAL, GRADE_RARE, GRADE_EPIC, GRADE_LEGENDARY,
				GRADE_DANGER, GRADE_FATAL, GRADE_DESPAIR };
		if (grade < 0 || grade >= grades.length) return CARD_FLIP;
		return grades[grade];
	}

	// 잡힌 말에 맞는 소리
	public static Sound ofCaptured(Piece captured) {
		if (captured instanceof Pawn) return CAPTURE_PAWN;
		if (captured instanceof Knight) return CAPTURE_KNIGHT;
		if (captured instanceof Bishop) return CAPTURE_BISHOP;
		if (captured instanceof Rook) return CAPTURE_ROOK;
		if (captured instanceof Queen) return CAPTURE_QUEEN;
		return CAPTURE;
	}
}
