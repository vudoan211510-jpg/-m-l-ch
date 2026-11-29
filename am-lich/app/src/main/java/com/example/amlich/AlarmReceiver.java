package com.example.amlich;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

public class AlarmReceiver extends BroadcastReceiver {
    public static final String EXTRA_ID = "event_id";
    private static final String CHANNEL = "su_kien_am_lich";

    @Override
    public void onReceive(Context ctx, Intent intent) {
        long id = intent.getLongExtra(EXTRA_ID, -1);
        for (EventStore.Ev ev : EventStore.load(ctx)) {
            if (ev.id == id) {
                notifyEvent(ctx, ev);
                break;
            }
        }
        Scheduler.scheduleAll(ctx);
    }

    private void notifyEvent(Context ctx, EventStore.Ev ev) {
        NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(new NotificationChannel(
                    CHANNEL, "Nhắc sự kiện âm lịch", NotificationManager.IMPORTANCE_HIGH));
        }
        String when = "ngày " + ev.day + " tháng " + ev.month + " âm lịch";
        String text = ev.before <= 0
                ? "Hôm nay: " + when
                : "Còn " + ev.before + " ngày nữa: " + when;

        Intent open = new Intent(ctx, MainActivity.class);
        PendingIntent pi = PendingIntent.getActivity(ctx, (int) ev.id, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Notification.Builder b = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(ctx, CHANNEL)
                : new Notification.Builder(ctx);
        b.setSmallIcon(android.R.drawable.ic_popup_reminder)
                .setContentTitle(ev.title.isEmpty() ? "Sự kiện" : ev.title)
                .setContentText(text)
                .setAutoCancel(true)
                .setContentIntent(pi);
        nm.notify((int) ev.id, b.build());
    }
}
