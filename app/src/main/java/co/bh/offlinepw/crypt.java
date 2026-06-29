package co.bh.offlinepw;

import android.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;


public class crypt{
	private static final String TRANSFORMATION="AES/CBC/PKCS5Padding";
	private static final String CHARSET="UTF-8";
	public static String Enc(String plainText,SecretKey key,IvParameterSpec iv){
		try{
			Cipher cipher=Cipher.getInstance(TRANSFORMATION);
			cipher.init(Cipher.ENCRYPT_MODE,key,iv);
			byte[] encryptedBytes=cipher.doFinal(plainText.getBytes(CHARSET));
			return Base64.encodeToString(encryptedBytes,Base64.DEFAULT);
		}catch(Exception e){return "";}
	}
	public static String Dec(String cipherText,SecretKey key,IvParameterSpec iv){
		try{
			Cipher cipher=Cipher.getInstance(TRANSFORMATION);
			cipher.init(Cipher.DECRYPT_MODE,key,iv);
			byte[] decodedBytes=Base64.decode(cipherText,Base64.DEFAULT);
			byte[] decryptedBytes=cipher.doFinal(decodedBytes);
			return new String(decryptedBytes,CHARSET);
		}catch(Exception e){return "";}
	}
}
