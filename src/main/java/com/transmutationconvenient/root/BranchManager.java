package com.transmutationconvenient.root;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.transmutationconvenient.TransmutationConvenientMod;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.ModContainer;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLLoader;
import net.minecraftforge.forgespi.language.IModFileInfo;
import org.apache.maven.artifact.versioning.DefaultArtifactVersion;
import org.apache.maven.artifact.versioning.VersionRange;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipInputStream;

/**
 * Root 的 Branch 狀態掃描。
 *
 * <p>Branch 本身由 Forge 的 JarJar 載入；Root 只讀取 {@code branch.json}、
 * 檢查環境、查詢 Forge 是否真的載入對應的 mod，並輸出 ACTIVE／SKIPPED／
 * FAILED／INVALID。Root 不自行載入 Branch 類別，也不介入 Mixin。
 */
public final class BranchManager {

	private static final Logger LOGGER =
			LoggerFactory.getLogger(TransmutationConvenientMod.MOD_ID + "/root");
	private static final String JARJAR_PREFIX = "META-INF/jarjar/";
	private static final String BRANCH_MOD_PREFIX = "transmutationconvenient_";

	private final List<BranchReport> reports = new ArrayList<>();
	private boolean loaded;
	private boolean summaryLogged;

	public void discoverAndLoad() {
		if (loaded) {
			return;
		}
		loaded = true;

		List<BranchJar> jars = findBranchJars();
		if (jars.isEmpty()) {
			LOGGER.info("[TC Root] 沒有發現 Branch JAR；以 Root 單獨模式啟動。");
			logSummary();
			return;
		}

		for (BranchJar jar : jars) {
			inspectOne(jar);
		}
		logSummary();
	}

	private void inspectOne(BranchJar jar) {
		BranchMetadata metadata;
		try {
			metadata = readMetadata(jar);
		} catch (Throwable error) {
			report(jar.source(), "?", BranchStatus.INVALID,
					"metadata 無效：" + error.getMessage());
			LOGGER.warn("[TC Root] Branch JAR {} 的 metadata 無效，已忽略。",
					jar.source(), error);
			return;
		}

		String skipReason = checkEnvironment(metadata);
		String branchModId = BRANCH_MOD_PREFIX + metadata.id();
		boolean forgeLoaded = ModList.get().isLoaded(branchModId);

		if (skipReason != null) {
			report(metadata.name(), metadata.version(), BranchStatus.SKIPPED, skipReason);
			LOGGER.info("[TC Root] 跳過 Branch {} v{}：{}",
					metadata.name(), metadata.version(), skipReason);
			if (forgeLoaded) {
				LOGGER.info("[TC Root] Branch {} 的 Forge mod 已載入，但 Branch 入口會自我停用。",
						metadata.name());
			}
			return;
		}

		if (!forgeLoaded && FMLLoader.isProduction()) {
			report(metadata.name(), metadata.version(), BranchStatus.FAILED,
					"Forge 沒有載入 " + branchModId);
			LOGGER.warn("[TC Root] Branch {} 的依賴滿足，但 Forge 沒有載入 {}。",
					metadata.name(), branchModId);
			return;
		}

		String detail = forgeLoaded ? "" : "開發環境只檢查 metadata";
		report(metadata.name(), metadata.version(), BranchStatus.ACTIVE, detail);
		LOGGER.info("[TC Root] Branch {} v{} 狀態 ACTIVE{}。",
				metadata.name(), metadata.version(),
				detail.isBlank() ? "" : "（" + detail + "）");
	}

	private String checkEnvironment(BranchMetadata metadata) {
		if (metadata.side() == BranchMetadata.Side.CLIENT
				&& FMLEnvironment.dist != Dist.CLIENT) {
			return "此 Branch 只在客戶端載入";
		}
		if (metadata.side() == BranchMetadata.Side.SERVER
				&& FMLEnvironment.dist != Dist.DEDICATED_SERVER) {
			return "此 Branch 只在伺服器端載入";
		}

		for (Map.Entry<String, String> requirement : metadata.requires().entrySet()) {
			String modId = requirement.getKey();
			String range = requirement.getValue();
			String actual = modVersion(modId);
			if (actual == null) {
				return "缺少必要模組 " + modId;
			}
			if (!versionMatches(actual, range)) {
				return "模組 " + modId + " 版本 " + actual + " 不在 " + range;
			}
		}

		for (Map.Entry<String, String> optional : metadata.optional().entrySet()) {
			String actual = modVersion(optional.getKey());
			if (actual != null && !versionMatches(actual, optional.getValue())) {
				LOGGER.warn("[TC Root] Branch {} 的選填模組 {} 版本 {} 不在 {}；Branch 仍會載入。",
						metadata.name(), optional.getKey(), actual, optional.getValue());
			}
		}
		return null;
	}

	public void logSummary() {
		if (summaryLogged) {
			return;
		}
		summaryLogged = true;
		long activeCount = reports.stream()
				.filter(report -> report.status() == BranchStatus.ACTIVE).count();
		long skippedCount = reports.stream()
				.filter(report -> report.status() == BranchStatus.SKIPPED).count();
		long failedCount = reports.stream()
				.filter(report -> report.status() == BranchStatus.FAILED).count();
		long invalidCount = reports.stream()
				.filter(report -> report.status() == BranchStatus.INVALID).count();
		LOGGER.info("[TC Root] Branch 載入結果：ACTIVE {}、SKIPPED {}、FAILED {}、INVALID {}。",
				activeCount, skippedCount, failedCount, invalidCount);
		for (BranchReport report : reports) {
			LOGGER.info("[TC Root]   {} v{}：{}{}",
					report.name(), report.version(), report.status(),
					report.detail().isBlank() ? "" : "（" + report.detail() + "）");
		}
	}

