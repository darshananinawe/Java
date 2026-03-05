package com.api.remitGuru.component.util;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

class MultiKey<K1, K2> {
	final K1 key1;
	final K2 key2;

	public MultiKey(K1 key1, K2 key2) {
		this.key1 = key1;
		this.key2 = key2;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null || getClass() != obj.getClass())
			return false;
		MultiKey<?, ?> multiKey = (MultiKey<?, ?>) obj;
		return Objects.equals(key1, multiKey.key1) && Objects.equals(key2, multiKey.key2);
	}

	@Override
	public int hashCode() {
		return Objects.hash(key1, key2);
	}
}

public class CustomMultiKeyMap<K1, K2, V> {
	private final Map<MultiKey<K1, K2>, V> map = new HashMap<>();
	private final Set<K1> firstKeySet = new HashSet<>(); // Stores unique first keys for fast lookup

	public void put(K1 key1, K2 key2, V value) {
		map.put(new MultiKey<>(key1, key2), value);
		firstKeySet.add(key1); // Maintain first key tracking
	}

	public V get(K1 key1, K2 key2) {
		return map.get(new MultiKey<>(key1, key2));
	}

	public boolean containsKeys(K1 key1, K2 key2) {
		return map.containsKey(new MultiKey<>(key1, key2));
	}

	public boolean containsFirstKey(K1 key1) {
		return firstKeySet.contains(key1); // Fast O(1) lookup
	}

	public void remove(K1 key1, K2 key2) {
		MultiKey<K1, K2> key = new MultiKey<>(key1, key2);
		if (map.remove(key) != null) {
			// If the last entry with this first key was removed, recompute firstKeySet
			if (map.keySet().stream().noneMatch(k -> k.key1.equals(key1))) {
				firstKeySet.remove(key1);
			}
		}
	}

	public boolean isEmpty() {
		return map.isEmpty();
	}

	/*
	public static void main(String[] args) {
		CustomMultiKeyMap<String, String, String> multiKeyMap = new CustomMultiKeyMap<>();

		// Adding values
		multiKeyMap.put("globalremit.xml", "KEYONE", "VALUE");
		multiKeyMap.put("hdfcremit.xml", "KEYTWO", "VALUE2");

		// Checking first key existence
		System.out.println("Is first key present? " + multiKeyMap.containsFirstKey("globalremit.xml"));

		// Removing last occurrence
		multiKeyMap.remove("globalremit.xml", "KEYONE");
		System.out.println("Get the record - " + multiKeyMap.get("hdfcremit.xml", "KEYTWO"));
	}
	*/
}
