package com.feedsky.search.bean;

import java.util.HashSet;
import java.util.List;

public class FeedInfo {
	private int itemNum;
	private List feedKeyWords;
	private List feedClazz;
	private int pageRank;
	private float feedRank;
	private float averageRank;
	private HashSet authors;
	
	private String feedTitle;
	private String burnerUrl;
	private String srcUrl;
	private String siteLink;
	
	private String description;
	
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	public HashSet getAuthors() {
		return authors;
	}
	public void setAuthors(HashSet authors) {
		this.authors = authors;
	}
	
	public String getBurnerUrl() {
		return burnerUrl;
	}
	public void setBurnerUrl(String burnerUrl) {
		this.burnerUrl = burnerUrl;
	}
	public String getFeedTitle() {
		return feedTitle;
	}
	public void setFeedTitle(String feedTitle) {
		this.feedTitle = feedTitle;
	}
	public String getSrcUrl() {
		return srcUrl;
	}
	public void setSrcUrl(String srcUrl) {
		this.srcUrl = srcUrl;
	}
	public int getItemNum() {
		return itemNum;
	}
	public void setItemNum(int itemNum) {
		this.itemNum = itemNum;
	}
	public float getAverageRank() {
		return averageRank;
	}
	public void setAverageRank(float averageRank) {
		this.averageRank = averageRank;
	}
	public List getFeedClazz() {
		return feedClazz;
	}
	public void setFeedClazz(List feedClazz) {
		this.feedClazz = feedClazz;
	}
	public List getFeedKeyWords() {
		return feedKeyWords;
	}
	public void setFeedKeyWords(List feedKeyWords) {
		this.feedKeyWords = feedKeyWords;
	}
	public float getFeedRank() {
		return feedRank;
	}
	public void setFeedRank(float feedRank) {
		this.feedRank = feedRank;
	}
	public int getPageRank() {
		return pageRank;
	}
	public void setPageRank(int pageRank) {
		this.pageRank = pageRank;
	}
	public String getSiteLink() {
		return siteLink;
	}
	public void setSiteLink(String siteLink) {
		this.siteLink = siteLink;
	}
	
	

}