	public List<BranchReport> reports() {
		return List.copyOf(reports);
	}

	private List<BranchJar> findBranchJars() {
		Path devDirectory = devBranchDirectory();
		if (devDirectory != null) {
			return findBranchJarsInDirectory(devDirectory);
		}
		return findBranchJarsInRootJar();
	}

	private Path devBranchDirectory() {
		String configured = System.getProperty("tc.branches.dir");
		if (configured != null && !configured.isBlank()) {
			return Path.of(configured);
		}
		if (!FMLLoader.isProduction()) {
			return Path.of("build", "branches");
		}
		return null;
	}

	private List<BranchJar> findBranchJarsInDirectory(Path directory) {
		List<BranchJar> result = new ArrayList<>();
		if (!Files.isDirectory(directory)) {
			LOGGER.info("[TC Root] Branch 目錄 {} 不存在；以 Root 單獨模式啟動。", directory);
			return result;
		}
		try (DirectoryStream<Path> stream = Files.newDirectoryStream(directory, "*.jar")) {
			for (Path path : stream) {
				if (Files.isRegularFile(path)) {
					try {
						result.add(new BranchJar(path.getFileName().toString(),
								Files.readAllBytes(path)));
					} catch (IOException error) {
						LOGGER.warn("[TC Root] 讀取 Branch JAR {} 失敗。", path, error);
					}
				}
			}
		} catch (IOException error) {
			LOGGER.warn("[TC Root] 無法讀取 Branch 目錄 {}。", directory, error);
		}
		result.sort((left, right) -> left.source().compareToIgnoreCase(right.source()));
		return result;
	}

	private List<BranchJar> findBranchJarsInRootJar() {
		List<BranchJar> result = new ArrayList<>();
		Path rootJar = ownJarPath();
		if (rootJar == null || !Files.isRegularFile(rootJar)) {
			LOGGER.warn("[TC Root] 無法定位 Root JAR；沒有 Branch 狀態可回報。");
			return result;
		}

		try (ZipFile zip = new ZipFile(rootJar.toFile())) {
			Enumeration<? extends ZipEntry> entries = zip.entries();
			while (entries.hasMoreElements()) {
				ZipEntry entry = entries.nextElement();
				String name = entry.getName();
				if (entry.isDirectory()
						|| !name.startsWith(JARJAR_PREFIX)
						|| !name.toLowerCase(Locale.ROOT).endsWith(".jar")) {
					continue;
				}
				try (InputStream input = zip.getInputStream(entry)) {
					result.add(new BranchJar(entry.getName(), input.readAllBytes()));
				}
			}
		} catch (IOException error) {
			LOGGER.error("[TC Root] 讀取 Root JAR {} 中的 Branch 失敗。", rootJar, error);
		}
		result.sort((left, right) -> left.source().compareToIgnoreCase(right.source()));
		return result;
	}

	private Path ownJarPath() {
		IModFileInfo fileInfo = ModList.get().getModFileById(TransmutationConvenientMod.MOD_ID);
		if (fileInfo != null) {
			return fileInfo.getFile().getFilePath();
		}
		try {
			return Path.of(BranchManager.class.getProtectionDomain()
					.getCodeSource().getLocation().toURI());
		} catch (Exception error) {
			LOGGER.warn("[TC Root] 無法取得 Root JAR 路徑。", error);
			return null;
		}
	}

	private BranchMetadata readMetadata(BranchJar jar) throws IOException {
		try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(jar.bytes()))) {
			ZipEntry entry;
			while ((entry = zip.getNextEntry()) != null) {
				if (!"branch.json".equals(entry.getName())) {
					continue;
				}
				String json = new String(zip.readAllBytes(), StandardCharsets.UTF_8);
				JsonObject object = JsonParser.parseString(json).getAsJsonObject();
				return BranchMetadata.fromJson(object);
			}
		}
		throw new IOException("缺少 branch.json");
	}

	private static String modVersion(String modId) {
		Optional<? extends ModContainer> container =
				ModList.get().getModContainerById(modId);
		return container.map(value -> value.getModInfo().getVersion().toString())
				.orElse(null);
	}

	private static boolean versionMatches(String actual, String rangeSpec) {
		try {
			VersionRange range = VersionRange.createFromVersionSpec(rangeSpec);
			return range.containsVersion(new DefaultArtifactVersion(actual));
		} catch (Exception error) {
			LOGGER.warn("[TC Root] 版本範圍 {} 無法解析；視為不匹配。", rangeSpec, error);
			return false;
		}
	}

	private void report(String name, String version, BranchStatus status, String detail) {
		reports.add(new BranchReport(name, version, status, detail));
	}

	private record BranchJar(String source, byte[] bytes) {
	}

	public record BranchReport(
			String name,
			String version,
			BranchStatus status,
			String detail) {
	}
}
