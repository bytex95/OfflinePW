package co.bh.offlinepw;

import android.os.Build;
import android.util.Base64;

import org.bouncycastle.jce.provider.BouncyCastleProvider;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.security.Security;

import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;


public class crypt{
	static{
		Security.removeProvider(BouncyCastleProvider.PROVIDER_NAME);
		Security.addProvider(new BouncyCastleProvider());
	}
	public static String enc(String str,byte[] key,byte[] iv){
		try{
			SecretKeySpec keySpec=new SecretKeySpec(key, "Twofish");
			IvParameterSpec ivSpec=new IvParameterSpec(iv);
			Cipher cipher=Cipher.getInstance("Twofish/CBC/PKCS7Padding",BouncyCastleProvider.PROVIDER_NAME);
			cipher.init(Cipher.ENCRYPT_MODE,keySpec,ivSpec);
			byte[] byt=str.getBytes(Build.VERSION.SDK_INT>=Build.VERSION_CODES.KITKAT?StandardCharsets.UTF_8:Charset.forName("UTF-8"));
			byte[] encryptedBytes=cipher.doFinal(byt);
			return Base64.encodeToString(encryptedBytes,Base64.NO_WRAP);
		}catch(Exception e){return "";}
	}
	public static String dec(String str,byte[] key,byte[] iv){
		try{
			SecretKeySpec keySpec=new SecretKeySpec(key, "Twofish");
			IvParameterSpec ivSpec=new IvParameterSpec(iv);
			Cipher cipher=Cipher.getInstance("Twofish/CBC/PKCS7Padding",BouncyCastleProvider.PROVIDER_NAME);
			cipher.init(Cipher.DECRYPT_MODE,keySpec,ivSpec);
			byte[] decodedBytes=Base64.decode(str,Base64.DEFAULT);
			byte[] decryptedBytes=cipher.doFinal(decodedBytes);
			return new String(decryptedBytes,Build.VERSION.SDK_INT>=Build.VERSION_CODES.KITKAT?StandardCharsets.UTF_8:Charset.forName("UTF-8"));
		}catch(Exception e){return "";}
	}
	public static byte[] deriveKey(String password,byte[] salt){
		try{
			return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(
				new PBEKeySpec(password.toCharArray(),salt,13003,256)
			).getEncoded();
		}catch(Exception e){return new byte[]{};}
	}
	public static String enc(String str,String key,String salt,String iv){
		return crypt.enc(
			str,
			crypt.deriveKey(
				key,
				Base64.decode(salt,Base64.DEFAULT)
			),
			Base64.decode(iv,Base64.DEFAULT)
		);
	}
	public static String dec(String str,String key,String salt,String iv){
		return crypt.dec(
			str,
			crypt.deriveKey(
				key,
				Base64.decode(salt,Base64.DEFAULT)
			),
			Base64.decode(iv,Base64.DEFAULT)
		);
	}
}
