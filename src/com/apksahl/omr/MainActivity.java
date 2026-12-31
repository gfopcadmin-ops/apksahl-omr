package com.apksahl.omr;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.apksahl.uikit.Ui;

import java.util.Calendar;
import java.util.Locale;

/** حاسبة العمر — APKSahl. تحسب العمر بالسنوات والأشهر والأيام، إجمالي الأيام، واليوم حتى عيد الميلاد القادم. */
public class MainActivity extends Activity {
    private Ui u;
    private EditText d, m, y;
    private LinearLayout out;
    private TextView big, sub, hint;

    private static final String[] WD = {"الأحد", "الاثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت"};
    private static final String[] WDL = {"الأحد", "الاثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت"};
    private static final String[] GM = {"يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو", "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"};

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        u = new Ui(this);
        int c1 = 0xFF0B6E4F, c2 = 0xFF17A673;
        u.statusBar(c1);
        LinearLayout root = u.col();
        root.setBackgroundColor(u.bg);
        root.addView(u.hero("أدوات APK سهل", "حاسبة العمر", "اعرف عمرك بالسنوات والأشهر والأيام، وكم يوماً عشت، وكم بقي لعيد ميلادك.", c1, c2));

        LinearLayout body = u.body();
        LinearLayout card = u.card();
        TextView t = u.tv("تاريخ الميلاد", 16, u.ink, true);
        card.addView(t);
        LinearLayout row = u.row();
        row.setLayoutDirection(LinearLayout.LAYOUT_DIRECTION_LTR);
        d = u.input("اليوم", true);
        m = u.input("الشهر", true);
        y = u.input("السنة", true);
        LinearLayout.LayoutParams p1 = u.weight(1f); p1.setMarginEnd(u.dp(8));
        LinearLayout.LayoutParams p2 = u.weight(1f); p2.setMarginEnd(u.dp(8));
        row.addView(d, p1); row.addView(m, p2); row.addView(y, u.weight(1.3f));
        card.addView(row, u.match(12));
        hint = u.tv("مثال: 15 / 9 / 1995", 12.5f, u.muted, false);
        card.addView(hint, u.match(8));
        TextView btn = u.button("احسب عمري", c1, c2);
        card.addView(btn);
        body.addView(card);

        // لوحة النتيجة
        out = u.col();
        out.setBackground(u.rd(u.dark, 22));
        out.setPadding(u.dp(18), u.dp(18), u.dp(18), u.dp(18));
        out.setLayoutParams(u.match(14));
        out.setVisibility(android.view.View.GONE);
        TextView k = u.tv("عمرك الآن", 13, 0xFF9FD8B8, true);
        out.addView(k);
        big = u.tv("", 25, 0xFFFFFFFF, true);
        out.addView(big, u.match(6));
        sub = u.tv("", 13.5f, 0xFFE9C46A, true);
        out.addView(sub, u.match(8));
        body.addView(out);

        LinearLayout res = u.card();
        res.addView(u.tv("تفاصيل أكثر", 16, u.ink, true));
        res.addView(u.divider());
        final String[] keys = {"إجمالي الأشهر", "إجمالي الأسابيع", "إجمالي الأيام", "إجمالي الساعات (تقريباً)", "إجمالي الدقائق (تقريباً)", "يوم ميلادك", "عيد ميلادك القادم"};
        final TextView[] vals = new TextView[keys.length];
        for (int i = 0; i < keys.length; i++) {
            LinearLayout r = u.row();
            r.setPadding(0, u.dp(6), 0, u.dp(6));
            r.addView(u.tv(keys[i], 14, u.muted, false), u.weight(1f));
            vals[i] = u.tv("—", 14.5f, u.ink, true);
            vals[i].setGravity(Gravity.END);
            r.addView(vals[i]);
            res.addView(r);
        }
        res.setVisibility(android.view.View.GONE);
        res.setTag("res");
        body.addView(res);

