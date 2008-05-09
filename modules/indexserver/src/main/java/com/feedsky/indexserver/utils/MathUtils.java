package com.feedsky.indexserver.utils;

public class MathUtils {
	
	//	 将字符格式化成 000.0000 这个样子
	public static String round(float a){
		try {
			int c = (int)Math.floor(a*10000);
			String atxt = String.valueOf(c);
			if(atxt.length()<7){
				int num = (7-atxt.length());
				for (int i = 0; i < num; i++) {
					atxt ="0"+atxt;
				}
			}
			return atxt;
		} catch (Exception e) {
			return new String("0000000");
		}
	}

}
