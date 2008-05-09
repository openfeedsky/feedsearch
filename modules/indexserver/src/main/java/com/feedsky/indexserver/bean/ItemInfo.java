package com.feedsky.indexserver.bean;

import java.util.ArrayList;
import java.util.List;

public class ItemInfo {
/*	  文章专业程度：
	  文章分类：
	  核心关键字：*/
	private float itemRank;
	private ArrayList clazz; //文章关键字列表
	private List keywords;
	private String author;
	private int pageRank;
	
	public int getPageRank() {
		return pageRank;
	}
	public ArrayList getClazz() {
		return clazz;
	}
	public void setClazz(ArrayList clazz) {
		this.clazz = clazz;
	}
	public float getItemRank() {
		return itemRank;
	}
	public void setItemRank(float itemRank) {
		this.itemRank = itemRank;
	}
	
	public String getAuthor() {
		return author;
	}
	public void setAuthor(String author) {
		this.author = author;
	}
	
	public List getKeywords() {
		return keywords;
	}
	public void setKeywords(List keywords) {
		this.keywords = keywords;
	}
	public void setPageRank(int pageRank) {
		this.pageRank = pageRank;
		
	}
}
