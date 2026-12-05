package com.transmutationconvenient.root;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Branch JAR 內 {@code branch.json} 的解析結果。
 *
 * <p>格式版本固定為 {@code 1}。Root 只依賴這個檔案判斷能不能載入 Branch，
 * 不去讀 Branch 的程式碼或 Forge 的 {@code mods.toml}。
 */
public final class BranchMetadata {

	public static final int SPEC_VERSION = 1;

	public enum Side {
		BOTH,
		CLIENT,
		SERVER
	}

	private final int spec;
	private final String id;
	private final String name;
	private final String version;
	private final String entrypoint;
	private final Side side;
	private final boolean resources;
	private final Map<String, String> requires;
	private final Map<String, String> optional;
	private final List<String> mixins;

	private BranchMetadata(
			int spec,
			String id,
			String name,
			String version,
			String entrypoint,
			Side side,
			boolean resources,
			Map<String, String> requires,
			Map<String, String> optional,
			List<String> mixins) {
		this.spec = spec;
		this.id = id;
		this.name = name;
		this.version = version;
		this.entrypoint = entrypoint;
		this.side = side;
		this.resources = resources;
		this.requires = Collections.unmodifiableMap(requires);
		this.optional = Collections.unmodifiableMap(optional);
		this.mixins = List.copyOf(mixins);
	}

	public static BranchMetadata fromJson(JsonObject json) {
		int spec = intValue(json, "spec", 0);
		if (spec != SPEC_VERSION) {
			throw new IllegalArgumentException(
					"branch.json 的 spec 必須是 " + SPEC_VERSION + "，實際是 " + spec);
		}

		String id = requiredString(json, "id");
		if (!id.matches("[a-z0-9_]+")) {
			throw new IllegalArgumentException(
					"branch.json 的 id 只能有小寫字母、數字與底線：" + id);
		}

		String name = requiredString(json, "name");
		String version = requiredString(json, "version");
		String entrypoint = requiredString(json, "entrypoint");

		String sideText = stringValue(json, "side", "BOTH").toUpperCase(Locale.ROOT);
		Side side;
		try {
			side = Side.valueOf(sideText);
		} catch (IllegalArgumentException e) {
			throw new IllegalArgumentException(
					"branch.json 的 side 只能是 BOTH／CLIENT／SERVER：" + sideText);
		}

		boolean resources = booleanValue(json, "resources", false);

		Map<String, String> requires = versionMap(json, "requires");
		Map<String, String> optional = versionMap(json, "optional");
		List<String> mixins = stringList(json, "mixins");

		if (!requires.containsKey("transmutationconvenient")) {
			throw new IllegalArgumentException(
					"branch.json 的 requires 必須包含 transmutationconvenient 版本範圍");
		}

		return new BranchMetadata(
				spec, id, name, version, entrypoint, side, resources,
				requires, optional, mixins);
	}

	private static String requiredString(JsonObject json, String key) {
		String value = stringValue(json, key, null);
		if (value == null || value.isBlank()) {
			throw new IllegalArgumentException("branch.json 缺少必填欄位：" + key);
		}
		return value;
	}

	private static String stringValue(JsonObject json, String key, String fallback) {
		JsonElement element = json.get(key);
		if (element == null || element.isJsonNull()) {
			return fallback;
		}
		if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
			throw new IllegalArgumentException("branch.json 的 " + key + " 必須是字串");
		}
		return element.getAsString();
	}

	private static int intValue(JsonObject json, String key, int fallback) {
		JsonElement element = json.get(key);
		if (element == null || element.isJsonNull()) {
			return fallback;
		}
		if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isNumber()) {
			throw new IllegalArgumentException("branch.json 的 " + key + " 必須是整數");
		}
		return element.getAsInt();
	}

	private static boolean booleanValue(JsonObject json, String key, boolean fallback) {
		JsonElement element = json.get(key);
		if (element == null || element.isJsonNull()) {
			return fallback;
		}
		if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isBoolean()) {
			throw new IllegalArgumentException("branch.json 的 " + key + " 必須是布林值");
		}
		return element.getAsBoolean();
	}

	private static Map<String, String> versionMap(JsonObject json, String key) {
		Map<String, String> result = new LinkedHashMap<>();
		JsonElement element = json.get(key);
		if (element == null || element.isJsonNull()) {
			return result;
		}
		if (!element.isJsonObject()) {
			throw new IllegalArgumentException("branch.json 的 " + key + " 必須是物件");
		}
		for (Map.Entry<String, JsonElement> entry : element.getAsJsonObject().entrySet()) {
			if (!entry.getValue().isJsonPrimitive()
					|| !entry.getValue().getAsJsonPrimitive().isString()) {
				throw new IllegalArgumentException(
						"branch.json 的 " + key + "." + entry.getKey() + " 必須是版本範圍字串");
			}
			result.put(entry.getKey(), entry.getValue().getAsString());
		}
		return result;
	}

	private static List<String> stringList(JsonObject json, String key) {
		JsonElement element = json.get(key);
		if (element == null || element.isJsonNull()) {
			return List.of();
		}
		if (!element.isJsonArray()) {
			throw new IllegalArgumentException("branch.json 的 " + key + " 必須是陣列");
		}
		JsonArray array = element.getAsJsonArray();
		Set<String> result = new LinkedHashSet<>();
		for (JsonElement item : array) {
			if (!item.isJsonPrimitive() || !item.getAsJsonPrimitive().isString()
					|| item.getAsString().isBlank()) {
				throw new IllegalArgumentException(
						"branch.json 的 " + key + " 只能包含非空字串");
			}
			result.add(item.getAsString());
		}
		return List.copyOf(result);
	}

	public int spec() {
		return spec;
	}

	public String id() {
		return id;
	}

	public String name() {
		return name;
	}

	public String version() {
		return version;
	}

	public String entrypoint() {
		return entrypoint;
	}

	public Side side() {
		return side;
	}

	public boolean resources() {
		return resources;
	}

	public Map<String, String> requires() {
		return requires;
	}

	public Map<String, String> optional() {
		return optional;
	}

	public List<String> mixins() {
		return mixins;
	}

	public String rootVersionRange() {
		return requires.get("transmutationconvenient");
	}
}
