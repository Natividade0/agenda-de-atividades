package br.com.agendaatividades;
import android.content.*;
import android.database.Cursor;
import android.database.sqlite.*;
import java.util.*;
import java.time.*;
import java.security.*;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import android.util.Base64;

final class Store extends SQLiteOpenHelper {
 static final ZoneId ZONE=ZoneId.of("America/Sao_Paulo");
 static final String[] PAS={"Matriz","Guariba","Jaboticabal","Pradópolis","Dumont","Taquaritinga","Matão","Lençóis Paulista"};
 static final String[] STATUS={"Pendente","Em andamento","Concluída","Atrasada"};
 Store(Context c){this(c,"agenda.db");}
 Store(Context c,String name){super(c,name,null,1);}
 public void onConfigure(SQLiteDatabase d){d.setForeignKeyConstraintsEnabled(true);}
 public void onCreate(SQLiteDatabase d){
 d.execSQL("CREATE TABLE conta(id INTEGER PRIMARY KEY CHECK(id=1), usuario TEXT NOT NULL, salt TEXT NOT NULL, hash TEXT NOT NULL)");
 d.execSQL("CREATE TABLE pa(id INTEGER PRIMARY KEY, nome TEXT NOT NULL UNIQUE COLLATE NOCASE, ativo INTEGER NOT NULL DEFAULT 1)");
 d.execSQL("CREATE TABLE tarefa(id INTEGER PRIMARY KEY, pa INTEGER NOT NULL REFERENCES pa(id), descricao TEXT NOT NULL, obs TEXT NOT NULL, dia TEXT NOT NULL, original TEXT NOT NULL, status INTEGER NOT NULL DEFAULT 0, atraso INTEGER NOT NULL DEFAULT 0, excecao INTEGER NOT NULL DEFAULT 0, conclusao TEXT, excluida INTEGER NOT NULL DEFAULT 0)");
 d.execSQL("CREATE INDEX tarefa_dia ON tarefa(dia,pa)");
 d.execSQL("CREATE TABLE historico(id INTEGER PRIMARY KEY, tarefa INTEGER REFERENCES tarefa(id), evento TEXT NOT NULL, momento TEXT NOT NULL)");
 d.execSQL("CREATE TABLE config(chave TEXT PRIMARY KEY, valor TEXT NOT NULL)");
 for(String p:PAS)d.execSQL("INSERT INTO pa(nome) VALUES(?)",new Object[]{p});
 }
 public void onUpgrade(SQLiteDatabase d,int a,int b){throw new IllegalStateException("Migração necessária");}
 static String hoje(){return LocalDate.now(ZONE).toString();}
 static String agora(){return ZonedDateTime.now(ZONE).toString();}
 String config(String k,String def){try(Cursor c=getReadableDatabase().rawQuery("SELECT valor FROM config WHERE chave=?",new String[]{k})){return c.moveToFirst()?c.getString(0):def;}}
 void configSet(String k,String v){getWritableDatabase().execSQL("INSERT OR REPLACE INTO config VALUES(?,?)",new Object[]{k,v});}
 boolean conta(){try(Cursor c=getReadableDatabase().rawQuery("SELECT id FROM conta",null)){return c.moveToFirst();}}
 String usuario(){try(Cursor c=getReadableDatabase().rawQuery("SELECT usuario FROM conta",null)){return c.moveToFirst()?c.getString(0):"";}}
 static byte[] hash(char[] pass,byte[] salt){PBEKeySpec s=new PBEKeySpec(pass,salt,600000,256);try{return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(s).getEncoded();}catch(Exception e){throw new IllegalStateException(e);}finally{s.clearPassword();}}
 void senha(String u,String p,boolean nova){if(u.trim().isEmpty()||p.length()<12||p.length()>256)throw new IllegalArgumentException("Informe usuário e senha de 12 a 256 caracteres.");byte[] salt=new byte[16];new SecureRandom().nextBytes(salt);Object[] v={u.trim(),Base64.encodeToString(salt,2),Base64.encodeToString(hash(p.toCharArray(),salt),2)};getWritableDatabase().execSQL(nova?"INSERT INTO conta(id,usuario,salt,hash) VALUES(1,?,?,?)":"UPDATE conta SET usuario=?,salt=?,hash=? WHERE id=1",v);}
 boolean autentica(String u,String p){if(p.length()>256)return false;try(Cursor c=getReadableDatabase().rawQuery("SELECT usuario,salt,hash FROM conta WHERE id=1",null)){if(!c.moveToFirst())return false;boolean same=MessageDigest.isEqual(hash(p.toCharArray(),Base64.decode(c.getString(1),2)),Base64.decode(c.getString(2),2));return same&&u.equals(c.getString(0));}}
 static final class Pa {int id;String nome;boolean ativo; Pa(int i,String n,boolean a){id=i;nome=n;ativo=a;}public String toString(){return nome+(ativo?"":" (desativado)");}}
 ArrayList<Pa> pas(){ArrayList<Pa> l=new ArrayList<>();try(Cursor c=getReadableDatabase().rawQuery("SELECT id,nome,ativo FROM pa ORDER BY id",null)){while(c.moveToNext())l.add(new Pa(c.getInt(0),c.getString(1),c.getInt(2)!=0));}return l;}
 void salvarPa(int id,String nome,boolean ativo){nome=nome.trim();if(nome.isEmpty()||nome.length()>100)throw new IllegalArgumentException("Nome inválido.");if(id==0)getWritableDatabase().execSQL("INSERT INTO pa(nome) VALUES(?)",new Object[]{nome});else getWritableDatabase().execSQL("UPDATE pa SET nome=?,ativo=? WHERE id=?",new Object[]{nome,ativo?1:0,id});}
 static final class T {int id,pa,status,atraso,excecao;String nome,descricao,obs,dia,original,conclusao;}
 static T read(Cursor c){T t=new T();t.id=c.getInt(0);t.pa=c.getInt(1);t.nome=c.getString(2);t.descricao=c.getString(3);t.obs=c.getString(4);t.dia=c.getString(5);t.original=c.getString(6);t.status=c.getInt(7);t.atraso=c.getInt(8);t.excecao=c.getInt(9);t.conclusao=c.getString(10);return t;}
 static final String SELECT="SELECT t.id,t.pa,p.nome,t.descricao,t.obs,t.dia,t.original,t.status,t.atraso,t.excecao,t.conclusao FROM tarefa t JOIN pa p ON p.id=t.pa WHERE t.excluida=0";
 void log(SQLiteDatabase d,int id,String event){d.execSQL("INSERT INTO historico(tarefa,evento,momento) VALUES(?,?,?)",new Object[]{id,event,agora()});}
 void refresh(){SQLiteDatabase d=getWritableDatabase();d.beginTransaction();try{try(Cursor c=d.rawQuery("SELECT id FROM tarefa WHERE excluida=0 AND dia<? AND status IN (0,1) AND excecao=0",new String[]{hoje()})){while(c.moveToNext())log(d,c.getInt(0),"Atraso automático");}d.execSQL("UPDATE tarefa SET status=3,atraso=1 WHERE excluida=0 AND dia<? AND status IN (0,1) AND excecao=0",new Object[]{hoje()});d.setTransactionSuccessful();}finally{d.endTransaction();}}
 ArrayList<T> listar(int pa,String inicio,String fim,int status,String termo){refresh();ArrayList<T> l=new ArrayList<>();String q=SELECT;ArrayList<String>a=new ArrayList<>();if(pa>0){q+=" AND t.pa=?";a.add(""+pa);}if(!inicio.isEmpty()){q+=" AND t.dia>=?";a.add(inicio);}if(!fim.isEmpty()){q+=" AND t.dia<=?";a.add(fim);}if(status>=0){q+=" AND t.status=?";a.add(""+status);}try(Cursor c=getReadableDatabase().rawQuery(q+" ORDER BY p.nome,t.dia,t.id",a.toArray(new String[0]))){while(c.moveToNext()){T t=read(c);if((t.descricao+" "+t.obs+" "+t.nome).toLowerCase(Locale.ROOT).contains(termo.toLowerCase(Locale.ROOT)))l.add(t);}}return l;}
 ArrayList<String> historico(int id){ArrayList<String> l=new ArrayList<>();try(Cursor c=getReadableDatabase().rawQuery("SELECT evento,momento FROM historico WHERE tarefa=? ORDER BY id DESC",new String[]{""+id})){while(c.moveToNext())l.add(c.getString(0)+" — "+c.getString(1).substring(0,16).replace('T',' '));}return l;}
 void salvar(T old,int pa,String desc,String obs,String dia,int status){desc=desc.trim();if(desc.isEmpty()||desc.length()>300||obs.length()>2000)throw new IllegalArgumentException("Descrição obrigatória (até 300 caracteres); observações até 2000.");LocalDate.parse(dia);if(status<0||status>3)throw new IllegalArgumentException("Status inválido");SQLiteDatabase d=getWritableDatabase();d.beginTransaction();try{
 try(Cursor c=d.rawQuery("SELECT ativo FROM pa WHERE id=?",new String[]{""+pa})){if(!c.moveToFirst()||(c.getInt(0)==0&&(old==null||old.pa!=pa)))throw new IllegalArgumentException("Selecione um PA ativo.");}
 ContentValues v=new ContentValues();v.put("pa",pa);v.put("descricao",desc);v.put("obs",obs);v.put("dia",dia);
 if(old==null){v.put("original",dia);v.put("status",0);int id=(int)d.insertOrThrow("tarefa",null,v);log(d,id,"Criação");}
 else{boolean moved=!dia.equals(old.dia);if(moved){log(d,old.id,"Reagendamento: "+old.dia+" → "+dia);if(status==3&&dia.compareTo(hoje())>=0)status=0;}boolean overdue=dia.compareTo(hoje())<0;int override=status==1&&overdue&&(old.status!=1||old.excecao==1)?1:0;v.put("status",status);v.put("atraso",old.atraso==1||status==3||(overdue&&status!=2)?1:0);v.put("excecao",override);if(status==2)v.put("conclusao",old.status==2?old.conclusao:agora());else v.putNull("conclusao");if(old.status!=status)log(d,old.id,"Status: "+STATUS[old.status]+" → "+STATUS[status]);if(old.pa!=pa||!old.descricao.equals(desc)||!old.obs.equals(obs))log(d,old.id,"Descrição, observações ou PA editados");d.update("tarefa",v,"id=?",new String[]{""+old.id});}
 d.setTransactionSuccessful();}finally{d.endTransaction();}refresh();}
 void excluir(T t){SQLiteDatabase d=getWritableDatabase();d.beginTransaction();try{log(d,t.id,"Exclusão");d.execSQL("UPDATE tarefa SET excluida=1 WHERE id=?",new Object[]{t.id});d.setTransactionSuccessful();}finally{d.endTransaction();}}
 static int[] totais(List<T> l){int[] n=new int[4];for(T t:l)n[t.status]++;return n;}
}
