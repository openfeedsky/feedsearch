package com.feedsky.classify.util;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FilenameFilter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.UnsupportedEncodingException;
import java.io.Writer;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Vector;

import jdbm.btree.BTree;

import org.apache.log4j.Logger;

/**
 * 文件读/写工具类
 * @author tongxiaojun
 */
public class FileUtil {
	/*log */
	private static Logger logger = Logger.getLogger(FileUtil.class);
	
	public FileUtil() {
	}
	/**
	 * 
	 * @param fileContent 文件内容
	 * @param targetFile 文件描述符
	 * @param encode 编码类型
	 * @param append 是否追加 
	 */
	public static boolean writeFile(String fileContent, String targetFile, String encode ,boolean append) {
		Writer stdOut = null;
		FileOutputStream fout = null;
		OutputStreamWriter oout = null;
		File file = null;
		try {
			file = new File(targetFile);
			//建立目录
			file.getParentFile().mkdirs();
			fout = new FileOutputStream(file, append);
			oout = new OutputStreamWriter(fout, encode);
			stdOut = new BufferedWriter(oout);
			stdOut.write(fileContent);
		} catch (IOException e) {
			logger.error(e);
			return false;
		} finally {
			try {
				if (stdOut != null) {
					stdOut.close();
					stdOut = null;
				}

				if (oout != null) {
					oout.close();
					oout = null;
				}

				if (fout != null) {
					fout.close();
					fout = null;
				}
				if (file != null){
					file = null;
				}
			} catch (IOException e2) {
				e2.printStackTrace();
			}
		}
		return true;
	}
	
	
	/**
	 * 一行一行的写
	 * @param fileContent 文件内容
	 * @param targetFile 文件描述符
	 * @param encode 编码类型
	 * @param append 是否追加 
	 */
	public static boolean writeFileByLine(String fileContent, String targetFile, String encode ,boolean append) {
		Writer stdOut = null;
		FileOutputStream fout = null;
		OutputStreamWriter oout = null;
		File file = null;
		try {
			file = new File(targetFile);
			//建立目录
			file.getParentFile().mkdirs();
			fout = new FileOutputStream(file, append);
			oout = new OutputStreamWriter(fout, encode);
			stdOut = new BufferedWriter(oout);
			stdOut.write(fileContent + "\r\n");
		} catch (IOException e) {
			logger.error(e);
			return false;
		} finally {
			try {
				if (stdOut != null) {
					stdOut.close();
					stdOut = null;
				}

				if (oout != null) {
					oout.close();
					oout = null;
				}

				if (fout != null) {
					fout.close();
					fout = null;
				}
				if (file != null){
					file = null;
				}
			} catch (IOException e2) {
				e2.printStackTrace();
			}
		}
		return true;
	}

	/**
	 *  将字节码数组写入到指定的文件中
	 * @param bytes
	 * @param targetFilel
	 * @return
	 */
	public static boolean writeFile(byte[] bytes , String targetFile) {
		FileOutputStream fout = null;
		BufferedOutputStream os = null;
		try {
			fout = new FileOutputStream(targetFile);
			os = new BufferedOutputStream(fout);
			os.write(bytes);
		} catch (FileNotFoundException e) {
			logger.error(e);
			return false;
		} catch (IOException e) {
			logger.error(e);
			return false;
		}
		return true;
	}
	
	/**
	 *  将字节码数组写入到指定的文件中
	 * @param bytes
	 * @param targetFilel
	 * @return
	 */
	public static boolean writeUTF8File(byte[] bytes , String oldEncode, String targetFile) {
		String context;
		boolean isSuccess = false;
		try {
			context = new String(bytes,oldEncode);
			isSuccess = writeFile(context,targetFile,"UTF-8",false);	
		} catch (UnsupportedEncodingException e) {
			logger.error(e);
		}
		return isSuccess;
	}
		
	/**
	 * 将流写入到指定的文件中
	 * @param in
	 * @param targetFile
	 */
	public static void writeFile(InputStream in, String targetFile) {
		FileOutputStream fout = null;
		BufferedOutputStream os = null;
		try {
			fout = new FileOutputStream(targetFile);
			os = new BufferedOutputStream(fout);
			int b = 0;
			while ((b = in.read()) != -1) {
				// System.out.print(b);
				os.write(b);
			}
		} catch (IOException e) {
			e.printStackTrace();
		} finally {
			try {
				if (os != null) {
					os.close();
					os = null;
				}

				if (fout != null) {
					fout.close();
					fout = null;
				}
			} catch (IOException e2) {
				e2.printStackTrace();
			}
		}
	}

