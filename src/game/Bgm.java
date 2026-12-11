package game;

// 배경음악 종류. 파일은 sounds/ 폴더에 있고, 화면이 바뀔 때 SoundManager.playBgm() 으로 바꿔 튼다.
public enum Bgm {
	START("bgm_start.wav"), // 시작 화면
	GAME("bgm_game.wav");   // 게임 화면

	private final String file;

	Bgm(String file) {
		this.file = file;
	}

	public String getFile() {
		return file;
	}
}
