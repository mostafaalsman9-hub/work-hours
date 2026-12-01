package com.mano.hours;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class Main extends Activity {
    static final int BG = Color.parseColor("#0A0F1F"), CARD = Color.parseColor("#161E36"), ACC = Color.parseColor("#60A5FA"),
            TXT = Color.parseColor("#EEF3FD"), SUB = Color.parseColor("#8F9BB8"), GRN = Color.parseColor("#4ADE80"), AMB = Color.parseColor("#FBBF24"), RD = Color.parseColor("#F87171"), DEEP = Color.parseColor("#1C2D5C");
    SharedPreferences sp; JSONArray shifts; LinearLayout body; Handler h = new Handler(); TextView live;
    Runnable tick = new Runnable() { public void run() { if (live != null && start() > 0) live.setText(hm(System.currentTimeMillis() - start())); h.postDelayed(this, 1000); } };

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }
    long start() { return sp.getLong("start", 0); }
    String hm(long ms) { long m = ms / 60000; return String.format(Locale.US, "%d:%02d:%02d", m / 60, m % 60, (ms / 1000) % 60); }
    String hh(long ms) { long m = ms / 60000; return (m / 60) + " س " + (m % 60) + " د"; }
    double rate() { try { return Double.parseDouble(sp.getString("rate", "0")); } catch (Exception e) { return 0; } }
    void save() { sp.edit().putString("s", shifts.toString()).apply(); render(); }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); sp = getSharedPreferences("d", 0);
        try { shifts = new JSONArray(sp.getString("s", "[]")); } catch (Exception e) { shifts = new JSONArray(); }
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG); sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16), dp(40), dp(16), dp(40)); sv.addView(c);
        c.addView(tv("⏱️ ساعات شغلي", 30, ACC, true));
        c.addView(tv("سجّل حضورك وانصرافك واعرف ساعاتك وأجرك", 14, SUB, false));
        body = new LinearLayout(this); body.setOrientation(LinearLayout.VERTICAL); c.addView(body, lp(14));
        setContentView(sv); render(); h.post(tick);
    }

    @Override protected void onDestroy() { h.removeCallbacks(tick); super.onDestroy(); }

    long sumSince(long from) { long t = 0; for (int i = 0; i < shifts.length(); i++) { JSONObject o = shifts.optJSONObject(i); if (o.optLong("a") >= from) t += o.optLong("b") - o.optLong("a"); } return t; }

    void render() {
        body.removeAllViews();
        boolean on = start() > 0;
        LinearLayout s = new LinearLayout(this); s.setOrientation(LinearLayout.VERTICAL); s.setGravity(Gravity.CENTER); s.setPadding(dp(16), dp(20), dp(16), dp(20)); s.setBackground(bg(DEEP, 24));
        s.addView(tv(on ? "🟢 شغال من " + new SimpleDateFormat("h:mm a", Locale.US).format(new Date(start())) : "⚪ مش في وردية", 15, on ? GRN : SUB, true));
        live = tv(on ? hm(System.currentTimeMillis() - start()) : "0:00:00", 44, TXT, true); s.addView(live, lp(4));
        body.addView(s);
        TextView go = tv(on ? "⏹ انصراف" : "▶ حضور", 19, Color.BLACK, true); go.setGravity(Gravity.CENTER); go.setPadding(dp(14), dp(16), dp(14), dp(16)); go.setBackground(bg(on ? RD : ACC, 16));
        go.setOnClickListener(v -> { if (start() > 0) { try { JSONObject o = new JSONObject(); o.put("a", start()); o.put("b", System.currentTimeMillis()); shifts.put(o); } catch (Exception e) {} sp.edit().putLong("start", 0).apply(); save(); } else { sp.edit().putLong("start", System.currentTimeMillis()).apply(); render(); } });
        body.addView(go, lp(12));
        Calendar c = Calendar.getInstance(); c.set(Calendar.HOUR_OF_DAY, 0); c.set(Calendar.MINUTE, 0); c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0); long today = c.getTimeInMillis();
        c.add(Calendar.DAY_OF_YEAR, -6); long week = c.getTimeInMillis();
        c.setTimeInMillis(today); c.set(Calendar.DAY_OF_MONTH, 1); long month = c.getTimeInMillis();
        long td = sumSince(today), wk = sumSince(week), mo = sumSince(month);
        double r = rate();
        LinearLayout st = new LinearLayout(this); st.setOrientation(LinearLayout.VERTICAL); st.setPadding(dp(16), dp(14), dp(16), dp(14)); st.setBackground(bg(CARD, 16));
        st.addView(tv("النهارده: " + hh(td) + (r > 0 ? "  ≈ " + Math.round(td / 3600000.0 * r) + " ج.م" : ""), 15, TXT, true));
        st.addView(tv("آخر ٧ أيام: " + hh(wk) + (r > 0 ? "  ≈ " + Math.round(wk / 3600000.0 * r) + " ج.م" : ""), 15, TXT, true), lp(6));
        st.addView(tv("الشهر ده: " + hh(mo) + (r > 0 ? "  ≈ " + Math.round(mo / 3600000.0 * r) + " ج.م" : ""), 15, AMB, true), lp(6));
        body.addView(st, lp(12));
        TextView rt = tv("💰 سعر الساعة: " + (r > 0 ? Math.round(r) + " ج.م" : "غير محدد (دوس لتحديده)"), 14, ACC, true); rt.setPadding(dp(14), dp(12), dp(14), dp(12)); rt.setBackground(bg(CARD, 12));
        rt.setOnClickListener(v -> setRate()); body.addView(rt, lp(10));
        body.addView(tv("الورديات", 16, TXT, true), lp(16));
        SimpleDateFormat f = new SimpleDateFormat("d/M  h:mm a", Locale.US);
        for (int i = shifts.length() - 1; i >= 0; i--) { final int k = i; JSONObject o = shifts.optJSONObject(i); TextView t = tv(f.format(new Date(o.optLong("a"))) + " ← " + new SimpleDateFormat("h:mm a", Locale.US).format(new Date(o.optLong("b"))) + "   •   " + hh(o.optLong("b") - o.optLong("a")), 13, TXT, false); t.setPadding(dp(14), dp(11), dp(14), dp(11)); t.setBackground(bg(CARD, 12));
            t.setOnLongClickListener(x -> { new AlertDialog.Builder(this).setMessage("حذف الوردية؟").setPositiveButton("حذف", (y, w) -> { shifts.remove(k); save(); }).setNegativeButton("إلغاء", null).show(); return true; }); body.addView(t, lp(6)); }
        body.addView(tv("الوردية المفتوحة بتتحفظ حتى لو قفلت التطبيق. ضغطة طويلة تحذف وردية. الأجر تقريبي = الساعات × السعر. الأسبوع = آخر ٧ أيام.", 12, SUB, false), lp(14));
    }

    void setRate() {
        final EditText e = new EditText(this); e.setHint("سعر الساعة (جنيه)"); e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL); e.setSingleLine(true);
        LinearLayout f = new LinearLayout(this); f.setPadding(dp(20), dp(10), dp(20), 0); f.addView(e, new LinearLayout.LayoutParams(-1, -2));
        new AlertDialog.Builder(this).setTitle("سعر الساعة").setView(f).setPositiveButton("حفظ", (x, w) -> { sp.edit().putString("rate", e.getText().toString().trim()).apply(); render(); }).setNegativeButton("إلغاء", null).show();
    }
}