        btn.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { calc(res, vals); } });
        root.addView(body);
        setContentView(u.scroll(root));
    }

    private void err(String s) {
        hint.setText(s);
        hint.setTextColor(u.bad);
    }

    private void calc(LinearLayout res, TextView[] vals) {
        double dd = Ui.parse(d.getText().toString()), mm = Ui.parse(m.getText().toString()), yy = Ui.parse(y.getText().toString());
        if (Double.isNaN(dd) || Double.isNaN(mm) || Double.isNaN(yy) || dd != Math.floor(dd) || mm != Math.floor(mm) || yy != Math.floor(yy)) {
            err("أدخل تاريخ ميلادك بالأرقام: اليوم ثم الشهر ثم السنة."); out.setVisibility(android.view.View.GONE); res.setVisibility(android.view.View.GONE); return;
        }
        Calendar born = Calendar.getInstance();
        born.setLenient(false);
        try { born.set((int) yy, (int) mm - 1, (int) dd); born.getTimeInMillis(); } catch (Exception e) { err("التاريخ غير صحيح. تأكد من اليوم والشهر والسنة (مثال: 15 / 9 / 1995)."); out.setVisibility(android.view.View.GONE); res.setVisibility(android.view.View.GONE); return; }
        Calendar now = Calendar.getInstance();
        if (born.after(now)) { err("تاريخ الميلاد لا يمكن أن يكون في المستقبل."); out.setVisibility(android.view.View.GONE); res.setVisibility(android.view.View.GONE); return; }
        if (born.get(Calendar.YEAR) < 1900) { err("أدخل سنة ميلاد بين 1900 و" + now.get(Calendar.YEAR) + "."); return; }
        hint.setText("مثال: 15 / 9 / 1995"); hint.setTextColor(u.muted);

        int years = now.get(Calendar.YEAR) - born.get(Calendar.YEAR);
        int months = now.get(Calendar.MONTH) - born.get(Calendar.MONTH);
        int days = now.get(Calendar.DAY_OF_MONTH) - born.get(Calendar.DAY_OF_MONTH);
        if (days < 0) {
            months--;
            Calendar tmp = (Calendar) now.clone();
            tmp.add(Calendar.MONTH, -1);
            days += tmp.getActualMaximum(Calendar.DAY_OF_MONTH);
        }
        if (months < 0) { years--; months += 12; }

        long totalDays = 0;
        Calendar c = (Calendar) born.clone();
        while (c.before(now)) { c.add(Calendar.DAY_OF_MONTH, 1); totalDays++; }
        long totalMonths = years * 12L + months;

        // عيد الميلاد القادم
        Calendar nb = (Calendar) born.clone();
        nb.set(Calendar.YEAR, now.get(Calendar.YEAR));
        if (!nb.after(now)) nb.set(Calendar.YEAR, now.get(Calendar.YEAR) + 1);
        long until = 0;
        Calendar c2 = (Calendar) now.clone();
        while (c2.before(nb)) { c2.add(Calendar.DAY_OF_MONTH, 1); until++; }

        big.setText(years + " سنة و" + months + " شهر و" + days + " يوم");
        sub.setText("عيد ميلادك القادم: " + WDL[nb.get(Calendar.DAY_OF_WEEK) - 1] + " " + nb.get(Calendar.DAY_OF_MONTH) + " " + GM[nb.get(Calendar.MONTH)] + " — بعد " + until + " يوماً");
        vals[0].setText(Ui.ints(totalMonths) + " شهراً");
        vals[1].setText(Ui.ints(totalDays / 7) + " أسبوعاً");
        vals[2].setText(Ui.ints(totalDays) + " يوماً");
        vals[3].setText(Ui.ints(totalDays * 24) + " ساعة");
        vals[4].setText(Ui.ints(totalDays * 1440) + " دقيقة");
        vals[5].setText(WDL[born.get(Calendar.DAY_OF_WEEK) - 1]);
        vals[6].setText("بعد " + until + " يوماً");
        out.setVisibility(android.view.View.VISIBLE);
        res.setVisibility(android.view.View.VISIBLE);
    }
}
