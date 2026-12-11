package br.com.agendaatividades;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import org.json.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Arrays;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

final class Backup {
 static final byte[] MAGIC={'A','G','E','N','D','A',2};
 static final int LIMIT=32*1024*1024;
 static final String[] TABLES={"pa","tarefa","historico"};
 static final String[][] COLS={{"id","nome","ativo"},{"id","pa","descricao","obs","dia","original","status","atraso","excecao","conclusao","excluida"},{"id","tarefa","evento","momento"}};
 static byte[] read(InputStream in)throws IOException{ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] buf=new byte[8192];for(int n;(n=in.read(buf))!=-1;){if(out.size()+n>LIMIT)throw new IOException("Arquivo muito grande");out.write(buf,0,n);}return out.toByteArray();}
 static byte[] exportData(Store store,String password){validatePassword(password);SQLiteDatabase db=store.getWritableDatabase();try{JSONObject root=new JSONObject();root.put("version",1);db.beginTransaction();try{for(int t=0;t<TABLES.length;t++){JSONArray rows=new JSONArray();try(Cursor c=db.query(TABLES[t],COLS[t],null,null,null,null,"id")){while(c.moveToNext()){JSONObject row=new JSONObject();for(int i=0;i<COLS[t].length;i++){Object value=c.isNull(i)?JSONObject.NULL:c.getType(i)==Cursor.FIELD_TYPE_INTEGER?Long.valueOf(c.getLong(i)):c.getString(i);row.put(COLS[t][i],value);}rows.put(row);}}root.put(TABLES[t],rows);}db.setTransactionSuccessful();}finally{db.endTransaction();}
 byte[] salt=new byte[16],iv=new byte[12];SecureRandom rng=new SecureRandom();rng.nextBytes(salt);rng.nextBytes(iv);Cipher cipher=Cipher.getInstance("AES/GCM/NoPadding");byte[] key=Store.hash(password.toCharArray(),salt);try{cipher.init(Cipher.ENCRYPT_MODE,new SecretKeySpec(key,"AES"),new GCMParameterSpec(128,iv));cipher.updateAAD(MAGIC);byte[] payload=cipher.doFinal(root.toString().getBytes(StandardCharsets.UTF_8));ByteArrayOutputStream out=new ByteArrayOutputStream();out.write(MAGIC);out.write(salt);out.write(iv);out.write(payload);if(out.size()>LIMIT)throw new IllegalArgumentException("Backup excede 32 MB.");return out.toByteArray();}finally{Arrays.fill(key,(byte)0);}
 }catch(Exception e){throw new IllegalArgumentException("Não foi possível criar o backup.",e);}}
 static void validatePassword(String p){if(p.length()<12||p.length()>256)throw new IllegalArgumentException("Use senha de 12 a 256 caracteres.");}
 static void restoreData(Store store,byte[] file,String password)throws Exception{validatePassword(password);int n=MAGIC.length;if(file.length<n+44||file.length>LIMIT||!Arrays.equals(MAGIC,Arrays.copyOfRange(file,0,n)))throw new IOException("Formato inválido");
 byte[] salt=Arrays.copyOfRange(file,n,n+16),iv=Arrays.copyOfRange(file,n+16,n+28),key=Store.hash(password.toCharArray(),salt);JSONObject root;try{Cipher cipher=Cipher.getInstance("AES/GCM/NoPadding");cipher.init(Cipher.DECRYPT_MODE,new SecretKeySpec(key,"AES"),new GCMParameterSpec(128,iv));cipher.updateAAD(MAGIC);root=new JSONObject(new String(cipher.doFinal(file,n+28,file.length-n-28),StandardCharsets.UTF_8));}finally{Arrays.fill(key,(byte)0);}
 if(root.getInt("version")!=1)throw new IOException("Versão inválida");SQLiteDatabase db=store.getWritableDatabase();db.beginTransaction();try{
 for(int t=TABLES.length-1;t>=0;t--)db.delete(TABLES[t],null,null);
 for(int t=0;t<TABLES.length;t++){JSONArray rows=root.getJSONArray(TABLES[t]);if(rows.length()>200000||(t==0&&rows.length()<8))throw new IOException("Dados inválidos");for(int i=0;i<rows.length();i++){JSONObject row=rows.getJSONObject(i);validate(t,row);ContentValues v=new ContentValues();for(String col:COLS[t]){Object o=row.get(col);if(o==JSONObject.NULL)v.putNull(col);else if(o instanceof Integer||o instanceof Long)v.put(col,((Number)o).longValue());else if(o instanceof String)v.put(col,(String)o);else throw new IOException("Campo inválido");}db.insertOrThrow(TABLES[t],null,v);}}
 db.setTransactionSuccessful();}finally{db.endTransaction();}}
 static void validate(int table,JSONObject row)throws Exception{positive(row,"id");if(table==0){if(row.getString("nome").trim().isEmpty()||row.getString("nome").length()>100)throw new IOException();flag(row,"ativo");}else if(table==1){positive(row,"pa");if(row.getString("descricao").trim().isEmpty()||row.getString("descricao").length()>300||row.getString("obs").length()>2000)throw new IOException();LocalDate.parse(row.getString("dia"));LocalDate.parse(row.getString("original"));int status=row.getInt("status");if(status<0||status>3)throw new IOException();for(String k:new String[]{"atraso","excecao","excluida"})flag(row,k);if(!row.isNull("conclusao"))ZonedDateTime.parse(row.getString("conclusao"));}else{positive(row,"tarefa");if(row.getString("evento").length()>4000)throw new IOException();ZonedDateTime.parse(row.getString("momento"));}}
 static void positive(JSONObject row,String k)throws Exception{long v=row.getLong(k);if(v<=0||v>Integer.MAX_VALUE)throw new IOException();}
 static void flag(JSONObject row,String k)throws Exception{int v=row.getInt(k);if(v!=0&&v!=1)throw new IOException();}
}
