package br.com.agendaatividades;
import android.app.Activity;
import android.app.Instrumentation;
import android.os.Bundle;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import java.time.LocalDate;
import java.util.*;
import java.nio.charset.StandardCharsets;

public class AgendaTests extends Instrumentation {
 int assertions=0;
 void check(boolean ok,String message){if(!ok)throw new AssertionError(message);assertions++;}
 @Override public void onCreate(Bundle args){super.onCreate(args);start();}
 @Override public void onStart(){
 Bundle result=new Bundle();Context c=getTargetContext();String filename="agenda-instrumentation-"+UUID.randomUUID()+".db";
 Store s=new Store(c,filename);
 try{
 for(int y=2024;y<=2030;y++)for(int m=1;m<=12;m++){java.time.YearMonth ym=java.time.YearMonth.of(y,m);List<LocalDate> grid=AgendaCalendar.month(ym);check(grid.size()%7==0&&grid.size()>=28&&grid.size()<=42,"Grade mensal completa");check(grid.indexOf(ym.atDay(1))==ym.atDay(1).getDayOfWeek().getValue()%7,"Primeiro dia na coluna certa");check(grid.stream().filter(Objects::nonNull).count()==ym.lengthOfMonth(),"Todos os dias do mês");for(int d=1;d<=ym.lengthOfMonth();d++)check(grid.contains(ym.atDay(d)),"Dia presente");}
 List<LocalDate> leap=AgendaCalendar.month(java.time.YearMonth.of(2024,2));check(leap.contains(LocalDate.of(2024,2,29)),"Fevereiro bissexto");List<LocalDate> week=AgendaCalendar.week(LocalDate.of(2027,1,1));check(week.size()==7&&week.get(0).equals(LocalDate.of(2026,12,27))&&week.get(6).equals(LocalDate.of(2027,1,2)),"Semana atravessa virada do ano");
 check(s.pas().size()==8,"Oito PAs");for(int i=0;i<8;i++)check(s.pas().get(i).nome.equals(Store.PAS[i]),"PA inicial "+i);
 check(!s.conta(),"Sem conta padrão");s.senha("teste","SenhaDeTeste!123",true);check(s.autentica("teste","SenhaDeTeste!123"),"Login válido");check(!s.autentica("teste","errada"),"Login inválido");
 String today=Store.hoje(),yesterday=LocalDate.parse(today).minusDays(1).toString(),tomorrow=LocalDate.parse(today).plusDays(1).toString();
 s.salvar(null,1,"Conferência","Detalhes",today,0);s.salvar(null,2,"Antiga","Observação",yesterday,0);s.salvar(null,3,"Visita","",tomorrow,0);
 check(s.listar(0,"","",-1,"").size()==3,"Todos os PAs");check(s.listar(1,"","",-1,"").size()==1,"Filtro PA");
 Store.T late=s.listar(2,"","",-1,"").get(0);check(late.status==3&&late.atraso==1,"Atraso automático");
 s.salvar(late,2,late.descricao,late.obs,late.dia,1);late=s.listar(2,"","",-1,"").get(0);check(late.status==1&&late.atraso==1,"Histórico de atraso");
 s.salvar(late,2,late.descricao,late.obs,tomorrow,1);late=s.listar(2,"","",-1,"").get(0);check(late.original.equals(yesterday)&&late.dia.equals(tomorrow),"Reagendamento");check(s.historico(late.id).stream().anyMatch(x->x.contains("Reagendamento")),"Auditoria");
 Store.T one=s.listar(1,"","",-1,"").get(0);s.salvar(one,1,one.descricao,one.obs,today,2);one=s.listar(1,"","",-1,"").get(0);check(one.status==2&&one.conclusao!=null,"Conclusão com hora");
 check(s.listar(0,"","",-1,"observação").size()==1,"Busca observações");check(s.listar(0,"","",-1,"Guariba").size()==1,"Busca PA");
 int[] totals=Store.totais(s.listar(0,"","",-1,""));check(totals[0]==1&&totals[1]==1&&totals[2]==1&&totals[3]==0,"Totais sem duplicação");
 for(int pa:new int[]{0,1})for(String end:new String[]{today,tomorrow}){byte[] pdf=Reports.make(s.listar(pa,today,end,-1,""),pa==0?"Todos os PAs":"Matriz",today,end);check(pdf.length>1000&&new String(pdf,0,5,StandardCharsets.US_ASCII).equals("%PDF-"),"PDF real "+pa+" "+end);}
 s.salvar(null,2,one.descricao,one.obs,tomorrow,0);check(s.listar(2,"","",-1,"").size()==2,"Duplicação independente");check(s.listar(1,"","",-1,"").get(0).status==2,"Original preservado");
 s.salvarPa(2,"Guariba",false);check(s.listar(2,"","",-1,"").size()==2,"PA desativado preserva dados");boolean denied=false;try{s.salvar(null,2,"Bloqueada","",today,0);}catch(IllegalArgumentException e){denied=true;}check(denied,"PA desativado bloqueia criação");s.salvarPa(2,"Guariba",true);
 s.configSet("tema","escuro");s.close();s=new Store(c,filename);check(s.config("tema","claro").equals("escuro"),"Tema persistente");check(s.listar(0,"","",-1,"").size()==4,"Dados persistentes");
 byte[] backup=Backup.exportData(s,"BackupSeguro!123");check(backup.length>50,"Backup produzido");Store.T deleted=s.listar(1,"","",-1,"").get(0);s.excluir(deleted);check(s.listar(0,"","",-1,"").size()==3,"Exclusão");
 boolean wrong=false;try{Backup.restoreData(s,backup,"SenhaErrada!123");}catch(Exception e){wrong=true;}check(wrong&&s.listar(0,"","",-1,"").size()==3,"Senha errada preserva dados");
 byte[] corrupt=backup.clone();corrupt[corrupt.length-1]^=1;boolean broken=false;try{Backup.restoreData(s,corrupt,"BackupSeguro!123");}catch(Exception e){broken=true;}check(broken&&s.listar(0,"","",-1,"").size()==3,"Integridade autenticada");
 Backup.restoreData(s,backup,"BackupSeguro!123");check(s.listar(0,"","",-1,"").size()==4,"Restauração");check(s.autentica("teste","SenhaDeTeste!123"),"Conta preservada");
 s.senha("teste","NovaSenhaTeste!123",false);check(s.autentica("teste","NovaSenhaTeste!123")&&!s.autentica("teste","SenhaDeTeste!123"),"Troca de senha");
 Bitmap logo=BitmapFactory.decodeResource(c.getResources(),R.drawable.brand_logo);Bitmap symbol=BitmapFactory.decodeResource(c.getResources(),R.drawable.brand_symbol);check(logo!=null&&logo.getWidth()>=500,"Logo decodificável");check(symbol!=null&&symbol.getWidth()>=256,"Símbolo decodificável");
 result.putString("stream","\nAGENDA_TESTS_OK: "+assertions+" verificações\n");finish(Activity.RESULT_OK,result);
 }catch(Throwable e){result.putString("stream","\nAGENDA_TESTS_FAILED: "+android.util.Log.getStackTraceString(e));finish(Activity.RESULT_CANCELED,result);}finally{s.close();c.deleteDatabase(filename);}
 }
}
