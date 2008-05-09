package com.feedsky.indexserver.utils;

import org.apache.commons.lang.StringUtils;

import com.feedsky.appice.SrcItem;

public class SrcItemUtils {
	
	/**
	 * 得到Item 的作者
	 * @param item
	 * @return
	 */
	public static String getAuthor(SrcItem item){
		String author = StringUtils.substringBetween(item.itemContext,  "<author>","</author>" );
		return author;
	}
	
	/**
	 * 获得内容简介文本
	 */
	public static String getDescriptionTxt(SrcItem item){
		String description = StringUtils.substringBetween(item.itemContext,  "<description>","</description>" );
		if(description!= null)return LuceneUtil.html2Text(description);
		return null;
	}
	
	/**
	 * 或则Item 内容文本
	 */
	public static String getContentTxt(SrcItem item){
		String content = StringUtils.substringBetween(item.itemContext,  "<content:encoded xmlns:content=\"http://purl.org/rss/1.0/modules/content/\">","</content:encoded>" );
		//<content:encoded xmlns:content="http://purl.org/rss/1.0/modules/content/">
		if(content!= null)return LuceneUtil.html2Text(content);
		return null;
	}	
}
