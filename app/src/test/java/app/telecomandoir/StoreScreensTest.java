package app.telecomandoir;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Insets;
import android.hardware.ConsumerIrManager;
import android.os.Looper;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadow.api.Shadow;
import org.robolectric.shadows.ShadowAlertDialog;

import java.io.File;
import java.io.FileOutputStream;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Apre le schermate vere dell'app (su questo PC non c'è un emulatore), controlla che i tasti mandino un segnale
 * e salva le schermate in build/store: telefono e tablet, inglese e italiano.
 */
@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = 35, shadows = StoreScreensTest.IrPhone.class)
public class StoreScreensTest {
    /** Un telefono con il trasmettitore: ricorda i segnali inviati. */
    @Implements(ConsumerIrManager.class)
    public static class IrPhone {
        static final List<int[]> SENT = new ArrayList<>();
        static boolean emitter = true;
        @Implementation protected boolean hasIrEmitter() { return emitter; }
        @Implementation protected void transmit(int hz, int[] pattern) { SENT.add(pattern); }
    }

    /** Nelle prove il servizio a infrarossi non esiste: qui ne restituisce uno finto. */
    public static class IrActivity extends MainActivity {
        @Override public Object getSystemService(String name) { return Context.CONSUMER_IR_SERVICE.equals(name) ? Shadow.newInstanceOf(ConsumerIrManager.class) : super.getSystemService(name); }
    }

    private static final File OUT = new File("build/store");
    private MainActivity a;

    @Before public void reset() { IrPhone.SENT.clear(); IrPhone.emitter = true; }

