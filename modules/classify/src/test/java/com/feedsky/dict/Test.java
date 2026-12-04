package com.feedsky.dict;

import java.util.HashMap;
import java.util.Iterator;

/**
 * @author tongxiaojun
 */
public class Test {

	public static void main(String[] args){
		ReadDict dict = new ReadDict();
		HashMap map = dict.readDict("D:\\projectsvn\\trunk\\classify\\result\\clazzfile.txt");
		
		Iterator it = map.keySet().iterator();
	    while (it.hasNext()) {
	    	String key = (String)it.next();
	    	String value[] = (String[])map.get(key);
	    	for(int i=0;i<value.length;i++){
	    		System.out.println(key+":"+value[i]);
	    	}
	    	
	    }
		

	}
}
