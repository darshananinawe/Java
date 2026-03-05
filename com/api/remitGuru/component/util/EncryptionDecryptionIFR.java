package com.api.remitGuru.component.util;


import java.security.NoSuchAlgorithmException;
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.SecretKeySpec;

public class EncryptionDecryptionIFR 
{
	SecretKeySpec skeySpec;
	Cipher cipher;

	  public EncryptionDecryptionIFR()
	  {
	    this.skeySpec = null;
	    this.cipher = null;
	  }

	  public void initEncrypt(String key) throws Exception
	  {
	    try
	    {
	      this.skeySpec = new SecretKeySpec(HexUtil.HexfromString(key), "AES");
	      this.cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
	      this.cipher.init(1, this.skeySpec);
	    }
	    catch (NoSuchAlgorithmException nsae)
	    {
	      throw new Exception("Invalid Java Version");
	    }
	    catch (NoSuchPaddingException nse)
	    {
	      throw new Exception("Invalid Key");
	    }
	  }

	  public void initDecrypt(String key) throws Exception
	  {
	    try
	    {
	      this.skeySpec = new SecretKeySpec(HexUtil.HexfromString(key), "AES");
	      this.cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
	      this.cipher.init(2, this.skeySpec);
	    }
	    catch (NoSuchAlgorithmException nsae)
	    {
	      throw new Exception("Invalid Java Version");
	    }
	    catch (NoSuchPaddingException nse)
	    {
	      throw new Exception("Invalid Key");
	    }
	  }

	  public String getEncryptedString(String instr) throws Exception
	  {
	    try
	    {
	      byte[] encstr = this.cipher.doFinal(instr.getBytes());
	      return HexUtil.HextoString(encstr);
	    }
	    catch (BadPaddingException localBadPaddingException)
	    {
	      throw new Exception("Invalid input String");
	    }
	  }

	  public String getDecryptedString(String instr) throws Exception
	  {
	    try
	    {
	      byte[] encstr = this.cipher.doFinal(HexUtil.HexfromString(instr));
	      return new String(encstr);
	    }
	    catch (BadPaddingException localBadPaddingException)
	    {
	      throw new Exception("Invalid input String");
	    }
	  }
}
