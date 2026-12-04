package com.feedsky.dict.test;

import junit.framework.TestCase;

import com.feedsky.dict.DictException;
import com.feedsky.dict.WordDicts;
/**
 * @author tongxiaojun
 */
public class IDFDictTest extends TestCase {

	protected void setUp() throws Exception {
		super.setUp();
	}
	
	public void testWordDict() {
		System.setProperty("idf.path", "E:\\TDDownload\\Classification\\Classifier4J-0.6-dist\\boyorgirl\\IDFDict.txt");
		System.setProperty("clazz.path", "D:\\projectsvn\\trunk\\classify\\result\\clazzfile.txt");
    	System.setProperty("code.path", "D:\\projectsvn\\trunk\\classify\\result\\code.txt");
    	WordDicts wordDicts = WordDicts.getInstance("clazz");
    	try {
			System.out.println("韩国 "+wordDicts.getWordIDF("韩国"));
			System.out.println("美国 "+wordDicts.getClazzValue("美国", "C000020"));
		} catch (DictException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
	}
/*	public void testIDFDict(){
		System.setProperty("idf.dic", "E:\\TDDownload\\Classification\\Classifier4J-0.6-dist\\boyorgirl\\IDFDict.txt");
		try {
			long start = System.currentTimeMillis();
			IDFDict dict =IDFDict.getIDFDictInstance();
			Float idf = (Float)dict.get("韩国");
			System.out.println(idf);
			long end = System.currentTimeMillis();
			System.out.println("time:"+(end-start));
			
			for (int i = 0; i < 100000; i++) {
				Float an = (Float)dict.get("美国");
				long end3 =System.currentTimeMillis();
				System.out.println(an+" "+(end3-end));
				end = System.currentTimeMillis();
			}
			long end2 =System.currentTimeMillis();
			System.out.println("time:"+(end2-end));
		} catch (Exception e) {
		}
	}*/
	
	
}
