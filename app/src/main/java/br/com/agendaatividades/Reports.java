package br.com.agendaatividades;
import android.app.Activity;
import android.graphics.*;
import android.graphics.pdf.PdfDocument;
import android.os.*;
import android.print.*;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

final class Reports {
 static final int W=595,H=842,M=42,BRAND=0xff003641,GREEN=0xff006b61,INK=0xff18353a;
 static final DateTimeFormatter DATE=DateTimeFormatter.ofPattern("dd/MM/yyyy");
 static String date(String s){return LocalDate.parse(s).format(DATE);}
 static byte[] make(List<Store.T> list,String pa,String from,String to){
   PdfDocument d=new PdfDocument();
   try(ByteArrayOutputStream out=new ByteArrayOutputStream()){
      Writer w=new Writer(d);
      w.start();w.line("RELATÓRIO DE ATIVIDADES",20,BRAND,true);w.lines("PA: "+pa,11,INK,false);w.line("Período: "+date(from)+" a "+date(to),11,INK,false);w.space(15);
      String last="";
      for(Store.T t:list){
        if(!last.equals(t.nome)){last=t.nome;w.ensure(85);w.line(last,14,GREEN,true);w.space(5);}
        List<String> desc=w.wrap(t.descricao,11,false);
        List<String> obs=t.obs.isEmpty()?Collections.emptyList():w.wrap("Observações: "+t.obs,10,false);
        int height=24+desc.size()*15+obs.size()*14+10;
        w.ensure(Math.min(height,H-2*M-40));
        w.line(date(t.dia)+"  •  "+Store.STATUS[t.status],10,GREEN,true);
        for(String x:desc)w.line(x,11,INK,false);
        for(String x:obs)w.line(x,10,INK,false);
        w.space(5);w.rule();w.space(8);
      }
      if(list.isEmpty())w.line("Nenhuma atividade no período.",11,INK,false);
      int[] totals=Store.totais(list);w.ensure(145);w.space(12);w.line("Totais",15,GREEN,true);w.line("Total de atividades: "+list.size(),12,INK,true);
      for(int i=0;i<4;i++)w.line(Store.STATUS[i]+": "+totals[i],11,INK,false);
      w.ensure(65);w.space(32);w.line("_______________________________________",11,INK,false);w.line("Assinatura / conferência",10,INK,false);
      w.finish();d.writeTo(out);return out.toByteArray();
   }catch(IOException e){throw new IllegalArgumentException("Falha ao gerar PDF.");}finally{d.close();}
 }
 static final class Writer{
   final PdfDocument d;PdfDocument.Page page;Canvas c;Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);int number=0;float y;
   Writer(PdfDocument doc){d=doc;}
   void start(){page=d.startPage(new PdfDocument.PageInfo.Builder(W,H,++number).create());c=page.getCanvas();c.drawColor(Color.WHITE);p.setColor(GREEN);c.drawRect(M,24,W-M,28,p);y=M;}
   void finish(){if(page==null)return;set(9,INK,false);c.drawText("Página "+number,W-M-55,H-22,p);d.finishPage(page);page=null;}
   void ensure(float n){if(y+n>H-M-15){finish();start();}}
   void set(int size,int color,boolean bold){p.setColor(color);p.setTextSize(size);p.setTypeface(Typeface.create("sans-serif",bold?Typeface.BOLD:Typeface.NORMAL));}
   List<String> wrap(String s,int size,boolean bold){set(size,INK,bold);List<String> out=new ArrayList<>();for(String paragraph:s.split("\\n",-1)){String remain=paragraph;while(!remain.isEmpty()){int n=p.breakText(remain,true,W-2*M,null);if(n<=0)n=1;if(n<remain.length()){int space=remain.lastIndexOf(' ',n-1);if(space>0)n=space;}out.add(remain.substring(0,n));remain=remain.substring(n).trim();}if(paragraph.isEmpty())out.add("");}return out;}
   void line(String s,int size,int color,boolean bold){ensure(size+5);set(size,color,bold);y+=size;c.drawText(s,M,y,p);y+=5;}
   void lines(String s,int size,int color,boolean bold){for(String l:wrap(s,size,bold))line(l,size,color,bold);}
   void space(int n){y+=n;}
   void rule(){ensure(1);p.setColor(0xffd9e5e3);c.drawLine(M,y,W-M,y,p);}
 }
 static void print(Activity a,byte[] pdf){
   PrintManager manager=(PrintManager)a.getSystemService(Activity.PRINT_SERVICE);
   manager.print("Relatório de atividades",new PrintDocumentAdapter(){
      @Override public void onLayout(PrintAttributes old,PrintAttributes next,CancellationSignal cancel,LayoutResultCallback cb,Bundle extras){if(cancel.isCanceled()){cb.onLayoutCancelled();return;}cb.onLayoutFinished(new PrintDocumentInfo.Builder("relatorio-atividades.pdf").setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT).build(),!next.equals(old));}
      @Override public void onWrite(PageRange[] pages,ParcelFileDescriptor dest,CancellationSignal cancel,WriteResultCallback cb){if(cancel.isCanceled()){cb.onWriteCancelled();return;}try(FileOutputStream out=new FileOutputStream(dest.getFileDescriptor())){out.write(pdf);out.flush();if(cancel.isCanceled())cb.onWriteCancelled();else cb.onWriteFinished(new PageRange[]{PageRange.ALL_PAGES});}catch(IOException e){cb.onWriteFailed("Falha ao preparar o relatório.");}}
   },new PrintAttributes.Builder().setMediaSize(PrintAttributes.MediaSize.ISO_A4).setColorMode(PrintAttributes.COLOR_MODE_COLOR).build());
 }
}
