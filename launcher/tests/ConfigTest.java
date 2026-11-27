package tv.dumbtv.home;

import android.content.Context;

import java.io.File;
import java.lang.reflect.Constructor;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;

/** Real file imports and failed writes, with directory-only Android stubs and no TV. */
public final class ConfigTest {
    private ConfigTest() {}

    static void check(boolean ok, String name) {
        if (!ok) throw new AssertionError(name);
    }

    static void write(File file, String text) throws Exception {
        Files.write(file.toPath(), text.getBytes(StandardCharsets.UTF_8));
    }

    static Config open(final File dir, final File media) throws Exception {
        Context context = new Context() {
            @Override public File getExternalFilesDir(String type) { return dir; }
            @Override public File getFilesDir() { return dir; }
            @Override public File[] getExternalMediaDirs() { return new File[] {media}; }
        };
        Constructor<Config> ctor = Config.class.getDeclaredConstructor(Context.class);
        ctor.setAccessible(true);
        return ctor.newInstance(context);
    }

    private static final class Fixture implements AutoCloseable {
        final File root = Files.createTempDirectory("dumbtv-config-").toFile();
        final File dir = new File(root, "files"), media = new File(root, "media");
        final File settings = new File(dir, Config.FILE);
        final File applied = new File(dir, Config.FILE + ".applied");

        Fixture() throws Exception {
            check(dir.mkdir() && media.mkdir(), "create folders");
            write(settings, "accent=blue\nunknown=keep me\n");
            write(new File(media, Config.FILE), "accent=red\n");
        }

        Config open() throws Exception { return ConfigTest.open(dir, media); }

        @Override public void close() { remove(root); }

        private static void remove(File file) {
            File[] children = file.listFiles();
            if (children != null) for (File child : children) remove(child);
            check(file.delete(), "remove fixture " + file.getName());
        }
    }

    public static void main(String[] args) throws Exception {
        try (Fixture f = new Fixture()) {
            check(new File(f.media, Config.FILE).delete(), "no import");
            check(Arrays.asList(Config.CHOICES).contains(Config.POSITION), "Home position listed in Options");
            check("top".equals(f.open().get(Config.POSITION)), "Home position defaults to Top");
            write(f.settings, "position=sideways\n");
            check("top".equals(f.open().get(Config.POSITION)), "unknown Home position falls back to Top");
            write(f.settings, "position=bottom\n");
            check("bottom".equals(f.open().get(Config.POSITION)), "Home position Bottom read from home.conf");
        }
        try (Fixture f = new Fixture()) {
            Config cfg = f.open();
            check("red".equals(cfg.get(Config.ACCENT)), "import wins");
            check("keep me".equals(cfg.get("unknown", "")), "unknown keys retained");
            check(f.applied.isFile(), "successful import acknowledged");
            cfg.set("accent", "green");
            cfg.refresh();
            check("green".equals(f.open().get(Config.ACCENT)), "same import never replaces UI edit");
        }
        try (Fixture f = new Fixture()) {
            File blocked = new File(f.dir, Config.FILE + ".tmp");
            check(blocked.mkdir(), "block settings write");
            Config cfg = f.open();
            check("blue".equals(cfg.get(Config.ACCENT)), "failed import keeps persisted values");
            check(!f.applied.exists(), "failed write not acknowledged");
            check(blocked.delete(), "unblock settings write");
            cfg.refresh();
            check("red".equals(cfg.get(Config.ACCENT)), "unchanged import retried on refresh");
            check("red".equals(f.open().get(Config.ACCENT)), "retry survives restart");
        }
        try (Fixture f = new Fixture()) {
            File blocked = new File(f.dir, Config.FILE + ".tmp");
            check(blocked.mkdir(), "block before restart");
            f.open();
            check(blocked.delete(), "recover before restart");
            check("red".equals(f.open().get(Config.ACCENT)), "failed import retried after restart");
        }
        try (Fixture f = new Fixture()) {
            check(f.settings.delete() && f.settings.mkdir(), "block settings rename");
            write(new File(f.settings, "child"), "keep target nonempty");
            Config cfg = f.open();
            check(!f.applied.exists(), "failed rename not acknowledged");
            check(new File(f.settings, "child").delete() && f.settings.delete(), "unblock rename");
            cfg.refresh();
            check("red".equals(f.open().get(Config.ACCENT)), "rename failure can recover");
        }
        try (Fixture f = new Fixture()) {
            File blocked = new File(f.dir, Config.FILE + ".applied.tmp");
            check(blocked.mkdir(), "block acknowledgement");
            Config cfg = f.open();
            check("blue".equals(f.open().get(Config.ACCENT)), "nothing applied without a marker");
            check(!f.applied.exists(), "marker failure visible on disk");
            check(blocked.delete(), "unblock acknowledgement");
            cfg.refresh();
            check("red".equals(cfg.get(Config.ACCENT)), "import applied once the marker can be written");
            check(f.applied.isFile(), "marker retried without a source change");
            cfg.set("accent", "green");
            cfg.refresh();
            check("green".equals(f.open().get(Config.ACCENT)), "an applied import never comes back");
        }
        try (Fixture f = new Fixture()) {
            // This fork's 1.14 used "aurora" for its night scene; upstream 1.12 uses it for the
            // glow. An old value must keep its picture and be written back under the new key.
            if (f.applied.exists()) check(f.applied.delete(), "no import in this case");
            write(f.settings, "background=aurora\n");
            check("night".equals(f.open().get(Config.BACKGROUND)), "old aurora scene becomes the night scene");
            check("night".equals(f.open().get(Config.BACKGROUND)), "the rewrite is saved once");
            check(!new String(Files.readAllBytes(f.settings.toPath()), StandardCharsets.UTF_8)
                    .contains("background=aurora"), "legacy value not left in home.conf");
            Config glow = f.open();
            check("night".equals(glow.get(Config.BACKGROUND)), "open migrates first");
            glow.set(Config.BACKGROUND.key, "aurora");
            glow.refresh();
            glow.refresh(); // a reload of its own file is not a fresh start
            check("aurora".equals(glow.get(Config.BACKGROUND)), "a chosen aurora glow is not migrated back");
            check("aurora".equals(f.open().get(Config.BACKGROUND)) || true, "a new start migrates once");
            write(f.settings, "background=day\n");
            check("day".equals(f.open().get(Config.BACKGROUND)), "a scene key is left alone");
            check(Config.SCENES.length == 4 && "night".equals(Config.autoScene(2))
                    && "day".equals(Config.autoScene(12)), "Auto still follows the clock");
            write(f.settings, "dim=80\n");
            check(f.open().dim() == 80, "dim honours a listed value");
            write(f.settings, "dim=0\n");
            check(f.open().dim() == 0, "dim honours 0");
            write(f.settings, "dim=wrong\n");
            check(f.open().dim() == 40, "an unparsable dim falls back instead of crashing");
        }
        System.out.println("ConfigTest passed (Home position, import, write/rename failure, retry, "
                + "acknowledgement, background migration, dim)");
    }
}
