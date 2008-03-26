package com.feedsky.classify.domain;
/*
 * @author <a href="mailto:ttitfly@gmail.com">mahaibo</a>
 */
public class ItemClassify {

	public Long id;
	public Long itemId;
	public String itemLink;
	public String itemTitle;
	public Long feedId;
	public String clazzCode;
	public String clazzChinese;
	public Float score;
	public String time;
	
	public String clazzInfo;
	
	public String getClazzChinese() {
		return clazzChinese;
	}
	public void setClazzChinese(String clazzChinese) {
		this.clazzChinese = clazzChinese;
	}
	public String getClazzCode() {
		return clazzCode;
	}
	public void setClazzCode(String clazzCode) {
		this.clazzCode = clazzCode;
	}
	public Long getFeedId() {
		return feedId;
	}
	public void setFeedId(Long feedId) {
		this.feedId = feedId;
	}
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public Long getItemId() {
		return itemId;
	}
	public void setItemId(Long itemId) {
		this.itemId = itemId;
	}
	public String getItemLink() {
		return itemLink;
	}
	public void setItemLink(String itemLink) {
		this.itemLink = itemLink;
	}
	public String getItemTitle() {
		return itemTitle;
	}
	public void setItemTitle(String itemTitle) {
		this.itemTitle = itemTitle;
	}
	public Float getScore() {
		return score;
	}
	public void setScore(Float score) {
		this.score = score;
	}
	public String getTime() {
		return time;
	}
	public void setTime(String time) {
		this.time = time;
	}
	public String getClazzInfo() {
		return clazzInfo;
	}
	public void setClazzInfo(String clazzInfo) {
		this.clazzInfo = clazzInfo;
	}
	
	
	
}
