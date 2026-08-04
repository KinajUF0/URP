package ru.kinaj.urpbuilds.world;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Per builder undo stack. Kept in memory only: history is meant for "that is not what I wanted, take it
 * back" during a building session, not for permanent world backups.
 */
public final class UndoHistory {
	private static final int MAX_ENTRIES_PER_BUILDER = 8;
	private static final int MAX_BLOCKS_PER_BUILDER = 2_000_000;

	private static final Map<UUID, Deque<BuildSnapshot>> HISTORY = new ConcurrentHashMap<>();

	private UndoHistory() {
	}

	public static void push(UUID builder, BuildSnapshot snapshot) {
		Deque<BuildSnapshot> stack = HISTORY.computeIfAbsent(builder, key -> new ArrayDeque<>());
		stack.push(snapshot);
		trim(stack);
	}

	public static BuildSnapshot pop(UUID builder) {
		Deque<BuildSnapshot> stack = HISTORY.get(builder);

		if (stack == null || stack.isEmpty()) {
			return null;
		}

		return stack.pop();
	}

	public static int size(UUID builder) {
		Deque<BuildSnapshot> stack = HISTORY.get(builder);
		return stack == null ? 0 : stack.size();
	}

	public static void clear(UUID builder) {
		HISTORY.remove(builder);
	}

	public static void clearAll() {
		HISTORY.clear();
	}

	private static void trim(Deque<BuildSnapshot> stack) {
		while (stack.size() > MAX_ENTRIES_PER_BUILDER) {
			stack.removeLast();
		}

		int blocks = 0;

		for (BuildSnapshot snapshot : stack) {
			blocks += snapshot.blockCount();
		}

		while (blocks > MAX_BLOCKS_PER_BUILDER && stack.size() > 1) {
			blocks -= stack.removeLast().blockCount();
		}
	}
}
