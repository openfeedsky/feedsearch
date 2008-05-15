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

public interface _FeedManagerOperations
{
    int addFeed(Feed newFeed, Ice.Current __current)
	throws FeedCenterError;

    void removeFeed(int fid, Ice.Current __current)
	throws FeedCenterError;

    void modifyFeed(int fid, String key, String value, Ice.Current __current)
	throws FeedCenterError;

    int addSource(Source newSource, Ice.Current __current)
	throws FeedCenterError;

    void removeSource(int sid, Ice.Current __current)
	throws FeedCenterError;

    void modifySource(int sid, String key, String value, Ice.Current __current)
	throws FeedCenterError;

    void associate(int sid, int fid, Ice.Current __current)
	throws FeedCenterError;

    void dissociate(int sid, int fid, Ice.Current __current)
	throws FeedCenterError;

    Feed[] findFeeds(String key, String value, Ice.Current __current)
	throws FeedCenterError;

    Feed[] findFeedsBySource(String key, String value, Ice.Current __current)
	throws FeedCenterError;

    Source[] findSources(String key, String value, Ice.Current __current)
	throws FeedCenterError;

    Source[] findSourcesByFeed(String key, String value, Ice.Current __current)
	throws FeedCenterError;

    Source[] getRecentSources(int sinceSid, Ice.Current __current)
	throws FeedCenterError;

    Feed[] getFeedsBySourceId(int sid, Ice.Current __current)
	throws FeedCenterError;

    String getFeedConfigByFeedId(int fid, Ice.Current __current)
	throws FeedCenterError;

    String getFeedConfigByFeedUri(String furi, Ice.Current __current)
	throws FeedCenterError;

    void addFeedConfig(String config, String feedUri, String[] urls, int createDate, String createUserName, Ice.Current __current);

    void modifyFeedConfig(String feedUri, String[] urls, String config, int updateDate, Ice.Current __current);

    void removeFeedConfig(String feedUri, Ice.Current __current);
}
