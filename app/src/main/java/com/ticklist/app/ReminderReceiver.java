package com.ticklist.app;
import android.app.*;import android.content.*;import android.os.Build;
public class ReminderReceiver extends BroadcastReceiver {
 @Override public void onReceive(Context c,Intent i){String name=i.getStringExtra("name");if(name==null)name="Your checklist";NotificationManager nm=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);if(Build.VERSION.SDK_INT>=26)nm.createNotificationChannel(new NotificationChannel("ticklist_reminders","TickList reminders",NotificationManager.IMPORTANCE_DEFAULT));Notification.Builder b=Build.VERSION.SDK_INT>=26?new Notification.Builder(c,"ticklist_reminders"):new Notification.Builder(c);b.setSmallIcon(android.R.drawable.ic_popup_reminder).setContentTitle("TickList reminder").setContentText("Don't forget: "+name).setAutoCancel(true);nm.notify(i.getStringExtra("id")==null?1:i.getStringExtra("id").hashCode(),b.build());}
}
