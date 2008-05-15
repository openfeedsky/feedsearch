package com.feedsky.index;

public class FormatNum {

	/**
	 * @param args
	 */
	public static void main(String[] args) {
		float a = 900.11111f;
		float b = 12.102f;
		
		System.out.println(round(a));
	}
	
	// 将字符格式化成 000.0000 这个样子
	public static float round(float a){
		try {
			int c = (int)Math.floor(a*10000);
			String atxt = String.valueOf(c);
			if(atxt.length()<7){
				int num = (7-atxt.length());
				for (int i = 0; i < num; i++) {
					atxt ="0"+atxt;
				}
			}
			float d= Float.valueOf(atxt);
			float b = d/10000;
			return b;
		} catch (NumberFormatException e) {
			return 000.0000f;
		}
	}

}
