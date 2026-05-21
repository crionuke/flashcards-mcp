package sh.byv.flashcards.asset;

import jakarta.enterprise.context.ApplicationScoped;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@ApplicationScoped
public class AssetVersionService {

    private static final String STATIC_ROOT = "META-INF/resources";
    private static final String FALLBACK_VERSION = "0";
    private static final int VERSION_LENGTH = 8;

    private final Map<String, String> versions;

    public AssetVersionService() {
        this.versions = new ConcurrentHashMap<>();
    }

    public String versionOf(final String assetPath) {
        return versions.computeIfAbsent(assetPath, this::computeVersion);
    }

    private String computeVersion(final String assetPath) {
        final var resourcePath = STATIC_ROOT + assetPath;
        try (final var in = Thread.currentThread().getContextClassLoader().getResourceAsStream(resourcePath)) {
            if (in == null) {
                log.warn("Static asset not found on classpath: {}", resourcePath);
                return FALLBACK_VERSION;
            }
            final var digest = MessageDigest.getInstance("SHA-256");
            final var buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                digest.update(buffer, 0, read);
            }
            final var version = HexFormat.of().formatHex(digest.digest()).substring(0, VERSION_LENGTH);
            log.info("Computed cache-busting version for {}: {}", assetPath, version);
            return version;
        } catch (final IOException | NoSuchAlgorithmException e) {
            log.error("Failed to compute version for asset {}", assetPath, e);
            return FALLBACK_VERSION;
        }
    }
}
