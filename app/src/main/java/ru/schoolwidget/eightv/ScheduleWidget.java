package ru.schoolwidget.eightv;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.widget.RemoteViews;
import android.content.ComponentName;
import java.util.Calendar;
import java.util.Locale;

public class ScheduleWidget extends AppWidgetProvider {
    static class Lesson {
        String name, start, end;
        int sh, sm, eh, em;
        Lesson(String n, String s, String e) {
            name=n; start=s; end=e;
            String[] a=s.split(":"), b=e.split(":");
            sh=Integer.parseInt(a[0]); sm=Integer.parseInt(a[1]);
            eh=Integer.parseInt(b[0]); em=Integer.parseInt(b[1]);
        }
        int startMin(){return sh*60+sm;}
        int endMin(){return eh*60+em;}
    }
    static final String[][] NAMES = {
        {"Алгебра","Биология","Русский язык","Литература","Решение задач по математике","История","Разговор о важном"},
        {"Физкультура","Физика","ОБЗР","История","Геометрия","Английский язык"},
        {"—","Информатика","Семьеведение","Музыка","Труд (технология)","Химия","Алгебра"},
        {"Геометрия","История","Биология","География","Русский язык","Английский язык","Практикум по русскому"},
        {"—","Физкультура","Вероятность и статистика","Физика","Литература","Химия","Россия — мои горизонты"},
        {"Алгебра","Английский язык","Русский язык","Физкультура","География","—"}
    };
    static final String[][] NORMAL = {
        {"08:00-08:40","08:50-09:30","09:45-10:25","10:40-11:20","11:35-12:15","12:25-13:05","13:15-13:55"},
        {"08:40-09:20","09:30-10:10","10:25-11:05","11:20-12:00","12:10-12:50","13:00-13:40"},
        {"08:00-08:40","08:50-09:30","09:45-10:25","10:40-11:20","11:35-12:15","12:25-13:05","13:15-13:55"},
        {"08:00-08:40","08:50-09:30","09:45-10:25","10:40-11:20","11:35-12:15","12:25-13:05","13:15-13:55"},
        {"08:00-08:40","08:50-09:30","09:45-10:25","10:40-11:20","11:35-12:15","12:25-13:05","13:15-13:55"},
        {"08:00-08:40","08:50-09:30","09:40-10:20","10:30-11:10","11:20-12:00","12:10-12:50"}
    };
    static String dayName(int d) {
        String[] x={"","ВОСКРЕСЕНЬЕ","ПОНЕДЕЛЬНИК","ВТОРНИК","СРЕДА","ЧЕТВЕРГ","ПЯТНИЦА","СУББОТА"};
        return x[d];
    }
    static void update(Context c, AppWidgetManager mgr, int id) {
        Calendar now=Calendar.getInstance();
        int dow=now.get(Calendar.DAY_OF_WEEK), todayMin=now.get(Calendar.HOUR_OF_DAY)*60+now.get(Calendar.MINUTE);
        int idx=dow-2; // Monday=0
        RemoteViews v=new RemoteViews(c.getPackageName(), R.layout.widget);
        if(idx<0 || idx>5) {
            v.setTextViewText(R.id.day,"ЗАВТРА · 8В");
            v.setTextViewText(R.id.subject,"Выходной");
            v.setTextViewText(R.id.time,"Отдыхай!");
            v.setTextViewText(R.id.countdown,"Уроков сегодня нет");
            v.setTextViewText(R.id.next1,"");
            v.setTextViewText(R.id.next2,"");
            v.setTextViewText(R.id.next3,"");
            mgr.updateAppWidget(id,v); return;
        }
        String[][] times=NORMAL;
        int count=NAMES[idx].length;
        int selected=-1;
        for(int i=0;i<Math.min(count,times[idx].length);i++){
            String[] p=times[idx][i].split("-");
            Lesson l=new Lesson(NAMES[idx][i],p[0],p[1]);
            if(todayMin < l.endMin()){ selected=i; break; }
        }
        if(selected<0){
            v.setTextViewText(R.id.day,"СЕГОДНЯ · 8В");
            v.setTextViewText(R.id.subject,"Уроки закончились");
            v.setTextViewText(R.id.time,"До завтра");
            v.setTextViewText(R.id.countdown,"Хорошего дня!");
            v.setTextViewText(R.id.next1,"");
            v.setTextViewText(R.id.next2,"");
            v.setTextViewText(R.id.next3,"");
        } else {
            String[] p=times[idx][selected].split("-");
            Lesson l=new Lesson(NAMES[idx][selected],p[0],p[1]);
            v.setTextViewText(R.id.day,dayName(dow)+" · 8В");
            v.setTextViewText(R.id.subject,l.name);
            v.setTextViewText(R.id.time,l.start+" – "+l.end);
            int diff=l.startMin()-todayMin;
            String status = todayMin>=l.startMin() ? "Сейчас идёт урок" :
                (diff<60 ? "Через "+diff+" мин" : "Начало через "+(diff/60)+" ч "+(diff%60)+" мин");
            v.setTextViewText(R.id.countdown,status);
            String[] ids={"next1","next2","next3"};
            for(int j=0;j<3;j++){
                int k=selected+j+1;
                String val="";
                if(k<count && k<times[idx].length) val=(k+1)+" · "+NAMES[idx][k];
                v.setTextViewText(j==0?R.id.next1:j==1?R.id.next2:R.id.next3,val);
            }
        }
        mgr.updateAppWidget(id,v);
    }
    @Override public void onUpdate(Context c, AppWidgetManager mgr, int[] ids) {
        for(int id:ids) update(c,mgr,id);
    }
    @Override public void onReceive(Context c, android.content.Intent i) {
        super.onReceive(c,i);
        if(IntentActions.isTick(i.getAction())) {
            AppWidgetManager m=AppWidgetManager.getInstance(c);
            int[] ids=m.getAppWidgetIds(new ComponentName(c,ScheduleWidget.class));
            for(int id:ids) update(c,m,id);
        }
    }
    static class IntentActions {
        static boolean isTick(String a) {
            return "android.intent.action.TIME_TICK".equals(a) ||
                   "android.intent.action.TIME_CHANGED".equals(a) ||
                   "android.intent.action.DATE_CHANGED".equals(a) ||
                   "android.intent.action.BOOT_COMPLETED".equals(a);
        }
    }
}