    private static void idle(long ms) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms)); }

    private void open(String brand, int remote) {
        RuntimeEnvironment.getApplication().getSharedPreferences("p", 0).edit().putString("brand", brand).putInt("remote", remote).putBoolean(SnowView.PREF, false).commit();
        ActivityController<IrActivity> c = Robolectric.buildActivity(IrActivity.class).setup();
        a = c.get();
        float d = a.getResources().getDisplayMetrics().density;
        WindowInsets in = new WindowInsets.Builder().setInsets(WindowInsets.Type.systemBars(), Insets.of(0, (int) (36 * d), 0, (int) (20 * d))).build();
        ((ViewGroup) a.findViewById(android.R.id.content)).getChildAt(0).dispatchApplyWindowInsets(in);
        idle(800);
    }

    private static void collect(View v, List<View> out) {
        out.add(v);
        if (v instanceof ViewGroup) for (int i = 0; i < ((ViewGroup) v).getChildCount(); i++) collect(((ViewGroup) v).getChildAt(i), out);
    }
    private static List<View> views(View root) { List<View> l = new ArrayList<>(); collect(root, l); return l; }

    private RemoteViews.KeyButton key(TvDb.Key k, String icon) {
        for (View v : views(a.getWindow().getDecorView())) if (v instanceof RemoteViews.KeyButton) {
            RemoteViews.KeyButton b = (RemoteViews.KeyButton) v; if (k != null ? b.key == k : icon.equals(b.icon)) return b;
        }
        throw new AssertionError("no key " + k + icon);
    }
    private TextView text(String part) {
        for (View v : views(a.getWindow().getDecorView())) if (v instanceof TextView && ((TextView) v).getText().toString().contains(part)) return (TextView) v;
        throw new AssertionError("no text " + part);
    }
    private static void touch(View v, float fx, float fy, int action) {
        long t = SystemClock.uptimeMillis(); MotionEvent e = MotionEvent.obtain(t, t, action, v.getWidth() * fx, v.getHeight() * fy, 0); v.dispatchTouchEvent(e); e.recycle();
    }
    private static void tap(View v, float fx, float fy) { touch(v, fx, fy, MotionEvent.ACTION_DOWN); touch(v, fx, fy, MotionEvent.ACTION_UP); }

    private void shot(String name) throws Exception { shot(name, null); }
    private void shot(String name, AlertDialog dlg) throws Exception {
        View root = a.getWindow().getDecorView();
        Bitmap b = Bitmap.createBitmap(root.getWidth(), root.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b); root.draw(c);
        if (dlg != null) {
            c.drawColor(0x99000000); View v = dlg.getWindow().getDecorView();
            c.translate((root.getWidth() - v.getWidth()) / 2f, (root.getHeight() - v.getHeight()) / 2f); v.draw(c);
        }
        OUT.mkdirs();
        try (FileOutputStream o = new FileOutputStream(new File(OUT, name + ".png"))) { b.compress(Bitmap.CompressFormat.PNG, 100, o); }
    }
    private AlertDialog dialog() { idle(400); AlertDialog d = ShadowAlertDialog.getLatestAlertDialog(); assertNotNull(d); assertTrue(d.isShowing()); return d; }

    private void walk(String tag, boolean it) throws Exception {
        open("LG", 0); // un telecomando senza i tasti delle app: i loro marchi restano spenti nelle schermate per lo store
        text(it ? "Punta la cima" : "Point the top edge");
        shot(tag + "-main");

        // ogni tocco manda un segnale; il LED si accende
        tap(key(TvDb.Key.POWER, null), .5f, .5f);
        assertEquals(1, IrPhone.SENT.size());
        assertTrue(IrPhone.SENT.get(0).length > 60);
        View pad = null; for (View v : views(a.getWindow().getDecorView())) if (v instanceof RemoteViews.DPad) pad = v;
        touch(pad, .5f, .5f, MotionEvent.ACTION_DOWN); touch(pad, .95f, .5f, MotionEvent.ACTION_MOVE);
        assertEquals(2, IrPhone.SENT.size());
        shot(tag + "-pad");
        touch(pad, .95f, .5f, MotionEvent.ACTION_UP);

        // marche
        text("LG").performClick();
        AlertDialog d = dialog(); shot(tag + "-brands", d);
        for (View v : views(d.getWindow().getDecorView())) if (v instanceof EditText) ((EditText) v).setText("s");
        idle(600); Thread.sleep(300); idle(300); shot(tag + "-search", d);
        d.dismiss();

        // menu, tastierino, voce, ricerca del modello
        key(null, "dots").performClick(); AlertDialog m = dialog(); shot(tag + "-menu", m);
        ListView lv = m.getListView(); assertEquals(7, lv.getCount());
        lv.performItemClick(lv.getChildAt(4), 4, 4); d = dialog(); shot(tag + "-numpad", d); d.dismiss();
        key(null, "dots").performClick(); lv = dialog().getListView(); lv.performItemClick(lv.getChildAt(5), 5, 5); d = dialog(); shot(tag + "-voice", d); d.dismiss();
        int before = IrPhone.SENT.size();
        key(null, "dots").performClick(); lv = dialog().getListView(); lv.performItemClick(lv.getChildAt(2), 2, 2); idle(3200);
        assertTrue(IrPhone.SENT.size() >= before + 2);
        text(it ? "TOCCA QUI" : "TAP HERE").performClick();
        int stopped = IrPhone.SENT.size(); idle(5000); assertEquals(stopped, IrPhone.SENT.size());
        text(it ? "Selezionato" : "Selected");

        // "Non so la marca": al ventesimo codice, uno ogni 0,8 secondi
        key(null, "dots").performClick(); lv = dialog().getListView(); lv.performItemClick(lv.getChildAt(3), 3, 3); idle(300);
        TextView st = text(it ? "TOCCA QUI" : "TAP HERE"); for (int i = 0; i < 400 && !st.getText().toString().contains(" 20/"); i++) idle(50);
        text(" 20/"); shot(tag + "-finder");
        text(it ? "TOCCA QUI" : "TAP HERE").performClick();
    }

    @Test @Config(qualifiers = "en-rUS-w411dp-h823dp-xxhdpi") public void phoneEn() throws Exception { walk("phone-en", false); }
    @Test @Config(qualifiers = "it-rIT-w411dp-h823dp-xxhdpi") public void phoneIt() throws Exception { walk("phone-it", true); }
    @Test @Config(qualifiers = "en-rUS-w600dp-h960dp-xhdpi") public void tablet7En() throws Exception { walk("t7-en", false); }
    @Test @Config(qualifiers = "it-rIT-w600dp-h960dp-xhdpi") public void tablet7It() throws Exception { walk("t7-it", true); }
    @Test @Config(qualifiers = "en-rUS-w1280dp-h800dp-land-xhdpi") public void tablet10En() throws Exception { walk("t10-en", false); }
    @Test @Config(qualifiers = "it-rIT-w1280dp-h800dp-land-xhdpi") public void tablet10It() throws Exception { walk("t10-it", true); }

    @Test @Config(qualifiers = "en-rUS-w411dp-h823dp-xhdpi") public void phoneWithoutInfrared() {
        IrPhone.emitter = false; open("Samsung", 0);
        text("no infrared transmitter"); tap(key(TvDb.Key.POWER, null), .5f, .5f); assertTrue(IrPhone.SENT.isEmpty());
    }

    /** La neve si posa sui tasti, cade da quello premuto senza bloccare il segnale, si accende e si spegne dal menu. */
    @Test @Config(qualifiers = "en-rUS-w411dp-h823dp-xhdpi") public void snow() throws Exception {
        open("LG", 0); idle(1000);
        SnowView s = null; for (View v : views(a.getWindow().getDecorView())) if (v instanceof SnowView) s = (SnowView) v;
        assertFalse(s.snowing());
        key(null, "dots").performClick(); ListView lv = dialog().getListView(); lv.performItemClick(lv.getChildAt(6), 6, 6);
        for (int i = 0; i < 240 && s.covered() < 14; i++) idle(1000);
        assertTrue("covered " + s.covered(), s.covered() >= 14); shot("snow");
        RemoteViews.KeyButton power = key(TvDb.Key.POWER, null); for (int i = 0; i < 120 && s.depthOn(power) < 4; i++) idle(1000);
        float before = s.depthOn(power); assertTrue("depth " + before, before > 4);
        ViewGroup content = a.findViewById(android.R.id.content); int[] at = new int[2]; power.getLocationInWindow(at); int[] c0 = new int[2]; content.getLocationInWindow(c0);
        long t = SystemClock.uptimeMillis(); float x = at[0] - c0[0] + power.getWidth() / 2f, y = at[1] - c0[1] + power.getHeight() / 2f;
        content.dispatchTouchEvent(MotionEvent.obtain(t, t, MotionEvent.ACTION_DOWN, x, y, 0)); assertEquals("the touch goes through the snow", 1, IrPhone.SENT.size());
        idle(150); shot("snow-press"); content.dispatchTouchEvent(MotionEvent.obtain(t, t + 150, MotionEvent.ACTION_UP, x, y, 0));
        assertTrue(s.depthOn(power) < before * .5f);
        key(null, "dots").performClick(); lv = dialog().getListView(); lv.performItemClick(lv.getChildAt(6), 6, 6); idle(200);
        assertFalse(s.snowing()); assertEquals(0, s.covered()); assertFalse(a.getSharedPreferences("p", 0).getBoolean(SnowView.PREF, true));
    }

    @Test public void iconAndName() throws Exception {
        Context c = RuntimeEnvironment.getApplication();
        assertFalse(c.getString(R.string.app_name).isEmpty());
        Bitmap b = Bitmap.createBitmap(432, 432, Bitmap.Config.ARGB_8888); android.graphics.drawable.Drawable d = c.getDrawable(R.mipmap.ic_launcher);
        d.setBounds(0, 0, 432, 432); d.draw(new Canvas(b)); OUT.mkdirs();
        try (FileOutputStream o = new FileOutputStream(new File(OUT, "icon.png"))) { b.compress(Bitmap.CompressFormat.PNG, 100, o); }
    }
}
