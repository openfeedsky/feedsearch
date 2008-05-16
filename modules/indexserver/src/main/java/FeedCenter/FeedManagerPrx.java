// **********************************************************************
//
// Copyright (c) 2003-2006 ZeroC, Inc. All rights reserved.
//
// This copy of Ice is licensed to you under the terms described in the
// ICE_LICENSE file included in this distribution.
//
// **********************************************************************

// Ice version 3.1.1

package FeedCenter;

public interface FeedManagerPrx extends Ice.ObjectPrx
{
    public int addFeed(Feed newFeed)
	throws FeedCenterError;
    public int addFeed(Feed newFeed, java.util.Map __ctx)
	throws FeedCenterError;

    public void removeFeed(int fid)
	throws FeedCenterError;
    public void removeFeed(int fid, java.util.Map __ctx)
	throws FeedCenterError;

    public void modifyFeed(int fid, String key, String value)
	throws FeedCenterError;
    public void modifyFeed(int fid, String key, String value, java.util.Map __ctx)
	throws FeedCenterError;

    public int addSource(Source newSource)
	throws FeedCenterError;
    public int addSource(Source newSource, java.util.Map __ctx)
	throws FeedCenterError;

    public void removeSource(int sid)
	throws FeedCenterError;
    public void removeSource(int sid, java.util.Map __ctx)
	throws FeedCenterError;

    public void modifySource(int sid, String key, String value)
	throws FeedCenterError;
    public void modifySource(int sid, String key, String value, java.util.Map __ctx)
	throws FeedCenterError;

    public void associate(int sid, int fid)
	throws FeedCenterError;
    public void associate(int sid, int fid, java.util.Map __ctx)
	throws FeedCenterError;

    public void dissociate(int sid, int fid)
	throws FeedCenterError;
    public void dissociate(int sid, int fid, java.util.Map __ctx)
	throws FeedCenterError;

    public Feed[] findFeeds(String key, String value)
	throws FeedCenterError;
    public Feed[] findFeeds(String key, String value, java.util.Map __ctx)
	throws FeedCenterError;

    public Feed[] findFeedsBySource(String key, String value)
	throws FeedCenterError;
    public Feed[] findFeedsBySource(String key, String value, java.util.Map __ctx)
	throws FeedCenterError;

    public Source[] findSources(String key, String value)
	throws FeedCenterError;
    public Source[] findSources(String key, String value, java.util.Map __ctx)
	throws FeedCenterError;

    public Source[] findSourcesByFeed(String key, String value)
	throws FeedCenterError;
    public Source[] findSourcesByFeed(String key, String value, java.util.Map __ctx)
	throws FeedCenterError;

    public Source[] getRecentSources(int sinceSid)
	throws FeedCenterError;
    public Source[] getRecentSources(int sinceSid, java.util.Map __ctx)
	throws FeedCenterError;

    public Feed[] getFeedsBySourceId(int sid)
	throws FeedCenterError;
    public Feed[] getFeedsBySourceId(int sid, java.util.Map __ctx)
	throws FeedCenterError;

    public String getFeedConfigByFeedId(int fid)
	throws FeedCenterError;
    public String getFeedConfigByFeedId(int fid, java.util.Map __ctx)
	throws FeedCenterError;

    public String getFeedConfigByFeedUri(String furi)
	throws FeedCenterError;
    public String getFeedConfigByFeedUri(String furi, java.util.Map __ctx)
	throws FeedCenterError;

    public void addFeedConfig(String config, String feedUri, String[] urls, int createDate, String createUserName);
    public void addFeedConfig(String config, String feedUri, String[] urls, int createDate, String createUserName, java.util.Map __ctx);

    public void modifyFeedConfig(String feedUri, String[] urls, String config, int updateDate);
    public void modifyFeedConfig(String feedUri, String[] urls, String config, int updateDate, java.util.Map __ctx);

    public void removeFeedConfig(String feedUri);
    public void removeFeedConfig(String feedUri, java.util.Map __ctx);
}
