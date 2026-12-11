package br.com.agendaatividades;
import android.app.Activity;
import android.content.Context;
import android.hardware.biometrics.BiometricManager;
import android.hardware.biometrics.BiometricPrompt;
import android.os.Build;
import android.os.CancellationSignal;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;
import java.security.KeyStore;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;
import javax.crypto.*;
import javax.crypto.spec.GCMParameterSpec;

final class BioGate {
 static final String ALIAS="agenda_biometric_v2",MARKER="agenda:biometric:verified:v2";
 static boolean available(Context c){return Build.VERSION.SDK_INT>=30&&c.getSystemService(BiometricManager.class).canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)==BiometricManager.BIOMETRIC_SUCCESS;}
 static boolean enabled(Context c,Store s){return available(c)&&!s.config("bio_cipher","").isEmpty()&&!s.config("bio_iv","").isEmpty();}
 static KeyStore keys()throws Exception{KeyStore k=KeyStore.getInstance("AndroidKeyStore");k.load(null);return k;}
 static void disable(Store s){s.configSet("bio_cipher","");s.configSet("bio_iv","");try{keys().deleteEntry(ALIAS);}catch(Exception ignored){}}
 static void enroll(Activity a,Store s,Runnable done,Consumer<String> error){if(!available(a)){error.accept("Biometria forte indisponível. Configure nas opções do Android.");return;}try{disable(s);KeyGenerator gen=KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES,"AndroidKeyStore");gen.init(new KeyGenParameterSpec.Builder(ALIAS,KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT).setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).setUserAuthenticationRequired(true).setUserAuthenticationParameters(0,KeyProperties.AUTH_BIOMETRIC_STRONG).setInvalidatedByBiometricEnrollment(true).build());Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.ENCRYPT_MODE,gen.generateKey());prompt(a,c,"Ativar acesso biométrico",verified->{try{byte[] encrypted=verified.doFinal(MARKER.getBytes(StandardCharsets.UTF_8));s.configSet("bio_iv",Base64.encodeToString(verified.getIV(),Base64.NO_WRAP));s.configSet("bio_cipher",Base64.encodeToString(encrypted,Base64.NO_WRAP));done.run();}catch(Exception e){disable(s);error.accept("Não foi possível ativar a biometria.");}},error);}catch(Exception e){disable(s);error.accept("Não foi possível configurar a biometria.");}}
 static void unlock(Activity a,Store s,Runnable done,Consumer<String> error){if(!enabled(a,s))return;try{Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.DECRYPT_MODE,(javax.crypto.SecretKey)keys().getKey(ALIAS,null),new GCMParameterSpec(128,Base64.decode(s.config("bio_iv",""),Base64.NO_WRAP)));prompt(a,c,"Entrar na agenda",verified->{try{byte[] value=verified.doFinal(Base64.decode(s.config("bio_cipher",""),Base64.NO_WRAP));if(!MessageDigest.isEqual(value,MARKER.getBytes(StandardCharsets.UTF_8)))throw new SecurityException();done.run();}catch(Exception e){error.accept("Biometria inválida. Entre com a senha.");}},error);}catch(Exception e){disable(s);error.accept("Biometria alterada. Entre com a senha e reconfigure.");}}
 static void prompt(Activity a,Cipher c,String title,Consumer<Cipher> success,Consumer<String> error){if(Build.VERSION.SDK_INT<30)return;BiometricPrompt p=new BiometricPrompt.Builder(a).setTitle(title).setSubtitle("Confirme sua identidade").setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG).setNegativeButton("Usar senha",a.getMainExecutor(),(d,w)->{}).build();p.authenticate(new BiometricPrompt.CryptoObject(c),new CancellationSignal(),a.getMainExecutor(),new BiometricPrompt.AuthenticationCallback(){public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult r){if(!a.isFinishing()&&!a.isDestroyed()&&r.getCryptoObject()!=null&&r.getCryptoObject().getCipher()!=null)success.accept(r.getCryptoObject().getCipher());}public void onAuthenticationError(int code,CharSequence message){if(code!=BiometricPrompt.BIOMETRIC_ERROR_NEGATIVE_BUTTON&&code!=BiometricPrompt.BIOMETRIC_ERROR_USER_CANCELED)error.accept(message.toString());}});}
}
