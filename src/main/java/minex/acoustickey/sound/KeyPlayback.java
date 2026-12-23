package minex.acoustickey.sound;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.random.RandomGenerator;

final class KeyPlayback {
	record Selection(SoundPack pack, String key, SoundPack.Take take) {}
	private record HistoryKey(int physical, String key) {}
	private static final class History {
		int last = -1, previous = -1;
	}

	private final RandomGenerator random;
	private final Map<HistoryKey, History> history = new HashMap<>();
	private final Map<Integer, Selection> held = new HashMap<>();

	KeyPlayback(RandomGenerator random) {
		this.random = random;
	}

	Selection select(int physical, SoundPack pack, boolean randomKey, boolean fallback, boolean vary) {
		String key = pack.physicalKey(physical);
		if (randomKey && !pack.getDefines().isEmpty()) {
			var keys = new java.util.ArrayList<>(pack.getDefines().keySet());
			key = keys.get(random.nextInt(keys.size()));
		}
		return press(physical, pack, pack.resolveKey(key, fallback), vary);
	}

	Selection press(int physical, SoundPack pack, String key, boolean vary) {
		held.remove(physical);
		if (!pack.getDefines().containsKey(key)) return null;
		List<SoundPack.Take> takes = pack.takes(key);
		int index = 0;
		if (takes != null && takes.size() > 1) {
			History h = history.computeIfAbsent(new HistoryKey(physical, key), ignored -> new History());
			if (h.last >= takes.size() || h.previous >= takes.size()) {
				h.last = h.previous = -1;
			}
			if (vary) {
				int second = takes.size() >= 4 ? h.previous : -1;
				int count = takes.size() - (h.last >= 0 ? 1 : 0) - (second >= 0 ? 1 : 0);
				int rank = random.nextInt(count);
				for (; index < takes.size(); index++) {
					if (index != h.last && index != second && rank-- == 0) break;
				}
			}
			if (index != h.last) {
				h.previous = h.last;
				h.last = index;
			}
		}
		Selection result = new Selection(pack, key, takes == null ? null : takes.get(index));
		held.put(physical, result);
		return result;
	}

	Selection release(int physical) {
		return held.remove(physical);
	}

	void reset() {
		held.clear();
		history.clear();
	}
}
