package br.com.agendaatividades;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

final class AgendaCalendar {
 private AgendaCalendar(){}
 static LocalDate weekStart(LocalDate selected){return selected.minusDays(selected.getDayOfWeek().getValue()%7);}
 static List<LocalDate> week(LocalDate selected){List<LocalDate> days=new ArrayList<>(7);LocalDate start=weekStart(selected);for(int i=0;i<7;i++)days.add(start.plusDays(i));return days;}
 static List<LocalDate> month(YearMonth month){int first=month.atDay(1).getDayOfWeek().getValue()%7;int count=month.lengthOfMonth();int size=((first+count+6)/7)*7;List<LocalDate> days=new ArrayList<>(size);for(int i=0;i<size;i++){int day=i-first+1;days.add(day>=1&&day<=count?month.atDay(day):null);}return days;}
}
