package org.apache.lucene.test;

import java.io.File;
import java.util.Hashtable;

import org.apache.lucene.store.FSDirectory;

public class Test {
	public static void main(String[] args){
		String name = System.getProperty("org.apache.lucene.FSDirectory.class",
                           FSDirectory.class.getName());
		
		System.out.println(name);
		System.out.println(FSDirectory.class.getName());
		
		
		File f = new File("C:\\index\\So\\aQ.txt");
		try{
			System.out.println(f.getCanonicalPath());  
	        System.out.println(f.getAbsolutePath());  
	        System.out.println(f.getPath());
        }catch(Exception e){
        	e.printStackTrace();
        }
        
        
        Hashtable hash = new Hashtable();
        
      //  Test t = (Test)hash.get(f);
        hash.put(f, "aaa");
        System.out.println(hash.get(f));
        System.out.println("f:"+f.toString());
        
        File f1 = new File("C:\\index\\So\\aQ.txt");
        System.out.println(hash.get(f1));
        System.out.println("f1:"+f1.toString());
      //  System.out.println(t);
        
	}
}
