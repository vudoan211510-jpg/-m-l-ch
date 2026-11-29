package com.example.amlich;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.TimePickerDialog;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.InputType;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {

    private static final String[] DOW = {"CN", "T2", "T3", "T4", "T5", "T6", "T7"};
    private static final String[] DOW_FULL = {"Chủ nhật", "Thứ hai", "Thứ ba", "Thứ tư", "Thứ năm", "Thứ sáu", "Thứ bảy"};
    private static final String[] BEFORE_LABELS = {"Không nhắc", "Đúng ngày", "Trước 1 ngày", "Trước 3 ngày", "Trước 7 ngày"};
    private static final int[] BEFORE_VALUES = {-1, 0, 1, 3, 7};

    private static final int RED = Color.parseColor("#C62828");
    private static final int ORANGE = Color.parseColor("#E65100");
    private static final int BLUE = Color.parseColor("#1565C0");
    private static final int GRAY = Color.parseColor("#757575");
    private static final int TEXT = Color.parseColor("#212121");

    private int monthStartJd, selJd, todayJd;
    private List<EventStore.Ev> events = new ArrayList<>();
    private TextView tvToday, tvMonth;
    private LinearLayout gridBox, detailBox;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }
        goToday();
        buildUi();
        Scheduler.scheduleAll(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        todayJd = LunarCalendar.todayJd();
        refresh();
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density + 0.5f);
    }

    private TextView tv(String s, int sp, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    private void goToday() {
        todayJd = LunarCalendar.todayJd();
        selJd = todayJd;
        LunarCalendar.Lunar l = LunarCalendar.fromJd(todayJd);
        monthStartJd = todayJd - l.day + 1;
    }

    private void buildUi() {
        ScrollView sv = new ScrollView(this);
        sv.setFillViewport(true);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(12), dp(32), dp(12), dp(24));
        sv.addView(root);

        root.addView(tv("Âm Lịch Việt Nam", 24, BLUE, true));
        tvToday = tv("", 14, TEXT, false);
        tvToday.setPadding(0, dp(4), 0, dp(12));
        root.addView(tvToday);

        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setGravity(Gravity.CENTER_VERTICAL);
        Button prev = new Button(this);
        prev.setText("‹");
        prev.setOnClickListener(v -> {
            LunarCalendar.Lunar p = LunarCalendar.fromJd(monthStartJd - 1);
            monthStartJd = monthStartJd - p.day;
            fixSelection();
            refresh();
        });
        Button next = new Button(this);
        next.setText("›");
        next.setOnClickListener(v -> {
            monthStartJd = monthStartJd + LunarCalendar.monthLength(monthStartJd);
            fixSelection();
            refresh();
        });
        tvMonth = tv("", 16, TEXT, true);
        tvMonth.setGravity(Gravity.CENTER);
        nav.addView(prev, new LinearLayout.LayoutParams(dp(56), LinearLayout.LayoutParams.WRAP_CONTENT));
        nav.addView(tvMonth, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        nav.addView(next, new LinearLayout.LayoutParams(dp(56), LinearLayout.LayoutParams.WRAP_CONTENT));
        root.addView(nav);

        Button btnToday = new Button(this);
        btnToday.setText("Về hôm nay");
        btnToday.setOnClickListener(v -> {
            goToday();
            refresh();
        });
        root.addView(btnToday);

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < 7; i++) {
            TextView h = tv(DOW[i], 13, i == 0 ? RED : GRAY, true);
            h.setGravity(Gravity.CENTER);
            h.setPadding(0, dp(8), 0, dp(4));
            head.addView(h, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        }
        root.addView(head);

        gridBox = new LinearLayout(this);
        gridBox.setOrientation(LinearLayout.VERTICAL);
        root.addView(gridBox);

        detailBox = new LinearLayout(this);
        detailBox.setOrientation(LinearLayout.VERTICAL);
        detailBox.setPadding(0, dp(16), 0, 0);
        root.addView(detailBox);

        setContentView(sv);
    }

    private void fixSelection() {
        int len = LunarCalendar.monthLength(monthStartJd);
        if (todayJd >= monthStartJd && todayJd < monthStartJd + len) selJd = todayJd;
        else selJd = monthStartJd;
    }

    private String dateText(LunarCalendar.Lunar l) {
        return "ngày " + l.day + " tháng " + l.month + (l.leap ? " (nhuận)" : "")
                + " năm " + LunarCalendar.yearName(l.year);
    }

    private List<EventStore.Ev> eventsOn(int day, int month, int year, boolean leap) {
        List<EventStore.Ev> out = new ArrayList<>();
        if (leap) return out;
        for (EventStore.Ev e : events) {
            if (e.day == day && e.month == month && (e.yearly || e.year == year)) out.add(e);
        }
        return out;
    }

    private void refresh() {
        events = EventStore.load(this);

        LunarCalendar.Lunar t = LunarCalendar.fromJd(todayJd);
        tvToday.setText("Hôm nay: " + DOW_FULL[(todayJd + 1) % 7] + ", " + dateText(t));

        LunarCalendar.Lunar first = LunarCalendar.fromJd(monthStartJd);
        int len = LunarCalendar.monthLength(monthStartJd);
        tvMonth.setText("Tháng " + first.month + (first.leap ? " nhuận" : "")
                + " · " + LunarCalendar.yearName(first.year)
                + "\n(" + (len == 30 ? "tháng đủ" : "tháng thiếu") + ")");

        buildGrid(first, len);
        buildDetail();
    }

    private void buildGrid(LunarCalendar.Lunar first, int len) {
        gridBox.removeAllViews();
        int startDow = (monthStartJd + 1) % 7;
        int rows = (startDow + len + 6) / 7;
        for (int r = 0; r < rows; r++) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int c = 0; c < 7; c++) {
                int idx = r * 7 + c - startDow;
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(54), 1f);
                lp.setMargins(dp(1), dp(1), dp(1), dp(1));
                if (idx < 0 || idx >= len) {
                    row.addView(new View(this), lp);
                    continue;
                }
                final int day = idx + 1;
                final int jd = monthStartJd + idx;
                boolean has = !eventsOn(day, first.month, first.year, first.leap).isEmpty();
                boolean special = day == 1 || day == 15;
                boolean holiday = LunarCalendar.holiday(day, first.month, first.leap) != null;

                String label = String.valueOf(day);
                SpannableString ss = new SpannableString(has ? label + "\n●" : label);
                if (has) {
                    ss.setSpan(new ForegroundColorSpan(BLUE), label.length() + 1, ss.length(),
                            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                }
                TextView cell = new TextView(this);
                cell.setText(ss);
                cell.setTextSize(17);
                cell.setGravity(Gravity.CENTER);
                cell.setTextColor(holiday ? ORANGE : (special ? RED : TEXT));
                if (holiday || special) cell.setTypeface(Typeface.DEFAULT_BOLD);

                GradientDrawable bg = new GradientDrawable();
                bg.setCornerRadius(dp(10));
                bg.setColor(jd == selJd ? Color.parseColor("#BBDEFB") : Color.parseColor("#F5F5F5"));
                if (jd == todayJd) bg.setStroke(dp(2), BLUE);
                cell.setBackground(bg);

                cell.setOnClickListener(v -> {
                    selJd = jd;
                    refresh();
                });
                row.addView(cell, lp);
            }
            gridBox.addView(row);
        }
    }

    private void buildDetail() {
        detailBox.removeAllViews();
        LunarCalendar.Lunar l = LunarCalendar.fromJd(selJd);
        detailBox.addView(tv(DOW_FULL[(selJd + 1) % 7] + ", " + dateText(l), 17, TEXT, true));

        String hol = LunarCalendar.holiday(l.day, l.month, l.leap);
        if (hol != null) detailBox.addView(tv(hol, 15, ORANGE, true));
        else if (l.day == 1 && !l.leap) detailBox.addView(tv("Mùng một", 14, RED, false));
        else if (l.day == 15 && !l.leap) detailBox.addView(tv("Ngày rằm", 14, RED, false));

        List<EventStore.Ev> list = eventsOn(l.day, l.month, l.year, l.leap);
        if (list.isEmpty()) {
            TextView none = tv("Chưa có sự kiện nào", 14, GRAY, false);
            none.setPadding(0, dp(8), 0, dp(8));
            detailBox.addView(none);
        }
        for (final EventStore.Ev e : list) {
            TextView row = tv(e.title + "\n" + describe(e), 15, TEXT, false);
            row.setPadding(dp(12), dp(10), dp(12), dp(10));
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(dp(10));
            bg.setColor(Color.parseColor("#E3F2FD"));
            row.setBackground(bg);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, dp(6), 0, dp(2));
            row.setOnClickListener(v -> showEditor(e));
            detailBox.addView(row, lp);
        }

        Button add = new Button(this);
        add.setText("+ Thêm sự kiện");
        add.setOnClickListener(v -> showEditor(null));
        detailBox.addView(add);
    }

    private String describe(EventStore.Ev e) {
        String s = e.yearly ? "Hằng năm" : "Chỉ năm " + LunarCalendar.yearName(e.year);
        if (e.before < 0) return s + " · Không nhắc";
        s += e.before == 0 ? " · Nhắc đúng ngày" : " · Nhắc trước " + e.before + " ngày";
        return s + String.format(Locale.US, " lúc %02d:%02d", e.hour, e.minute);
    }

    private void showEditor(final EventStore.Ev existing) {
        final EventStore.Ev ev = new EventStore.Ev();
        LunarCalendar.Lunar sel = LunarCalendar.fromJd(selJd);
        if (existing != null) {
            ev.id = existing.id;
            ev.title = existing.title;
            ev.day = existing.day;
            ev.month = existing.month;
            ev.year = existing.year;
            ev.yearly = existing.yearly;
            ev.before = existing.before;
            ev.hour = existing.hour;
            ev.minute = existing.minute;
        } else {
            ev.id = System.currentTimeMillis() & 0x3fffffffL;
            ev.day = sel.day;
            ev.month = sel.month;
            ev.year = sel.year;
        }

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(12), dp(20), dp(4));

        final EditText etTitle = new EditText(this);
        etTitle.setHint("Tên sự kiện (ví dụ: Giỗ ông nội)");
        etTitle.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        etTitle.setText(ev.title);
        box.addView(etTitle);

        LinearLayout dm = new LinearLayout(this);
        dm.setOrientation(LinearLayout.HORIZONTAL);
        dm.setGravity(Gravity.CENTER_VERTICAL);
        dm.setPadding(0, dp(8), 0, 0);
        dm.addView(tv("Ngày ", 15, TEXT, false));
        final Spinner spDay = new Spinner(this);
        String[] days = new String[30];
        for (int i = 0; i < 30; i++) days[i] = String.valueOf(i + 1);
        spDay.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, days));
        spDay.setSelection(ev.day - 1);
        dm.addView(spDay);
        dm.addView(tv("  Tháng ", 15, TEXT, false));
        final Spinner spMonth = new Spinner(this);
        String[] months = new String[12];
        for (int i = 0; i < 12; i++) months[i] = String.valueOf(i + 1);
        spMonth.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, months));
        spMonth.setSelection(ev.month - 1);
        dm.addView(spMonth);
        box.addView(dm);

        final CheckBox cb = new CheckBox(this);
        cb.setText("Lặp lại hằng năm");
        cb.setChecked(ev.yearly);
        box.addView(cb);

        box.addView(tv("Nhắc nhở", 15, TEXT, false));
        final Spinner spBefore = new Spinner(this);
        spBefore.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, BEFORE_LABELS));
        int bi = 1;
        for (int i = 0; i < BEFORE_VALUES.length; i++) if (BEFORE_VALUES[i] == ev.before) bi = i;
        spBefore.setSelection(bi);
        box.addView(spBefore);

        final int[] time = {ev.hour, ev.minute};
        final Button btnTime = new Button(this);
        btnTime.setText(String.format(Locale.US, "Giờ nhắc: %02d:%02d", time[0], time[1]));
        btnTime.setOnClickListener(v -> new TimePickerDialog(this, (view, h, m) -> {
            time[0] = h;
            time[1] = m;
            btnTime.setText(String.format(Locale.US, "Giờ nhắc: %02d:%02d", h, m));
        }, time[0], time[1], true).show());
        box.addView(btnTime);

        ScrollView sv = new ScrollView(this);
        sv.addView(box);

        AlertDialog.Builder b = new AlertDialog.Builder(this)
                .setTitle(existing == null ? "Thêm sự kiện âm lịch" : "Sửa sự kiện")
                .setView(sv)
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Lưu", (d, w) -> {
                    String title = etTitle.getText().toString().trim();
                    ev.title = title.isEmpty() ? "Sự kiện" : title;
                    ev.day = spDay.getSelectedItemPosition() + 1;
                    ev.month = spMonth.getSelectedItemPosition() + 1;
                    ev.yearly = cb.isChecked();
                    ev.before = BEFORE_VALUES[spBefore.getSelectedItemPosition()];
                    ev.hour = time[0];
                    ev.minute = time[1];

                    List<EventStore.Ev> list = EventStore.load(this);
                    boolean found = false;
                    for (int i = 0; i < list.size(); i++) {
                        if (list.get(i).id == ev.id) {
                            list.set(i, ev);
                            found = true;
                        }
                    }
                    if (!found) list.add(ev);
                    EventStore.save(this, list);
                    Scheduler.schedule(this, ev);
                    refresh();
                });
        if (existing != null) {
            b.setNeutralButton("Xóa", (d, w) -> {
                List<EventStore.Ev> list = EventStore.load(this);
                for (int i = list.size() - 1; i >= 0; i--) {
                    if (list.get(i).id == ev.id) list.remove(i);
                }
                EventStore.save(this, list);
                Scheduler.cancel(this, ev.id);
                refresh();
            });
        }
        b.show();
    }
}
