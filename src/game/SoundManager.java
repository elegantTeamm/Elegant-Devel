package game;

import java.io.File;
import java.util.EnumMap;
import java.util.Map;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;

// 효과음, 배경음악 재생. 게임 시작 때 loadAll() 로 전부 미리 불러두고 재생만 한다.
// 사용 예: SoundManager.play(Sound.MOVE);
//         SoundManager.play(Sound.ofGrade(card.getGrade()));
//         SoundManager.playBgm(Bgm.GAME);
public class SoundManager {
	private static final String SOUND_DIR = "sounds/";
	private static final float BGM_VOLUME_DB = -8.0f; // 배경음악은 효과음보다 작게 (0 = 원래 크기)

	private static final Map<Sound, Clip> clips = new EnumMap<>(Sound.class);
	private static final Map<Bgm, Clip> bgmClips = new EnumMap<>(Bgm.class);
	private static Bgm currentBgm = null;
	private static boolean muted = false;

	public static void loadAll() {
		for (Sound s : Sound.values()) {
			Clip clip = load(s.getFile());
			if (clip != null) clips.put(s, clip);
		}
		for (Bgm b : Bgm.values()) {
			Clip clip = load(b.getFile());
			if (clip != null) {
				setVolume(clip, BGM_VOLUME_DB);
				bgmClips.put(b, clip);
			}
		}
	}

	private static Clip load(String file) {
		try {
			AudioInputStream in = AudioSystem.getAudioInputStream(new File(SOUND_DIR + file));
			Clip clip = AudioSystem.getClip();
			clip.open(in);
			return clip;
		} catch (Exception e) {
			// 파일이 없거나 사운드 장치가 없어도 게임은 계속 돌아가게 한다
			System.out.println("사운드 로드 실패: " + file);
			return null;
		}
	}

	private static void setVolume(Clip clip, float db) {
		if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
			FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
			gain.setValue(Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), db)));
		}
	}

	// ───── 효과음 ─────

	public static void play(Sound s) {
		Clip clip = clips.get(s);
		if (clip == null || muted) return;
		clip.stop();
		clip.setFramePosition(0); // 처음부터 다시 재생
		clip.start();
	}

	// ───── 배경음악 ─────

	// 배경음악을 바꿔 틀고 무한 반복한다. 이미 같은 곡이 나오고 있으면 그대로 둔다.
	public static void playBgm(Bgm b) {
		if (b == currentBgm) return;
		stopBgm();
		currentBgm = b;
		startCurrentBgm();
	}

	public static void stopBgm() {
		if (currentBgm != null) {
			Clip clip = bgmClips.get(currentBgm);
			if (clip != null) clip.stop();
		}
		currentBgm = null;
	}

	private static void startCurrentBgm() {
		Clip clip = bgmClips.get(currentBgm);
		if (clip == null || muted) return;
		clip.setFramePosition(0);
		clip.loop(Clip.LOOP_CONTINUOUSLY);
	}

	// ───── 음소거 (효과음 + 배경음악) ─────

	public static void setMuted(boolean m) {
		if (muted == m) return;
		muted = m;
		Clip bgm = currentBgm == null ? null : bgmClips.get(currentBgm);
		if (bgm == null) return;
		if (muted) bgm.stop();
		else bgm.loop(Clip.LOOP_CONTINUOUSLY); // 멈춘 자리부터 이어서
	}

	public static boolean toggleMute() {
		setMuted(!muted);
		return muted;
	}

	public static boolean isMuted() {
		return muted;
	}
}