	/**
	 * 以字节方式读取文件
	 * 
	 * @param fileName
	 * @return
	 */
	public static byte[] readFile(String fileName) {

		try {
			BufferedInputStream in = new BufferedInputStream(
					new FileInputStream(fileName));

			ByteArrayOutputStream buffer = new ByteArrayOutputStream();
			int ch;
			while ((ch = in.read()) != -1)
				buffer.write(ch);
			return buffer.toByteArray();
		} catch (IOException e) {
			// TODO 自动生成 catch 块
			e.printStackTrace();
			return null;
		}
	}
	/**
	 * 读取远程文件(没有测试过)
	 * @param romatefilename
	 */
	public String readRomateFile(String romatefilename){
        URL urlfile;
        BufferedReader in;
        String content = "";
        String inputLine;
        try{
            urlfile = new URL(romatefilename);
            in = new BufferedReader(new InputStreamReader(urlfile.openStream()));
            inputLine = in.readLine();
            while (inputLine != null){
                content += inputLine ;
                inputLine = in.readLine();
            }
            System.out.println(content);
            in.close();
        } catch (MalformedURLException e){
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        return content;

}
	
	
	/**
	 * 以字节方式读取文件
	 * 
	 * @param fileName
	 * @return
	 */
	public static byte[] readFile(File file) {

		try {
			BufferedInputStream in = new BufferedInputStream(
					new FileInputStream(file));

			ByteArrayOutputStream buffer = new ByteArrayOutputStream();
			int ch;
			while ((ch = in.read()) != -1)
				buffer.write(ch);
			return buffer.toByteArray();
		} catch (IOException e) {
			// TODO 自动生成 catch 块
			e.printStackTrace();
			return null;
		}
	}

	public static Vector getFileList(String path) {

		File file = new File(path);
		Vector fileList = new Vector();
		File[] tmp = file.listFiles();
		for (int i = 0; i < tmp.length; i++) {
			if (tmp[i].isFile()) {// 如果是文件，添加
				fileList.add(tmp[i]);
			} else if (tmp[i].isDirectory()) { // 是目录，递归
				fileList.addAll(getFileList(tmp[i].getAbsolutePath()));
			}
		}
		return fileList;
	}
	
	
	/**
	 * 读取每一行的数据
	 * @param fileName
	 * @return
	 */
	public static List LoadLinesByInputStream(InputStream is) {
		List<String> lines = new ArrayList<String>();
		try {
		   String s1 = new String();
		   BufferedReader bufferedreader = new BufferedReader(new InputStreamReader(is,"utf-8"));
		   while ((s1 = bufferedreader.readLine()) != null) {
			   if (!s1.equals("")) {
					lines.add(s1);
			   }
		   }
		   bufferedreader.close();
	   } catch (IOException e) {
		   e.printStackTrace();
	   } 
	   return lines;
	}
	
	/**
	 * 加载整个内容
	 * @param is
	 * @return
	 */
	public static String LoadContentByInputStream(InputStream is) {
	    String content = "";
		try {
		   String s1 = new String();
		   BufferedReader bufferedreader = new BufferedReader(new InputStreamReader(is,"utf-8"));
		   while ((s1 = bufferedreader.readLine()) != null) {
			   content += s1 ;
		   }
		   bufferedreader.close();
	   } catch (IOException e) {
		   e.printStackTrace();
	   } 
	   return content;
	}
	
	/**
	 * 加载整个内容
	 * @param is
	 * @return
	 */
	public static String LoadContentByInputStream(InputStream is,String encoding) {
	    StringBuffer content = new StringBuffer();
		try {
		   String s1 = new String();
		   BufferedReader bufferedreader = new BufferedReader(new InputStreamReader(is,encoding));
		   while ((s1 = bufferedreader.readLine()) != null) {
			   content.append(s1) ;
		   }
		   bufferedreader.close();
	   } catch (IOException e) {
		   e.printStackTrace();
	   } 
	   return content.toString();
	}
	
	/**
	 * 读取每一行的数据
	 * @param fileName
	 * @return
	 */
	public static List LoadLines(String fileName) {
		List<String> lines = new ArrayList<String>();
		try {
		   String s1 = new String();
		   BufferedReader bufferedreader = new BufferedReader(new InputStreamReader(new FileInputStream(fileName),"utf-8"));
		   while ((s1 = bufferedreader.readLine()) != null) {
			   if (!s1.equals("")) {
					lines.add(s1);
			   }
		   }
		   bufferedreader.close();
	   } catch (IOException e) {
		   e.printStackTrace();
	   } 
	   return lines;
	}
	

	/**
	 * 读取每一行的数据
	 * @param fileName
	 * @return
	 */
	public static List LoadLinesByEncoding(String fileName,String encoding) {
		List<String> lines = new ArrayList<String>();
		try {
		   String s1 = new String();
		   BufferedReader bufferedreader = new BufferedReader(new InputStreamReader(new FileInputStream(fileName),encoding));
		   while ((s1 = bufferedreader.readLine()) != null) {
			   if (!s1.equals("")) {
					lines.add(s1);
			   }
		   }
		   bufferedreader.close();
	   } catch (IOException e) {
		   e.printStackTrace();
	   } 
	   return lines;
	}

	
	/**
	 * 读取分类字典每一行的数据
	 * @param fileName
	 * @return
	 */
	public static HashMap LoadLinesByEncodingReturnHash(String fileName,String encoding,String separator) {
		HashMap lines = new HashMap();
		try {
		   String s1 = new String();
		   BufferedReader bufferedreader = new BufferedReader(new InputStreamReader(new FileInputStream(fileName),encoding));
		   while ((s1 = bufferedreader.readLine()) != null) {
			   if (!s1.equals("")) {
				    
				    String str[] = s1.replaceAll("\n", "").trim().split(separator);
				    if(str.length > 1){
				        String key = str[0].replaceAll(" ", "");
				        
				        String value[] = new String[str.length-1];
				        for(int i=1;i<str.length;i++){
				        	 value[i-1] = str[i].replaceAll(" ", "");
				        }
					    lines.put(key,value);
				    }
					
			   }
		   }
		   bufferedreader.close();
	   } catch (IOException e) {
		   e.printStackTrace();
	   } 
	   return lines;
	}
	
	
	/**
	 * 读取分类字典每一行的数据
	 * @param fileName
	 * @return
	 */
	public static BTree LoadLinesByEncodingReturnBTree(BTree btree,String fileName,String encoding,String separator) {
		try {
		   String s1 = new String();
		   BufferedReader bufferedreader = new BufferedReader(new InputStreamReader(new FileInputStream(fileName),encoding));
		   while ((s1 = bufferedreader.readLine()) != null) {
			   if (!s1.equals("")) {
				    
				    String str[] = s1.replaceAll("\n", "").trim().split(separator);
				    if(str.length > 1){
				        String key = str[0].replaceAll(" ", "");
				        
				        String value[] = new String[str.length-1];
				        for(int i=1;i<str.length;i++){
				        	 value[i-1] = str[i].replaceAll(" ", "");
				        }
				        btree.insert(key, value, false);
				    }
					
			   }
		   }
		   bufferedreader.close();
	   } catch (IOException e) {
		   e.printStackTrace();
	   } 
	   return btree;
	}
	
	
	
	   /**
     * 字符串从GBK到UTF-8
     * @param str 要转码的字符串
     * @return 转码后的字符串
     */
    public static String transformUTF(String str) {

        try {
            if ((str == null) || str.equals("")) {
                return "";
            }
            byte[] temp = str.getBytes("GBK");
            str = new String(temp, "UTF-8");

            return str;
        } catch (Exception e) {
            return "";
        }
    }
    public static String[] getFileNameBySuffix(String dirPath,final String suffix){
    	File  f  =  new File(dirPath);  
	    String[]  fileName = f.list(   new   FilenameFilter(){  
			        public   boolean   accept(File   dir,   String   name)   {  
				        if( name.endsWith(suffix))   {  
				        return   true;  
			        }    
			        return   false   ;  
			        }  
	           }  
	  );  
	    
	  return fileName;
    }
	public static void main(String[] args) {
		String path = "F:\\rss\\70";

		Vector list = FileUtil.getFileList(path);
		for (int i = 0; i < list.size(); i++) {
			File file = (File) list.get(i);
			System.out.println(file.getAbsolutePath());
		}
	}
}
