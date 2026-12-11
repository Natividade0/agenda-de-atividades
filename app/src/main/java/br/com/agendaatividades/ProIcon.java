package br.com.agendaatividades;
import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.view.View;

final class ProIcon extends Drawable {
 final String type; final Paint p=new Paint(3); final int color; final int size;
 ProIcon(String type,int color,int size){this.type=type;this.color=color;this.size=size;}
 public int getIntrinsicWidth(){return size;} public int getIntrinsicHeight(){return size;}
 public void setAlpha(int a){p.setAlpha(a);} public void setColorFilter(ColorFilter f){p.setColorFilter(f);} public int getOpacity(){return PixelFormat.TRANSLUCENT;}
 void line(Canvas c,float... a){Path q=new Path();q.moveTo(a[0],a[1]);for(int i=2;i<a.length;i+=2)q.lineTo(a[i],a[i+1]);c.drawPath(q,p);}
 void rect(Canvas c,float a,float b,float d,float e){c.drawRoundRect(a,b,d,e,2,2,p);}
 public void draw(Canvas c){Rect b=getBounds();c.save();c.translate(b.left,b.top);c.scale(b.width()/24f,b.height()/24f);p.setColor(color);p.setStrokeWidth(1.7f);p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
 switch(type){
 case "home": line(c,3,10,12,3,21,10);line(c,5,9,5,21,10,21,10,15,14,15,14,21,19,21,19,9);break;
 case "calendar":rect(c,3,5,21,21);line(c,3,10,21,10);line(c,7,3,7,7);line(c,17,3,17,7);for(int x:new int[]{7,12,17})for(int y:new int[]{14,18})c.drawCircle(x,y,.55f,p);break;
 case "search":c.drawCircle(10,10,6,p);line(c,14.5f,14.5f,21,21);break;
 case "chart":line(c,4,3,4,21,21,21);rect(c,7,12,10,18);rect(c,13,6,16,18);line(c,19,10,19,18);break;
 case "settings":c.drawCircle(12,12,7,p);c.drawCircle(12,12,2.5f,p);for(int i=0;i<8;i++){double a=i*Math.PI/4;line(c,12+(float)Math.cos(a)*7,12+(float)Math.sin(a)*7,12+(float)Math.cos(a)*10,12+(float)Math.sin(a)*10);}break;
 case "bell":line(c,5,18,19,18,17,15,17,9);c.drawArc(7,3,17,15,180,180,false,p);line(c,7,9,7,15,5,18);c.drawArc(10,17,14,22,0,180,false,p);break;
 case "clock":c.drawCircle(12,12,9,p);line(c,12,6,12,12,16,14);break;
 case "activity":line(c,2,12,7,12,10,5,14,19,17,12,22,12);break;
 case "check":c.drawCircle(12,12,9,p);line(c,7,12,10,15,17,8);break;
 case "alert":c.drawCircle(12,12,9,p);line(c,12,6,12,13);c.drawCircle(12,17,.6f,p);break;
 case "plus":line(c,12,5,12,19);line(c,5,12,19,12);break;
 case "right":line(c,9,5,16,12,9,19);break;
 case "left":line(c,15,5,8,12,15,19);break;
 case "file":line(c,6,3,14,3,19,8,19,21,6,21,6,3);line(c,14,3,14,8,19,8);line(c,9,12,16,12);line(c,9,16,16,16);break;
 case "building":rect(c,5,3,19,21);for(int x:new int[]{9,15})for(int y:new int[]{7,11,15})line(c,x,y,x+1,y);line(c,10,21,10,18,14,18,14,21);break;
 case "moon":c.drawArc(3,3,21,21,40,285,false,p);c.drawArc(11,1,25,17,95,150,false,p);break;
 case "sun":c.drawCircle(12,12,4,p);for(int i=0;i<8;i++){double a=i*Math.PI/4;line(c,12+(float)Math.cos(a)*7,12+(float)Math.sin(a)*7,12+(float)Math.cos(a)*10,12+(float)Math.sin(a)*10);}break;
 case "eye":Path eye=new Path();eye.moveTo(2,12);eye.quadTo(12,-1,22,12);eye.quadTo(12,25,2,12);c.drawPath(eye,p);c.drawCircle(12,12,3,p);break;
 case "user":c.drawCircle(12,7,4,p);c.drawArc(4,12,20,26,180,180,false,p);break;
 case "lock":rect(c,5,10,19,21);c.drawArc(8,2,16,14,180,180,false,p);line(c,8,8,8,10);line(c,16,8,16,10);line(c,12,14,12,17);break;
 case "more":for(int x:new int[]{5,12,19})c.drawCircle(x,12,1,p);break;
 case "backup":c.drawArc(3,3,21,21,35,290,false,p);line(c,3,4,3,10,9,10);line(c,12,7,12,12,16,14);break;
 default:rect(c,5,4,19,20);line(c,8,9,16,9);line(c,8,13,16,13);line(c,8,17,13,17);
 }c.restore();}
 static final class Ring extends View {
  final Paint p=new Paint(3);final float progress;final int color,track,ink; final String label;
  Ring(Context c,float progress,int color,int track,int ink,String label){super(c);this.progress=progress;this.color=color;this.track=track;this.ink=ink;this.label=label;setContentDescription("Taxa de conclusão "+label);}
  protected void onDraw(Canvas c){float w=getWidth(),h=getHeight(),r=Math.min(w,h)*.39f;p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(5,r*.19f));p.setStrokeCap(Paint.Cap.ROUND);p.setColor(track);RectF b=new RectF(w/2-r,h/2-r,w/2+r,h/2+r);c.drawArc(b,0,360,false,p);if(progress>0){p.setColor(color);c.drawArc(b,-90,360*progress,false,p);}p.setStyle(Paint.Style.FILL);p.setColor(ink);p.setTypeface(Typeface.create("sans-serif-medium",0));p.setTextAlign(Paint.Align.CENTER);p.setTextSize(r*.53f);c.drawText(label,w/2,h/2-(p.ascent()+p.descent())/2,p);}
 }
}
