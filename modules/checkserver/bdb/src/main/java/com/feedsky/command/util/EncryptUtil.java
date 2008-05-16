package com.feedsky.command.util;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.security.NoSuchAlgorithmException;

import org.apache.log4j.Logger;
public class EncryptUtil {
	private static Logger logger = Logger.getLogger(EncryptUtil.class);
	
	/*加密算法定义*/
	public final static String MD5 = "MD5";
	public final static String SHA_1 = "SHA-1";

	/**
	 * 
	 * @param b 待加密的
	 * @param alg 加密算法
	 * @return
	 */
	public static byte[] digest(byte[] b, String alg) {
		byte[] hash = null;
		try {
			java.security.MessageDigest alga =
				java.security.MessageDigest.getInstance(alg);
			alga.update(b);
			hash = alga.digest();
		} catch (NoSuchAlgorithmException e) {
			logger.error(e);
		}

		return hash;
	}

	public static byte[] digest(byte[] in, int offset, int len, String alg) {
		byte[] hash = null;
		try {
			java.security.MessageDigest alga =
				java.security.MessageDigest.getInstance(alg);
			alga.update(in, offset, len);
			hash = alga.digest();
		} catch (NoSuchAlgorithmException e) {
			logger.error(e);
		}
		return hash;
	}

	public static byte[] loadBytes(InputStream in) throws IOException{
		ByteArrayOutputStream buffer = new ByteArrayOutputStream();
		int ch;
		int i=1;
		while ((ch = in.read()) != -1){
			buffer.write(ch);
		}
		return buffer.toByteArray();
	}
	
	public static byte[] loadXmlFileBytes(InputStream in) throws IOException{
		ByteArrayOutputStream buffer = new ByteArrayOutputStream();
		int ch;
		char begin = '<';
		boolean isStart = false;
		while ((ch = in.read()) != -1){
			if (isStart){
//				System.out.println((char)ch);
				buffer.write(isValidCharacter(ch));
			}else if ((char)ch == begin){
				isStart = true;
				buffer.write(isValidCharacter(ch));
				
			}
		}
		return buffer.toByteArray();
	}
	/**
	 *  any Unicode character, excluding the surrogate blocks, FFFE, and FFFF. 
	 * [2]  Char	
	 *    ::=   	#x9 | #xA | #xD | [#x20-#xD7FF] | [#xE000-#xFFFD] | [#x10000-#x10FFFF]	
	 */
	private static int isValidCharacter(int ch) {

		if( ch == 0x9 || ch == 0xA || ch == 0xD)
			return ch;
		if ( ch >= 0x20  && ch <= 0xD7FF)
			return ch;
		if( ch >= 0xE000 && ch <= 0xFFFD)
			return ch;
		if ( ch >= 0x10000 && ch <= 0x10FFFF )
			return ch;
		return 0x32; //非法字符用空格替代
	}
	
	public static byte[] loadBytes(InputStream in, int offset, int len) throws IOException {
		ByteArrayOutputStream buffer = new ByteArrayOutputStream();
		int ch;
		int i = 0;
		while ((ch = in.read()) != -1 && i < offset + len) {
			if (i >= offset)
				buffer.write(ch);
			i++;
		}
		return buffer.toByteArray();
	}

/**
 * 对字符串进行MD5加密
 * @return
 */
	public static String digestMD5(String str){
		try {
			byte[] hash =
				digest(
					str.getBytes("ISO-8859-1"),
					MD5);
			 return new String(hash, "ISO-8859-1");
		} catch (Exception e) {
			logger.info(e);
		}
		return null;
	}
	
	public static String toHexString(byte[] v) {
        StringBuffer sb = new StringBuffer(v.length * 2);
        for (int i = 0; i < v.length; i++) {
             int b = v[i] & 0xFF;
             sb.append(HEX_DIGITS.charAt(b >>> 4))
               .append(HEX_DIGITS.charAt(b & 0xF));
        }
        return sb.toString();
    }
	
    private static final String HEX_DIGITS = "0123456789abcdef";
    
    public static String toUnicode(String strText,String code) throws UnsupportedEncodingException{
    	char c;
    	String strRet = "" ;
    	int intAsc;
    	String strHex;
    	strText = new String(strText.getBytes("ISO-8859-1"),code);
    	for ( int i = 0; i < strText.length(); i++ ){
    	c = strText.charAt(i);
    	intAsc = (int)c;
    	if(intAsc>128){
    	strHex = Integer.toHexString(intAsc);
    	strRet = strRet + "&#x" + strHex+";";
    	}
    	else{
    	strRet = strRet + c;
    	}
    	}
    	return strRet ;
   } 
    // 使用方法 (link ,"UTF-8")
    public static String getLinkMd5(String link,String code){
    	StringBuilder md5Str=new StringBuilder();
		try {
			byte[] hash =EncryptUtil.digest(link.getBytes(code),EncryptUtil.MD5);
			
			/*for (int i = 0; i < 200; i++) {*/
				md5Str = md5Str.append(toHexString(hash));
				/*}*/
			
		} catch (UnsupportedEncodingException e) {
			return "";
		}
		return md5Str.toString();
    }
	public static void main(String[] args) {
		String text = "汉字文本基本相同感觉 不一样";
		text = "http://blog.singrun.com/?feed=rss2";
		try {
			byte[] hash =EncryptUtil.digest(text.getBytes("UTF-8"),EncryptUtil.MD5);
			String md5Str = toHexString(hash);
			System.out.println(md5Str);
			//System.out.println(getFeedStorePath(md5Str));
		} catch (UnsupportedEncodingException e) {
			e.printStackTrace();
		}

			System.out.print((int)' ');
		
//		for (int i=0 ; i < 256; i++){
//		System.out.println(Integer.toHexString(i));
//		}

	}
	
	private static String getFeedStorePath(String md5Str) {
		if ( md5Str != null && md5Str.length() == 32){
			StringBuffer filename = new StringBuffer();
			filename.append(md5Str.substring(0,2));
			filename.append(File.separator);
			filename.append(md5Str.substring(2,4));
			filename.append(File.separator);
			filename.append(md5Str.substring(4));
			filename.append(".raw");
			return filename.toString();
		} else {
			return null;
		}
	}
}
