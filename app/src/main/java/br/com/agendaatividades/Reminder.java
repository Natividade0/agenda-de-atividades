package br.com.agendaatividades;
import android.app.*;
import android.content.*;
import android.os.Build;
import java.time.*;
import java.util.*;
public class Reminder extends BroadcastReceiver {
 static PendingIntent pending(Context c){return PendingIntent.getBroadcast(c,37,new Intent(c,Reminder.class),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);}
 static void schedule(Context c){Store s=new Store(c);AlarmManager a=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);a.cancel(pending(c));if(s.config("notificar","0").equals("1")){ZonedDateTime now=ZonedDateTime.now(Store.ZONE);LocalTime at=LocalTime.parse(s.config("hora","08:00"));ZonedDateTime next=now.toLocalDate().atTime(at).atZone(Store.ZONE);if(!next.isAfter(now))next=next.plusDays(1);a.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,next.toInstant().toEpochMilli(),pending(c));}s.close();}
 @Override public void onReceive(Context c,Intent i){Store s=new Store(c);try{if(Intent.ACTION_BOOT_COMPLETED.equals(i.getAction()))return;if(!s.config("notificar","0").equals("1"))return;if(Build.VERSION.SDK_INT>=33&&c.checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=android.content.pm.PackageManager.PERMISSION_GRANTED)return;String day=Store.hoje();if(s.config("ultimo","").equals(day))return;int daily=0,late=0;for(Store.T t:s.listar(0,"",day,-1,""))if(t.status!=2){if(t.dia.equals(day))daily++;else late++;}NotificationManager n=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);n.createNotificationChannel(new NotificationChannel("agenda","Lembretes de atividades",NotificationManager.IMPORTANCE_DEFAULT));PendingIntent open=PendingIntent.getActivity(c,0,new Intent(c,MainActivity.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);if(daily>0)notify(n,c,open,101,"Agenda de hoje",daily);if(late>0)notify(n,c,open,102,"Atividades em atraso",late);s.configSet("ultimo",day);}finally{s.close();schedule(c);}}
 void notify(NotificationManager n,Context c,PendingIntent p,int id,String title,int count){n.notify(id,new Notification.Builder(c,"agenda").setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle(title).setContentText(count+" atividade(s) para verificar.").setContentIntent(p).setAutoCancel(true).setVisibility(Notification.VISIBILITY_PRIVATE).build());}
}
