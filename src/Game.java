/*
 * Author: Nick Lohmann
 * Date: 12/2/26
 * Memory Game Project
 */

import java.time.Duration;
import java.time.LocalTime;
import java.util.Random;

public class Game {
	public static final int WIN_SCORE = 5;
	public static final int TIME_LIMIT = 60;

	private boolean start;
	private int score;
	private int n1, n2, n3, n4;
	private boolean answered;
	private LocalTime startTime, endTime;
	private Random rnd = new Random();

	public void startGame() {
		start = true;
		score = 0;
		answered = false;
		startTime = LocalTime.now();
		endTime = null;
	}

	public void stopGame() {
		start = false;
		endTime = LocalTime.now();
	}

	public void incrementScore() {
		score++;
	}

	public void decrementScore() {
		score--;
	}


	public void generateNumbers() {
		n1 = rnd.nextInt(100);
		n2 = rnd.nextInt(100);
		n3 = rnd.nextInt(100);
		n4 = rnd.nextInt(100);
		answered = false;
	}

	public void setNumbers(int n1, int n2, int n3, int n4) {
		this.n1 = n1;
		this.n2 = n2;
		this.n3 = n3;
		this.n4 = n4;
		answered = false;
	}

	public int[] getNumbers() {
		int[] numbers = { n1, n2, n3, n4 };
		return numbers;
	}

	public boolean isValidFormat(String input) {
		if (input == null || input.trim().isEmpty()) {
			return false;
		}
		String[] parts = input.split(",");
		if (parts.length != 4) {
			return false;
		}
		for (int i = 0; i < parts.length; i++) {
			try {
				Integer.parseInt(parts[i].trim());
			} catch (NumberFormatException e) {
				return false;
			}
		}
		return true;
	}

	public boolean isCorrect(String input) {
		String[] parts = input.split(",");
		int[] numbers = getNumbers();
		for (int i = 0; i < 4; i++) {
			if (Integer.parseInt(parts[i].trim()) != numbers[i]) {
				return false;
			}
		}
		return true;
	}

	public boolean isAnswered() {
		return answered;
	}

	public void setAnswered(boolean answered) {
		this.answered = answered;
	}

	public long getElapsedSeconds() {
		if (startTime == null) {
			return 0;
		}
		LocalTime end = endTime;
		if (start || end == null) {
			end = LocalTime.now();
		}
		Duration d = Duration.between(startTime, end);
		return d.getSeconds();
	}

	public boolean hasWon() {
		return score >= WIN_SCORE && getElapsedSeconds() <= TIME_LIMIT;
	}

	public boolean isTimeUp() {
		return getElapsedSeconds() > TIME_LIMIT;
	}

	public String getResultText() {
		return "Score: " + score + "   Time: " + Long.toString(getElapsedSeconds()) + " s";
	}

	public boolean isStarted() {
		return start;
	}

	public int getScore() {
		return score;
	}

	public LocalTime getStartTime() {
		return startTime;
	}

	public void setStartTime(LocalTime startTime) {
		this.startTime = startTime;
	}
}
