package tv.dumbtv.home;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.media.tv.TvInputManager;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Every setting is a row: left/right or OK cycles it, and the change is saved at once. */
public final class Options extends Activity {
    private static final int WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;

    private static WeakReference<Options> current;
    private final List<Runnable> refreshers = new ArrayList<>();
    private Config cfg;

    /** Called by Guard when Amazon's HOME event arrives; Home must be the task top. */
    static void dismissForHome() {
        Options o = current == null ? null : current.get();
        if (o != null && !o.isFinishing()) o.finish();
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        current = new WeakReference<>(this);
        cfg = Config.get(this);

        ScrollView scroll = new ScrollView(this);
        scroll.setFocusable(false);
        scroll.setVerticalScrollBarEnabled(false);
        GradientDrawable page = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[] {0xFF0B0C10, 0xFF050608});
        scroll.setBackground(page);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(dp(48), dp(40), dp(48), dp(72));
        scroll.addView(list);

        TextView title = Ui.text(this, 34, Ui.TEXT, Ui.LIGHT);
        title.setText(R.string.options);
        title.setLetterSpacing(-0.01f);
        title.setPadding(dp(18), 0, 0, dp(10));
        list.addView(title);

        TextView intro = Ui.text(this, 15, Ui.FAINT, Ui.REGULAR);
        intro.setText(R.string.options_intro);
        intro.setPadding(dp(18), 0, 0, dp(12));
        list.addView(intro);

        // Picture: what the home screen shows behind the rows. The fork's scenes, scrim and
        // dim come first; Tiles, Layout and Labels below are its own look; Chip style and Tile
        // fill came from upstream and sit with them.
        header(list, R.string.group_appearance);
        addChoices(list, Config.ACCENT, Config.BACKGROUND, Config.DIM, Config.ROTATE);
        list.addView(action(getString(R.string.next_wallpaper), () -> {
            if (cfg.nextBackground()) refresh();
        }));
        addChoices(list, Config.TILE_STYLE, Config.TILE_FILL, Config.CHIPS);

        // Layout: what the rows show and where they sit.
        header(list, R.string.group_layout);
        addChoices(list, Config.TILES, Config.LAYOUT, Config.POSITION, Config.LABELS, Config.CLOCK,
                Config.MEMORY);
        list.addView(action(getString(R.string.apps_on_home), () -> pick(Catalog.APPS)));
        list.addView(action(getString(R.string.inputs_on_home), () -> pick(Catalog.INPUTS)));
        list.addView(action(getString(R.string.reset_layout), this::reset));

        // Apps and inputs: the sections, the order and the way in.
        header(list, R.string.group_home);
        addChoices(list, Config.ORDER, Config.ALL_APPS, Config.INPUTS, Config.SWITCH);
        TvInputManager tv = (TvInputManager) getSystemService(Context.TV_INPUT_SERVICE);
        List<Item> inputs = Catalog.inputs(this, tv);
        // Upstream 1.12/1.13: the startup input and, since 1.13, its idle timeout (minutes).
        if (!inputs.isEmpty()) {
            list.addView(choice(Input.choice(cfg, inputs)));
            list.addView(choice(Input.idleChoice(cfg)));
        }
        list.addView(action(getString(R.string.export_settings), this::export));

        // Look of the apps themselves.
        header(list, R.string.group_apps);
        LinearLayout packRow = new LinearLayout(this);
        packRow.setOrientation(LinearLayout.VERTICAL);
        list.addView(packRow);
        // Finding the packs opens every theme app's resources: keep it off the UI thread.
        new Thread(() -> {
            Config.Choice packs = IconPack.choice(IconPack.installed(getPackageManager()),
                    getString(R.string.icon_pack_off), getString(R.string.icon_pack_none));
            runOnUiThread(() -> {
                if (!isDestroyed()) packRow.addView(choice(packs));
            });
        }, "icon-packs").start();
        addChoices(list, Config.LIBRARY);

