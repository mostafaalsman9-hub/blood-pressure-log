package com.mano.pressure;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class Main extends Activity {
    static final int BG = Color.parseColor("#140A0E"), CARD = Color.parseColor("#251520"), ACC = Color.parseColor("#FB7185"),
            TXT = Color.parseColor("#FDF2F4"), SUB = Color.parseColor("#B69AA4"), GRN = Color.parseColor("#4ADE80"),
            AMB = Color.parseColor("#FBBF24"), ORG = Color.parseColor("#FB923C"), RD = Color.parseColor("#F87171"), DEEP = Color.parseColor("#4C1024");
    SharedPreferences sp; JSONArray list; LinearLayout body;

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }
    GradientDrawable bg(int c, int r) { GradientDrawable g = new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    TextView tv(String s, int size, int color, boolean bold) { TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    LinearLayout.LayoutParams lp(int top) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(top); return p; }
    EditText num(String h) { EditText e = new EditText(this); e.setHint(h); e.setInputType(InputType.TYPE_CLASS_NUMBER); e.setSingleLine(true); return e; }
    LinearLayout form(View... v) { LinearLayout f = new LinearLayout(this); f.setOrientation(LinearLayout.VERTICAL); f.setPadding(dp(20), dp(10), dp(20), 0); f.setLayoutDirection(View.LAYOUT_DIRECTION_RTL); for (View x : v) f.addView(x); return f; }
    int iv(EditText e) { try { return Integer.parseInt(e.getText().toString().trim()); } catch (Exception x) { return -1; } }
    void save() { sp.edit().putString("l", list.toString()).apply(); render(); }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); sp = getSharedPreferences("d", 0);
        try { list = new JSONArray(sp.getString("l", "[]")); } catch (Exception e) { list = new JSONArray(); }
        ScrollView sv = new ScrollView(this); sv.setBackgroundColor(BG); sv.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(16), dp(40), dp(16), dp(40)); sv.addView(c);
        c.addView(tv("🫀 ضغطي", 30, ACC, true));
        c.addView(tv("سجل قياسات الضغط والنبض ومتابعة الاتجاه", 14, SUB, false));
        body = new LinearLayout(this); body.setOrientation(LinearLayout.VERTICAL); c.addView(body, lp(14));
        setContentView(sv); render();
    }

    // 0 normal, 1 elevated, 2 high1, 3 high2, 4 crisis
    int level(int s, int d) {
        if (s >= 180 || d >= 120) return 4;
        if (s >= 140 || d >= 90) return 3;
        if (s >= 130 || d >= 80) return 2;
        if (s >= 120) return 1;
        if (s < 90 || d < 60) return 5; // low
        return 0;
    }

    String lvlName(int l) { return l == 0 ? "طبيعي" : l == 1 ? "مرتفع قليلاً" : l == 2 ? "ضغط عالي - مرحلة ١" : l == 3 ? "ضغط عالي - مرحلة ٢" : l == 4 ? "عالي جداً - راجع دكتور فوراً" : "منخفض"; }
    int lvlColor(int l) { return l == 0 ? GRN : l == 1 ? AMB : l == 2 ? ORG : l == 3 ? RD : l == 4 ? Color.parseColor("#EF4444") : Color.parseColor("#60A5FA"); }

    void render() {
        body.removeAllViews();
        int n = list.length();
        TextView add = tv("＋ قياس جديد", 17, Color.BLACK, true); add.setGravity(Gravity.CENTER);
        add.setPadding(dp(14), dp(15), dp(14), dp(15)); add.setBackground(bg(ACC, 16));
        add.setOnClickListener(v -> addReading()); body.addView(add);

        if (n == 0) {
            body.addView(tv("سجّل قياسك: الضغط الانقباضي (العالي) والانبساطي (الواطي) والنبض. التطبيق يصنّف كل قياس ويحسب متوسط آخر ٧ قياسات.", 14, SUB, false), lp(14));
            body.addView(tv("اقعد مرتاح ٥ دقايق قبل القياس، وقياس واحد مش تشخيص.", 12, SUB, false), lp(10));
            return;
        }
        JSONObject last = list.optJSONObject(n - 1);
        int ls = last.optInt("s"), ld = last.optInt("d"), lp2 = level(ls, ld);
        LinearLayout s = new LinearLayout(this); s.setOrientation(LinearLayout.VERTICAL); s.setPadding(dp(16), dp(16), dp(16), dp(16)); s.setBackground(bg(DEEP, 20));
        s.addView(tv("آخر قياس", 13, SUB, false));
        s.addView(tv(ls + " / " + ld, 32, TXT, true), lp(2));
        s.addView(tv(lvlName(lp2) + (last.optInt("p") > 0 ? "   •   النبض " + last.optInt("p") : ""), 15, lvlColor(lp2), true), lp(4));
        body.addView(s, lp(12));

        int cnt = Math.min(7, n), sSum = 0, dSum = 0;
        for (int i = n - cnt; i < n; i++) { sSum += list.optJSONObject(i).optInt("s"); dSum += list.optJSONObject(i).optInt("d"); }
        LinearLayout av = new LinearLayout(this); av.setOrientation(LinearLayout.VERTICAL); av.setPadding(dp(16), dp(14), dp(16), dp(14)); av.setBackground(bg(CARD, 16));
        av.addView(tv("متوسط آخر " + cnt + " قياسات", 13, SUB, false));
        av.addView(tv((sSum / cnt) + " / " + (dSum / cnt), 22, TXT, true), lp(2));
        av.addView(tv("القياسات المسجلة: " + n, 12, SUB, false), lp(2));
        body.addView(av, lp(10));

        body.addView(tv("السجل", 16, TXT, true), lp(16));
        SimpleDateFormat f = new SimpleDateFormat("d/M  h:mm a", Locale.US);
        for (int i = n - 1; i >= 0; i--) {
            final int k = i; JSONObject r = list.optJSONObject(i);
            int lv = level(r.optInt("s"), r.optInt("d"));
            LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL); c.setPadding(dp(14), dp(11), dp(14), dp(11)); c.setBackground(bg(CARD, 12));
            LinearLayout top = new LinearLayout(this); top.setOrientation(LinearLayout.HORIZONTAL); top.setGravity(Gravity.CENTER_VERTICAL);
            View dot = new View(this); dot.setBackground(bg(lvlColor(lv), 6)); LinearLayout.LayoutParams dl = new LinearLayout.LayoutParams(dp(12), dp(12)); dl.setMarginEnd(dp(10)); dot.setLayoutParams(dl);
            TextView v = tv(r.optInt("s") + " / " + r.optInt("d") + (r.optInt("p") > 0 ? "   •   نبض " + r.optInt("p") : ""), 16, TXT, true);
            v.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1));
            top.addView(dot); top.addView(v); top.addView(tv(lvlName(lv), 12, lvlColor(lv), true));
            c.addView(top);
            c.addView(tv(f.format(new Date(r.optLong("t"))), 11, SUB, false), lp(3));
            c.setOnLongClickListener(x -> { new AlertDialog.Builder(this).setMessage("حذف القياس؟").setPositiveButton("حذف", (y, w) -> { list.remove(k); save(); }).setNegativeButton("إلغاء", null).show(); return true; });
            body.addView(c, lp(7));
        }
        body.addView(tv("التصنيف على حدود جمعيات القلب المعتادة (١٤٠/٩٠ وأعلى = عالي). ده مش تشخيص ولا بديل عن الدكتور، ولو قياسك ١٨٠/١٢٠ أو معاك صداع أو ألم صدر روح الطوارئ.", 12, SUB, false), lp(14));
    }

    void addReading() {
        final EditText s = num("الضغط العالي (مثال 120)"), d = num("الضغط الواطي (مثال 80)"), p = num("النبض (اختياري)");
        new AlertDialog.Builder(this).setTitle("قياس جديد").setView(form(s, d, p)).setPositiveButton("حفظ", (x, w) -> {
            int sv = iv(s), dv = iv(d), pv = iv(p);
            if (sv < 60 || sv > 300 || dv < 30 || dv > 200) { Toast.makeText(this, "راجع الأرقام: العالي 60-300 والواطي 30-200", Toast.LENGTH_LONG).show(); return; }
            if (dv >= sv) { Toast.makeText(this, "الضغط الواطي لازم يكون أقل من العالي", Toast.LENGTH_LONG).show(); return; }
            try { JSONObject j = new JSONObject(); j.put("s", sv); j.put("d", dv); j.put("p", Math.max(0, pv)); j.put("t", System.currentTimeMillis()); list.put(j); save(); } catch (Exception e) {}
        }).setNegativeButton("إلغاء", null).show();
    }
}
