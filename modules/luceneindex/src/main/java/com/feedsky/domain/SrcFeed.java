package com.feedsky.domain;

import java.io.Serializable;
import java.util.Date;

public class SrcFeed implements Serializable{

	private Long srcId;
	private String rawUrl;
	private String content;
	private String digest;
	private String lastModified;//通知burner时的时间
	
	private Date lastPubDate;//发布时间，数据库暂时没保存
	
	private byte [] bytes;
	private String encoding;
	private boolean isPing;
	private boolean isFeedsky;
	private boolean isCsdn;
	
	private Task task;
	private Detail result;
	

	
	public String getContent() {
		return content;
	}
	public void setContent(String content) {
		this.content = content;
	}
	public String getDigest() {
		return digest;
	}
	public void setDigest(String digest) {
		this.digest = digest;
	}
	public String getLastModified() {
		return lastModified;
	}
	public void setLastModified(String lastModified) {
		this.lastModified = lastModified;
	}
	public String getRawUrl() {
		return rawUrl;
	}
	public void setRawUrl(String rawUrl) {
		this.rawUrl = rawUrl;
	}
	public Long getSrcId() {
		return srcId;
	}
	public void setSrcId(Long srcId) {
		this.srcId = srcId;
	}
	
	
	public byte[] getBytes() {
		return bytes;
	}
	public void setBytes(byte[] bytes) {
		this.bytes = bytes;
	}
	public String getEncoding() {
		return encoding;
	}
	public void setEncoding(String encoding) {
		this.encoding = encoding;
	}
	public boolean isCsdn() {
		return isCsdn;
	}
	public void setCsdn(boolean isCsdn) {
		this.isCsdn = isCsdn;
	}
	public boolean isFeedsky() {
		return isFeedsky;
	}
	public void setFeedsky(boolean isFeedsky) {
		this.isFeedsky = isFeedsky;
	}
	public boolean isPing() {
		return isPing;
	}
	public void setPing(boolean isPing) {
		this.isPing = isPing;
	}
	public Date getLastPubDate() {
		return lastPubDate;
	}
	public void setLastPubDate(Date lastPubDate) {
		this.lastPubDate = lastPubDate;
	}
	public Detail getResult() {
		return result;
	}
	public void setResult(Detail result) {
		this.result = result;
	}
	public Task getTask() {
		return task;
	}
	public void setTask(Task task) {
		this.task = task;
	}
	
	
}
