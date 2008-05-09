package com.feedsky.indexserver.bean;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import com.feedsky.dict.Word;

public class FeedInfo {
	
	private int pageRank;
	private float feedRank;
	private float averageRank;
	
	private String rssType;
	private String feedskyName;
	private String feedTitle;
	private String burnerUrl;
	private String srcUrl;
	private String siteLink;
	
	private HashMap feedKeyWords;
	private HashMap feedClazz;
	private HashSet authors;
	private String description;
	
	private HashMap genders;
	private int itemNum;
	private int mediasize;
	private int imagesize;
	
	//返回排序过的 keyword
	public List<Word> getfeedKeyWordList(){
		List<Word> keyWords = new ArrayList<Word>();
		if(feedKeyWords==null) return keyWords;
		
		Set keyset = feedKeyWords.keySet();
		Iterator it = keyset.iterator();
		while(it.hasNext()){
		  String key = (String)it.next();
		  Integer num = (Integer)feedKeyWords.get(key);
		  Word word = new Word(key,num);
		  keyWords.add(word);
		}
		Collections.sort(keyWords, new wordComparator());
		
		return keyWords;
	}
	
	//	返回排序过的 clazz
	public List<Word> getfeedClazzList(){
		List<Word> feedClazzs = new ArrayList<Word>();
		if(feedClazz==null) return feedClazzs;
		
		Set keyset = feedClazz.keySet();
		Iterator it = keyset.iterator();
		while(it.hasNext()){
		  String key = (String)it.next();
		  Integer num = (Integer)feedClazz.get(key);
		  Word word = new Word(key,num);
		  feedClazzs.add(word);
		}
		wordComparator comparator = new wordComparator();
		Collections.sort(feedClazzs, comparator);
		
		return feedClazzs;
	}
	
	public List<Word> getGenderList(){
		List<Word> genderList = new ArrayList<Word>();
		if(genders==null) return genderList;
		
		Set keyset = genders.keySet();
		Iterator it = keyset.iterator();
		while(it.hasNext()){
		  String key = (String)it.next();
		  Integer num = (Integer)genders.get(key);
		  Word word = new Word(key,num);
		  genderList.add(word);
		}
		wordComparator comparator = new wordComparator();
		Collections.sort(genderList, comparator);
		
		return genderList;
	}
	
	
	public HashSet getAuthors() {
		return authors;
	}

	public void setAuthors(HashSet authors) {
		this.authors = authors;
	}

	public float getAverageRank() {
		return averageRank;
	}

	public void setAverageRank(float averageRank) {
		this.averageRank = averageRank;
	}

	public String getBurnerUrl() {
		return burnerUrl;
	}

	public void setBurnerUrl(String burnerUrl) {
		this.burnerUrl = burnerUrl;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public HashMap getFeedClazz() {
		return feedClazz;
	}

	public void setFeedClazz(HashMap feedClazz) {
		this.feedClazz = feedClazz;
	}

	public HashMap getFeedKeyWords() {
		return feedKeyWords;
	}

	public void setFeedKeyWords(HashMap feedKeyWords) {
		this.feedKeyWords = feedKeyWords;
	}

	public float getFeedRank() {
		return feedRank;
	}

	public void setFeedRank(float feedRank) {
		this.feedRank = feedRank;
	}

	public String getFeedskyName() {
		return feedskyName;
	}

	public void setFeedskyName(String feedskyName) {
		this.feedskyName = feedskyName;
	}

	public String getFeedTitle() {
		return feedTitle;
	}

	public void setFeedTitle(String feedTitle) {
		this.feedTitle = feedTitle;
	}

	public HashMap getGenders() {
		return genders;
	}

	public void setGenders(HashMap genders) {
		this.genders = genders;
	}

	public int getItemNum() {
		return itemNum;
	}

	public void setItemNum(int itemNum) {
		this.itemNum = itemNum;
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

	public String getSrcUrl() {
		return srcUrl;
	}

	public void setSrcUrl(String srcUrl) {
		this.srcUrl = srcUrl;
	}

	public int getImagesize() {
		return imagesize;
	}

	public void setImagesize(int imagesize) {
		this.imagesize = imagesize;
	}

	public int getMediasize() {
		return mediasize;
	}

	public void setMediasize(int mediasize) {
		this.mediasize = mediasize;
	}

	public String getRssType() {
		return rssType;
	}

	public void setRssType(String rssType) {
		this.rssType = rssType;
	}
	
}
class wordComparator implements Comparator {

	public int compare(Object o1, Object o2) {
		Word t1 = (Word) o1;
		Word t2 = (Word) o2;
		if (t1.freq < t2.freq)
			return 1;
		else
			return 0;
	}
}
