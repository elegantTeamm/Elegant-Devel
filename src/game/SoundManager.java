package game;

import java.io.File;
import java.util.EnumMap;
import java.util.Map;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

// 효과음 재생. 게임 시작 때 loadAll() 로 전부 미리 불러두고, play() 로 재생만 한다.
// 사용 예: SoundManager.play(Sound.MOVE);
//         SoundManager.play(Sound.ofGrade(card.getGrade()));
public class SoundManager {
	private static final String SOUND_DIR = "sounds/";
	private static final Map<Sound, Clip> clips = new EnumMap<>(Sound.class);
	private static boolean muted = false;

	public static void loadAll() {
		for (Sound s : Sound.values()) {
			try {
				AudioInputStream in = AudioSystem.getAudioInputStream(new File(SOUND_DIR + s.getFile()));
				Clip clip = AudioSystem.getClip();
				clip.open(in);
				clips.put(s, clip);
			} catch (Exception e) {
				// 파일이 없거나 사운드 장치가 없어도 게임은 계속 돌아가게 한다
				System.out.println("효과음 로드 실패: " + s.getFile());
			}
		}
	}

	public static void play(Sound s) {
		Clip clip = clips.get(s);
		if (clip == null || muted) return;
		clip.stop();
		clip.setFramePosition(0); // 처음부터 다시 재생
		clip.start();
	}

	public static void setMuted(boolean m) {
		muted = m;
	}

	public static boolean toggleMute() {
		muted = !muted;
		return muted;
	}

	public static boolean isMuted() {
		return muted;
	}
}
