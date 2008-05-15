package com.feedsky.luceneindex.domain;

import java.io.Serializable;

public final class IndexFeed implements Serializable
{
    public long feedId;

    public String alias;

    public String feedTitle;

    public String feedLink;

    public String feedUpdated;
    
    public String version;
    
    public String feedMd5;
    
    public IndexFeed()
    {
    }
    
    
	public String getFeedMd5() {
		return feedMd5;
	}


	public void setFeedMd5(String feedMd5) {
		this.feedMd5 = feedMd5;
	}


	public String getAlias() {
		return alias;
	}

	public void setAlias(String alias) {
		this.alias = alias;
	}

	public long getFeedId() {
		return feedId;
	}

	public void setFeedId(long feedId) {
		this.feedId = feedId;
	}

	public String getFeedLink() {
		return feedLink;
	}

	public void setFeedLink(String feedLink) {
		this.feedLink = feedLink;
	}

	public String getFeedTitle() {
		return feedTitle;
	}

	public void setFeedTitle(String feedTitle) {
		this.feedTitle = feedTitle;
	}

	public String getFeedUpdated() {
		return feedUpdated;
	}

	public void setFeedUpdated(String feedUpdated) {
		this.feedUpdated = feedUpdated;
	}

	public String getVersion() {
		return version;
	}

	public void setVersion(String version) {
		this.version = version;
	}    
}

/*package com.feedsky.luceneindex.domain;

import java.io.Serializable;

public final class IndexFeed
    implements Serializable
{

    public IndexFeed()
    {
    }

    public String getAlias()
    {
        return alias;
    }

    public void setAlias(String alias)
    {
        this.alias = alias;
    }

    public long getFeedId()
    {
        return feedId;
    }

    public void setFeedId(long feedId)
    {
        this.feedId = feedId;
    }

    public String getFeedLink()
    {
        return feedLink;
    }

    public void setFeedLink(String feedLink)
    {
        this.feedLink = feedLink;
    }

    public String getFeedTitle()
    {
        return feedTitle;
    }

    public void setFeedTitle(String feedTitle)
    {
        this.feedTitle = feedTitle;
    }

    public String getFeedUpdated()
    {
        return feedUpdated;
    }

    public void setFeedUpdated(String feedUpdated)
    {
        this.feedUpdated = feedUpdated;
    }

    public long feedId;
    public String alias;
    public String feedTitle;
    public String feedLink;
    public String feedUpdated;
}*/