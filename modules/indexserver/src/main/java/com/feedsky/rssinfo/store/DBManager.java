package com.feedsky.rssinfo.store;

import com.feedsky.model.Rss;

public interface DBManager {
	public String getRssTypeByFeedId(String feedId);
	public String getRssTypeByFeedUrl(String feedUrl);
	public boolean update(String feedId);
	
	public boolean insertRss(Rss rss);
	public boolean modifyRss(Rss rss);
}
