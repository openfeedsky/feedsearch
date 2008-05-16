package com.feedsky;

import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Hashtable;

public class Test {
	public static void main(String[] args){
		
		String idLinkString = "21|www.wsay.net||31|www.ihero.cn";
		String numGroup[] = idLinkString.split("\\|\\|");
		
		Hashtable hashTable = new Hashtable();
		for(int i=0;i<numGroup.length;i++){
			String oneGroup = numGroup[i];
			String str[] = oneGroup.split("\\|");
			for(int j=0;j<str.length;j++){
				hashTable.put(str[1], str[0]);
			}
		}
		
		System.out.println(hashTable);
	}
	
	Collection c = new ArrayList();

	File f = new File("");

}
