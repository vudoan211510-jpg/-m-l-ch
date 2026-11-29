package com.example.amlich;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

public class Scheduler {

    public static void scheduleAll(Context c) {
        for (EventStore.Ev e : EventStore.load(c)) {
            schedule(c, e);
        }
    }

    private static PendingIntent pending(Context c, long id) {
        Intent i = new Intent(c, AlarmReceiver.class);
        i.putExtra(AlarmReceiver.EXTRA_ID, id);
        return PendingIntent.getBroadcast(c, (int) id, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    public static void cancel(Context c, long id) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        am.cancel(pending(c, id));
    }

    public static void schedule(Context c, EventStore.Ev ev) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        am.cancel(pending(c, ev.id));
        if (ev.before < 0) return;
        long t = nextTrigger(ev);
        if (t < 0) return;
        PendingIntent p = pending(c, ev.id);
        if (Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms()) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, t, p);
        } else {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, t, p);
        }
    }

    /** Thời điểm nhắc kế tiếp (millis), hoặc -1 nếu không còn. */
    static long nextTrigger(EventStore.Ev ev) {
        long now = System.currentTimeMillis();
        int ly = LunarCalendar.fromJd(LunarCalendar.todayJd()).year;
        int from = ev.yearly ? ly - 1 : ev.year;
        int to = ev.yearly ? ly + 9 : ev.year;
        for (int y = from; y <= to; y++) {
            int jd = LunarCalendar.eventJd(ev.day, ev.month, y);
            if (jd < 0) continue;
            long t = LunarCalendar.millis(jd - ev.before, ev.hour, ev.minute);
            if (t > now) return t;
        }
        return -1;
    }
}
