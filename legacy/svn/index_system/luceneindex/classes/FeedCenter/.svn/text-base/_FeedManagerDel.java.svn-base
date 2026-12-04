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

public interface _FeedManagerDel extends Ice._ObjectDel
{
    int addFeed(Feed newFeed, java.util.Map __ctx)
	throws IceInternal.LocalExceptionWrapper,
	       FeedCenterError;

    void removeFeed(int fid, java.util.Map __ctx)
	throws IceInternal.LocalExceptionWrapper,
	       FeedCenterError;

    void modifyFeed(int fid, String key, String value, java.util.Map __ctx)
	throws IceInternal.LocalExceptionWrapper,
	       FeedCenterError;

    int addSource(Source newSource, java.util.Map __ctx)
	throws IceInternal.LocalExceptionWrapper,
	       FeedCenterError;

    void removeSource(int sid, java.util.Map __ctx)
	throws IceInternal.LocalExceptionWrapper,
	       FeedCenterError;

    void modifySource(int sid, String key, String value, java.util.Map __ctx)
	throws IceInternal.LocalExceptionWrapper,
	       FeedCenterError;

    void associate(int sid, int fid, java.util.Map __ctx)
	throws IceInternal.LocalExceptionWrapper,
	       FeedCenterError;

    void dissociate(int sid, int fid, java.util.Map __ctx)
	throws IceInternal.LocalExceptionWrapper,
	       FeedCenterError;

    Feed[] findFeeds(String key, String value, java.util.Map __ctx)
	throws IceInternal.LocalExceptionWrapper,
	       FeedCenterError;

    Feed[] findFeedsBySource(String key, String value, java.util.Map __ctx)
	throws IceInternal.LocalExceptionWrapper,
	       FeedCenterError;

    Source[] findSources(String key, String value, java.util.Map __ctx)
	throws IceInternal.LocalExceptionWrapper,
	       FeedCenterError;

    Source[] findSourcesByFeed(String key, String value, java.util.Map __ctx)
	throws IceInternal.LocalExceptionWrapper,
	       FeedCenterError;

    Source[] getRecentSources(int sinceSid, java.util.Map __ctx)
	throws IceInternal.LocalExceptionWrapper,
	       FeedCenterError;

    Feed[] getFeedsBySourceId(int sid, java.util.Map __ctx)
	throws IceInternal.LocalExceptionWrapper,
	       FeedCenterError;

    String getFeedConfigByFeedId(int fid, java.util.Map __ctx)
	throws IceInternal.LocalExceptionWrapper,
	       FeedCenterError;

    String getFeedConfigByFeedUri(String furi, java.util.Map __ctx)
	throws IceInternal.LocalExceptionWrapper,
	       FeedCenterError;

    void addFeedConfig(String config, String feedUri, String[] urls, int createDate, String createUserName, java.util.Map __ctx)
	throws IceInternal.LocalExceptionWrapper;

    void modifyFeedConfig(String feedUri, String[] urls, String config, int updateDate, java.util.Map __ctx)
	throws IceInternal.LocalExceptionWrapper;

    void removeFeedConfig(String feedUri, java.util.Map __ctx)
	throws IceInternal.LocalExceptionWrapper;
}
