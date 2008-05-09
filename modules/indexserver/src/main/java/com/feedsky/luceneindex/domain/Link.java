package com.feedsky.luceneindex.domain;

import java.io.Serializable;

public class Link implements Serializable{
	 private String blogSite;
	 private String pageLink;
	 private String pageToLink;
	 private String title;
	 private String linkType;
	 
	public String getBlogSite() {
		return blogSite;
	}
	public void setBlogSite(String blogSite) {
		this.blogSite = blogSite;
	}
	public String getLinkType() {
		return linkType;
	}
	public void setLinkType(String linkType) {
		this.linkType = linkType;
	}
	public String getPageLink() {
		return pageLink;
	}
	public void setPageLink(String pageLink) {
		this.pageLink = pageLink;
	}
	public String getPageToLink() {
		return pageToLink;
	}
	public void setPageToLink(String pageToLink) {
		this.pageToLink = pageToLink;
	}
	public String getTitle() {
		return title;
	}
	public void setTitle(String title) {
		this.title = title;
	}
	 
	 
}
