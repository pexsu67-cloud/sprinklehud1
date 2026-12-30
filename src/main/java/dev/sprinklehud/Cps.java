package dev.sprinklehud;

import java.util.ArrayDeque;

/** Counts presses during the last second. */
public final class Cps {
	private final ArrayDeque<Long> clicks = new ArrayDeque<>();
	private boolean wasDown;

	public int update(boolean down, long now) {
		if (down && !wasDown) clicks.add(now);
		wasDown = down;
		while (!clicks.isEmpty() && now - clicks.peek() >= 1000) clicks.poll();
		return clicks.size();
	}
}
