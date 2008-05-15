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

public interface _FeedManagerOperationsNC
{
    int addFeed(Feed newFeed)
	throws FeedCenterError;

    void removeFeed(int fid)
	throws FeedCenterError;

    void modifyFeed(int fid, String key, String value)
	throws FeedCenterError;

    int addSource(Source newSource)
	throws FeedCenterError;

    void removeSource(int sid)
	throws FeedCenterError;

    void modifySource(int sid, String key, String value)
	throws FeedCenterError;

    void associate(int sid, int fid)
	throws FeedCenterError;

    void dissociate(int sid, int fid)
	throws FeedCenterError;

    Feed[] findFeeds(String key, String value)
	throws FeedCenterError;

    Feed[] findFeedsBySource(String key, String value)
	throws FeedCenterError;

    Source[] findSources(String key, String value)
	throws FeedCenterError;

    Source[] findSourcesByFeed(String key, String value)
	throws FeedCenterError;

    Source[] getRecentSources(int sinceSid)
	throws FeedCenterError;

    Feed[] getFeedsBySourceId(int sid)
	throws FeedCenterError;

    String getFeedConfigByFeedId(int fid)
	throws FeedCenterError;

    String getFeedConfigByFeedUri(String furi)
	throws FeedCenterError;

    void addFeedConfig(String config, String feedUri, String[] urls, int createDate, String createUserName);

    void modifyFeedConfig(String feedUri, String[] urls, String config, int updateDate);

    void removeFeedConfig(String feedUri);
}
