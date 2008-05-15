package com.feedsky.index;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FormatURl {

	/**
	 * @param args
	 */
	public static void main(String[] args) {
		String urls[] = { "http://www.lvxinxin.com/index.html",
				"http://www.glif.cn/index.asp?id=100", "http://my.donews.com/thor/","http://my.donews.com/thor" };
		
		for(int i=0;i<urls.length;i++){
			String url = urls[i];
			//Matcher matcher= Pattern.compile("(\\/?$)|((\\w+\\.(asp|php|html|htm|shtml|xml|aspx|do)\\?.*)?$)").matcher(url);
			Matcher matcher= Pattern.compile("\\/?(\\w+\\.(asp|php|html|htm|shtml|xml|aspx|do)(\\?.*)?)?$").matcher(url);
			url = matcher.replaceAll("");
			System.out.println(url);
		}
	}

}
