package com.feedsky.dict;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Iterator;

import jdbm.btree.BTree;

import org.apache.log4j.Logger;

import com.feedsky.classify.util.FileUtil;
/*
 * @author <a href="mailto:ttitfly@gmail.com">mahaibo</a>
 */
public class ReadDict {
	private static Logger logger = Logger.getLogger(ReadDict.class);
	private String encoding = "GBK";
	private String separator = "  ";
	private String IDFSeparator = ",";
	
	public HashMap readDict(String dictPath){
		try{
			HashMap lines = FileUtil.LoadLinesByEncodingReturnHash(dictPath,encoding,separator);
			return lines;
		}catch(Exception e){
			e.printStackTrace();
			logger.info(e);
			return null;
		}
	}
	
	public BTree readDictToBTree(String dictPath,BTree btree){
		try{
			BTree tree = FileUtil.LoadLinesByEncodingReturnBTree(btree,dictPath,encoding,separator);
			return tree;
		}catch(Exception e){
			e.printStackTrace();
			logger.info(e);
			return null;
		}
	}
	
	public HashMap readIDFDict(String IDFDictPath){
		try{
			HashMap lines = LoadIDFDict(IDFDictPath,encoding,IDFSeparator);
			return lines;
		}catch(Exception e){
			e.printStackTrace();
			logger.info(e);
			return null;
		}
	}
	
	/**
	 * 读取IDF字典每一行的数据
	 * @param fileName
	 * @return
	 */
	public static HashMap LoadIDFDict(String fileName,String encoding,String separator) {
		HashMap lines = new HashMap();
		try {
		   String line = null;
		   BufferedReader bufferedreader = new BufferedReader(new InputStreamReader(new FileInputStream(fileName),encoding));
		   while ((line = bufferedreader.readLine()) != null) {
			   String [] values = line.split(",");
			   try {
				String word = values[0];
				float IDF = Float.valueOf(values[1]);
				lines.put(word, IDF);
			} catch (Exception e) {
				
			}
		   }
		   bufferedreader.close();
	   } catch (IOException e) {
		   e.printStackTrace();
	   } 
	   return lines;
	}
	

	public String getEncoding() {
		return encoding;
	}

	public void setEncoding(String encoding) {
		this.encoding = encoding;
	}


	public void setSeparator(String separator) {
		this.separator = separator;
	}
	
	public static void main(String[] args){
		ReadDict dict = new ReadDict();
		//dict.readDictToBTree(dictPath, btree);
		
		/*HashMap map = dict.readIDFDict("D:\\projectsvn\\trunk\\classify\\feedskyDict\\IDFDict.txt");
		
		Iterator it = map.keySet().iterator();
		
	    while (it.hasNext()) {
	    	String key = (String)it.next();
	    	float value = (Float)map.get(key);
	    	System.out.println(key+":"+value);
	    }
	    
	    while (it.hasNext()) {
	    	String key = (String)it.next();
	    	String value[] = (String[])map.get(key);
	    	for(int i=0;i<value.length;i++){
	    		System.out.println(key+":"+value[i]);
	    	}
	    }*/
	}
	
}