        header(list, R.string.group_system);
        addChoices(list, Config.LOCK);
        list.addView(action(getString(R.string.open_amazon_home), () -> {
            Guard.amazon(this);
            finish();
        }));
        list.addView(gap());

        TextView about = Ui.text(this, 13, Ui.FAINT, Ui.REGULAR);
        about.setLineSpacing(0, 1.45f);
        about.setPadding(dp(18), dp(30), 0, 0);
        about.setText(getString(R.string.about, cfg.dir + "/" + Config.FILE, Config.WALLPAPERS,
                "/sdcard/Android/media/" + getPackageName() + "/", Library.FILE, Library.DIR,
                Config.SCENES_WORDS, Config.AUTO_WORDS));
        list.addView(about);

        setContentView(scroll);
        refresh();
    }

    @Override
    protected void onResume() {
        super.onResume();
        cfg.refresh();
        refresh();
    }

    @Override
    protected void onDestroy() {
        Options o = current == null ? null : current.get();
        if (o == this) current = null;
        super.onDestroy();
    }

    private void refresh() {
        for (Runnable r : refreshers) r.run();
    }

    private void addChoices(LinearLayout list, Config.Choice... choices) {
        for (Config.Choice c : choices) list.addView(choice(c));
    }

    private View choice(Config.Choice c) {
        LinearLayout row = row();
        TextView name = label(Text.title(this, c));
        TextView value = Ui.text(this, 17, Ui.MUTED, Ui.MEDIUM);
        value.setGravity(Gravity.END);
        row.addView(name, new LinearLayout.LayoutParams(0, WRAP, 1f));
        row.addView(value, new LinearLayout.LayoutParams(WRAP, WRAP));
        row.setOnClickListener(v -> step(c, 1));
        row.setOnKeyListener((v, code, e) -> {
            if (e.getAction() != KeyEvent.ACTION_DOWN) return false;
            if (code == KeyEvent.KEYCODE_DPAD_LEFT) return step(c, -1);
            if (code == KeyEvent.KEYCODE_DPAD_RIGHT) return step(c, 1);
            return false;
        });
        Runnable show = () -> {
            boolean focused = row.isFocused();
            String text = Text.name(this, c, cfg.get(c));
            if (c == Config.ACCENT) {
                SpannableString s = new SpannableString("●  " + text);
                s.setSpan(new ForegroundColorSpan(cfg.accent()), 0, 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                value.setText(focused ? "‹  " : "");
                value.append(s);
                if (focused) value.append("  ›");
            } else {
                value.setText(focused ? "‹  " + text + "  ›" : text);
            }
            value.setTextColor(focused ? Ui.TEXT : Ui.MUTED);
            String mode = cfg.get(Config.BACKGROUND);
            boolean image = "image".equals(mode) || "adaptive-tint".equals(mode);
            // Dim applies to anything drawn behind the rows: a scene, a picture, the aurora glow
            // or the video. Rotation only to the wallpapers it cycles, and Art mode only makes a
            // difference with pictures in its folder.
            boolean scenic = cfg.scene() != null || image || "aurora".equals(mode) || "video".equals(mode);
            boolean off = (c == Config.DIM && !scenic)
                    || (c == Config.ROTATE && !image)
                    || (c == Config.SWITCH && "off".equals(cfg.get(Config.INPUTS)))
                    || (c == Config.ART && "off".equals(cfg.get(Config.ART)))
                    || Config.IDLE_INPUT.equals(c.key) && ("home".equals(cfg.get(Config.WAKE_INPUT, "home"))
                            || "off".equals(cfg.get(Config.INPUTS)))
                    || (c == Config.ALL_APPS && "on".equals(cfg.get(Config.LOCK)));
            row.setAlpha(off ? 0.4f : 1f);
        };
        row.setOnFocusChangeListener((v, has) -> show.run());
        refreshers.add(show);
        refreshers.add(() -> style(row));
        return row;
    }

    private boolean step(Config.Choice c, int by) {
        int n = c.values.length;
        // Nothing to switch to, as Icon pack with none installed: keep what is saved, so a pack
        // that comes back is still the chosen one.
        if (n < 2) return true;
        int i = Arrays.asList(c.values).indexOf(cfg.get(c));
        cfg.set(c.key, c.values[((i + by) % n + n) % n]);
        refresh();
        if (c == Config.LOCK && "on".equals(cfg.get(c))) {
            Toast.makeText(this, getString(R.string.lock_on, (int) (Home.UNLOCK_MS / 1000)),
                    Toast.LENGTH_LONG).show();
        }
        return true;
    }

    private View action(String text, Runnable run) {
        LinearLayout row = row();
        row.addView(label(text), new LinearLayout.LayoutParams(0, WRAP, 1f));
        TextView chevron = Ui.text(this, 18, Ui.MUTED, Ui.REGULAR);
        chevron.setText("›");
        row.addView(chevron);
        row.setOnClickListener(v -> run.run());
        refreshers.add(() -> style(row));
        return row;
    }

    private LinearLayout row() {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setFocusable(true);
        row.setClickable(true);
        row.setPadding(dp(18), dp(15), dp(18), dp(15));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, WRAP);
        lp.bottomMargin = dp(4);
        row.setLayoutParams(lp);
        return row;
    }

    private void style(View row) {
        int accent = cfg.accent();
        StateListDrawable bg = new StateListDrawable();
        bg.addState(new int[] {android.R.attr.state_focused},
                Ui.round((accent & 0x00FFFFFF) | 0x2E000000, dp(12),
                        (accent & 0x00FFFFFF) | 0x77000000, dp(1)));
        bg.addState(new int[0], Ui.round(0x00000000, dp(12)));
        row.setBackground(bg);
    }

    private TextView label(String text) {
        TextView v = Ui.text(this, 17, Ui.TEXT, Ui.MEDIUM);
        v.setText(text);
        return v;
    }

    private void header(LinearLayout list, int title) {
        TextView v = Ui.text(this, 13, Ui.FAINT, Ui.MEDIUM);
        v.setText(getString(title).toUpperCase(java.util.Locale.ROOT));
        v.setLetterSpacing(0.18f);
        v.setPadding(dp(18), dp(28), 0, dp(8));
        list.addView(v);
    }

    private void pick(String kind) {
        List<Item> items = Catalog.APPS.equals(kind)
                ? Catalog.apps(this)
                : Catalog.inputs(this, (TvInputManager) getSystemService(Context.TV_INPUT_SERVICE));
        CharSequence[] names = new CharSequence[items.size()];
        boolean[] on = new boolean[items.size()];
        for (int i = 0; i < items.size(); i++) {
            names[i] = Catalog.label(cfg, items.get(i));
            on[i] = Catalog.shown(cfg, kind, items.get(i));
        }
        new AlertDialog.Builder(this, Ui.DIALOG)
                .setTitle(Catalog.APPS.equals(kind) ? R.string.apps_on_home : R.string.inputs_on_home)
                .setMultiChoiceItems(names, on, (d, which, checked) ->
                        Catalog.setShown(cfg, kind, items.get(which), checked))
                .setPositiveButton(R.string.done, null)
                .show();
    }

    private void export() {
        java.io.File copy = cfg.export();
        Toast.makeText(this, copy == null ? getString(R.string.export_failed)
                : getString(R.string.export_done, copy.getPath()), Toast.LENGTH_LONG).show();
    }

    private void reset() {
        new AlertDialog.Builder(this, Ui.DIALOG)
                .setTitle(R.string.reset_title)
                .setMessage(R.string.reset_message)
                .setPositiveButton(R.string.reset, (d, w) -> cfg.removePrefix("name.", "apps.", "inputs.", IconPack.CHOSEN))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    /** A little air between groups of related rows. */
    private View gap() {
        View v = new View(this);
        v.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(6)));
        return v;
    }

    private int dp(float v) {
        return Ui.dp(this, v);
    }
}
