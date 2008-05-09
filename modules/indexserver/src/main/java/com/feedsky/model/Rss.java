package com.feedsky.model;

public class Rss {
	private Long rssId;
	private String title;
	private String rssLink;
	private String rssLinkMd5;
	private String link;
	private String linkMd5;
	private String site;
	private String rssType;
	private Integer crawlerLevel;
	private String description;
	private Integer updates;
	private String lang;
	private String tags;
	private String img;
	private String friends;
	private String clazz; // <IT 教育 法制>
	private String clazzs;
	private String gender;
	private Float rssRank;
	private Float pagerank;
	private Integer age;
	private Integer isActive;
	private String contact;
	private String addr;
	private String updataTime;
	private String createTime;
	private Integer girl;
	private Integer boy;
	private String state; //处理状态
	
	public Rss() {
		super();
	}

	
	public String getState() {
		return state;
	}

	public void setState(String state) {
		this.state = state;
	}
	
	public String getAddr() {
		return addr;
	}

	public void setAddr(String addr) {
		this.addr = addr;
	}



	public Integer getAge() {
		return age;
	}

	public void setAge(Integer age) {
		this.age = age;
	}

	public Integer getBoy() {
		return boy;
	}

	public void setBoy(Integer boy) {
		this.boy = boy;
	}

	public String getClazz() {
		return clazz;
	}

	public void setClazz(String clazz) {
		this.clazz = clazz;
	}

	public String getClazzs() {
		return clazzs;
	}

	public void setClazzs(String clazzs) {
		this.clazzs = clazzs;
	}

	public String getContact() {
		return contact;
	}

	public void setContact(String contact) {
		this.contact = contact;
	}

	public Integer getCrawlerLevel() {
		return crawlerLevel;
	}

	public void setCrawlerLevel(Integer crawlerLevel) {
		this.crawlerLevel = crawlerLevel;
	}

	public String getCreateTime() {
		return createTime;
	}

	public void setCreateTime(String createTime) {
		this.createTime = createTime;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getFriends() {
		return friends;
	}

	public void setFriends(String friends) {
		this.friends = friends;
	}

	public String getGender() {
		return gender;
	}

	public void setGender(String gender) {
		this.gender = gender;
	}

	public Integer getGirl() {
		return girl;
	}

	public void setGirl(Integer girl) {
		this.girl = girl;
	}

	public String getImg() {
		return img;
	}

	public void setImg(String img) {
		this.img = img;
	}

	public Integer getIsActive() {
		return isActive;
	}

	public void setIsActive(Integer isActive) {
		this.isActive = isActive;
	}

	public String getLang() {
		return lang;
	}

	public void setLang(String lang) {
		this.lang = lang;
	}

	public String getLink() {
		return link;
	}

	public void setLink(String link) {
		this.link = link;
	}

	public String getLinkMd5() {
		return linkMd5;
	}

	public void setLinkMd5(String linkMd5) {
		this.linkMd5 = linkMd5;
	}

	public Float getPagerank() {
		return pagerank;
	}

	public void setPagerank(Float pagerank) {
		this.pagerank = pagerank;
	}

	public Long getRssId() {
		return rssId;
	}

	public void setRssId(Long rssId) {
		this.rssId = rssId;
	}

	public String getRssLink() {
		return rssLink;
	}

	public void setRssLink(String rssLink) {
		this.rssLink = rssLink;
	}

	public String getRssLinkMd5() {
		return rssLinkMd5;
	}

	public void setRssLinkMd5(String rssLinkMd5) {
		this.rssLinkMd5 = rssLinkMd5;
	}

	public Float getRssRank() {
		return rssRank;
	}

	public void setRssRank(Float rssRank) {
		this.rssRank = rssRank;
	}

	public String getRssType() {
		return rssType;
	}

	public void setRssType(String rssType) {
		this.rssType = rssType;
	}

	public String getSite() {
		return site;
	}

	public void setSite(String site) {
		this.site = site;
	}

	public String getTags() {
		return tags;
	}

	public void setTags(String tags) {
		this.tags = tags;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getUpdataTime() {
		return updataTime;
	}

	public void setUpdataTime(String updataTime) {
		this.updataTime = updataTime;
	}

	public Integer getUpdates() {
		return updates;
	}

	public void setUpdates(Integer updates) {
		this.updates = updates;
	}

	@Override
	public int hashCode() {
		final int PRIME = 31;
		int result = 1;
		result = PRIME * result + ((rssId == null) ? 0 : rssId.hashCode());
		result = PRIME * result + ((rssLink == null) ? 0 : rssLink.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		final Rss other = (Rss) obj;
		if (rssId == null) {
			if (other.rssId != null)
				return false;
		} else if (!rssId.equals(other.rssId))
			return false;
		if (rssLink == null) {
			if (other.rssLink != null)
				return false;
		} else if (!rssLink.equals(other.rssLink))
			return false;
		return true;
	}

}
