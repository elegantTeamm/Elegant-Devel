package game;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

// 승패 기록 파일 (프로젝트 폴더의 record.txt)
// 한 판에 한 줄: "날짜,결과"  예) 2026-12-15 14:03,백팀 승리
public class RecordFile {
	public static final String FILE_NAME = "record.txt";

	// 게임이 끝날 때 한 줄을 파일 끝에 덧붙인다
	public static void save(String result) {
		String date = new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date());
		BufferedWriter out = null;
		try {
			out = new BufferedWriter(new FileWriter(FILE_NAME, true));   // true = 이어 쓰기
			out.write(date + "," + result);
			out.newLine();
		} catch (IOException e) {
			System.out.println("기록 저장 실패: " + e.getMessage());
		} finally {
			try {
				if (out != null) out.close();
			} catch (IOException e) {
				System.out.println("기록 파일 닫기 실패");
			}
		}
	}

	// 기록을 한 줄씩 전부 읽는다. 파일이 없으면 빈 목록
	public static ArrayList<String> load() {
		ArrayList<String> lines = new ArrayList<String>();
		if (!new File(FILE_NAME).exists()) return lines;

		BufferedReader in = null;
		try {
			in = new BufferedReader(new FileReader(FILE_NAME));
			String line;
			while ((line = in.readLine()) != null) {
				if (!line.trim().isEmpty()) lines.add(line);
			}
		} catch (IOException e) {
			System.out.println("기록 읽기 실패: " + e.getMessage());
		} finally {
			try {
				if (in != null) in.close();
			} catch (IOException e) {
				System.out.println("기록 파일 닫기 실패");
			}
		}
		return lines;
	}
}
