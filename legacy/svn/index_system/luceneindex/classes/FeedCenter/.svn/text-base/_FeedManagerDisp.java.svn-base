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

public abstract class _FeedManagerDisp extends Ice.ObjectImpl implements FeedManager
{
    protected void
    ice_copyStateFrom(Ice.Object __obj)
	throws java.lang.CloneNotSupportedException
    {
	throw new java.lang.CloneNotSupportedException();
    }

    public static final String[] __ids =
    {
	"::FeedCenter::FeedManager",
	"::Ice::Object"
    };

    public boolean
    ice_isA(String s)
    {
	return java.util.Arrays.binarySearch(__ids, s) >= 0;
    }

    public boolean
    ice_isA(String s, Ice.Current __current)
    {
	return java.util.Arrays.binarySearch(__ids, s) >= 0;
    }

    public String[]
    ice_ids()
    {
	return __ids;
    }

    public String[]
    ice_ids(Ice.Current __current)
    {
	return __ids;
    }

    public String
    ice_id()
    {
	return __ids[0];
    }

    public String
    ice_id(Ice.Current __current)
    {
	return __ids[0];
    }

    public static String
    ice_staticId()
    {
	return __ids[0];
    }

    public final int
    addFeed(Feed newFeed)
	throws FeedCenterError
    {
	return addFeed(newFeed, null);
    }

    public final void
    addFeedConfig(String config, String feedUri, String[] urls, int createDate, String createUserName)
    {
	addFeedConfig(config, feedUri, urls, createDate, createUserName, null);
    }

    public final int
    addSource(Source newSource)
	throws FeedCenterError
    {
	return addSource(newSource, null);
    }

    public final void
    associate(int sid, int fid)
	throws FeedCenterError
    {
	associate(sid, fid, null);
    }

    public final void
    dissociate(int sid, int fid)
	throws FeedCenterError
    {
	dissociate(sid, fid, null);
    }

    public final Feed[]
    findFeeds(String key, String value)
	throws FeedCenterError
    {
	return findFeeds(key, value, null);
    }

    public final Feed[]
    findFeedsBySource(String key, String value)
	throws FeedCenterError
    {
	return findFeedsBySource(key, value, null);
    }

    public final Source[]
    findSources(String key, String value)
	throws FeedCenterError
    {
	return findSources(key, value, null);
    }

    public final Source[]
    findSourcesByFeed(String key, String value)
	throws FeedCenterError
    {
	return findSourcesByFeed(key, value, null);
    }

    public final String
    getFeedConfigByFeedId(int fid)
	throws FeedCenterError
    {
	return getFeedConfigByFeedId(fid, null);
    }

    public final String
    getFeedConfigByFeedUri(String furi)
	throws FeedCenterError
    {
	return getFeedConfigByFeedUri(furi, null);
    }

    public final Feed[]
    getFeedsBySourceId(int sid)
	throws FeedCenterError
    {
	return getFeedsBySourceId(sid, null);
    }

    public final Source[]
    getRecentSources(int sinceSid)
	throws FeedCenterError
    {
	return getRecentSources(sinceSid, null);
    }

    public final void
    modifyFeed(int fid, String key, String value)
	throws FeedCenterError
    {
	modifyFeed(fid, key, value, null);
    }

    public final void
    modifyFeedConfig(String feedUri, String[] urls, String config, int updateDate)
    {
	modifyFeedConfig(feedUri, urls, config, updateDate, null);
    }

    public final void
    modifySource(int sid, String key, String value)
	throws FeedCenterError
    {
	modifySource(sid, key, value, null);
    }

    public final void
    removeFeed(int fid)
	throws FeedCenterError
    {
	removeFeed(fid, null);
    }

    public final void
    removeFeedConfig(String feedUri)
    {
	removeFeedConfig(feedUri, null);
    }

    public final void
    removeSource(int sid)
	throws FeedCenterError
    {
	removeSource(sid, null);
    }

    public static IceInternal.DispatchStatus
    ___addFeed(FeedManager __obj, IceInternal.Incoming __inS, Ice.Current __current)
    {
	__checkMode(Ice.OperationMode.Normal, __current.mode);
	IceInternal.BasicStream __is = __inS.is();
	IceInternal.BasicStream __os = __inS.os();
	Feed newFeed;
	newFeed = new Feed();
	newFeed.__read(__is);
	try
	{
	    int __ret = __obj.addFeed(newFeed, __current);
	    __os.writeInt(__ret);
	    return IceInternal.DispatchStatus.DispatchOK;
	}
	catch(FeedCenterError ex)
	{
	    __os.writeUserException(ex);
	    return IceInternal.DispatchStatus.DispatchUserException;
	}
    }

    public static IceInternal.DispatchStatus
    ___removeFeed(FeedManager __obj, IceInternal.Incoming __inS, Ice.Current __current)
    {
	__checkMode(Ice.OperationMode.Normal, __current.mode);
	IceInternal.BasicStream __is = __inS.is();
	IceInternal.BasicStream __os = __inS.os();
	int fid;
	fid = __is.readInt();
	try
	{
	    __obj.removeFeed(fid, __current);
	    return IceInternal.DispatchStatus.DispatchOK;
	}
	catch(FeedCenterError ex)
	{
	    __os.writeUserException(ex);
	    return IceInternal.DispatchStatus.DispatchUserException;
	}
    }

    public static IceInternal.DispatchStatus
    ___modifyFeed(FeedManager __obj, IceInternal.Incoming __inS, Ice.Current __current)
    {
	__checkMode(Ice.OperationMode.Normal, __current.mode);
	IceInternal.BasicStream __is = __inS.is();
	IceInternal.BasicStream __os = __inS.os();
	int fid;
	fid = __is.readInt();
	String key;
	key = __is.readString();
	String value;
	value = __is.readString();
	try
	{
	    __obj.modifyFeed(fid, key, value, __current);
	    return IceInternal.DispatchStatus.DispatchOK;
	}
	catch(FeedCenterError ex)
	{
	    __os.writeUserException(ex);
	    return IceInternal.DispatchStatus.DispatchUserException;
	}
    }

    public static IceInternal.DispatchStatus
    ___addSource(FeedManager __obj, IceInternal.Incoming __inS, Ice.Current __current)
    {
	__checkMode(Ice.OperationMode.Normal, __current.mode);
	IceInternal.BasicStream __is = __inS.is();
	IceInternal.BasicStream __os = __inS.os();
	Source newSource;
	newSource = new Source();
	newSource.__read(__is);
	try
	{
	    int __ret = __obj.addSource(newSource, __current);
	    __os.writeInt(__ret);
	    return IceInternal.DispatchStatus.DispatchOK;
	}
	catch(FeedCenterError ex)
	{
	    __os.writeUserException(ex);
	    return IceInternal.DispatchStatus.DispatchUserException;
	}
    }

    public static IceInternal.DispatchStatus
    ___removeSource(FeedManager __obj, IceInternal.Incoming __inS, Ice.Current __current)
    {
	__checkMode(Ice.OperationMode.Normal, __current.mode);
	IceInternal.BasicStream __is = __inS.is();
	IceInternal.BasicStream __os = __inS.os();
	int sid;
	sid = __is.readInt();
	try
	{
	    __obj.removeSource(sid, __current);
	    return IceInternal.DispatchStatus.DispatchOK;
	}
	catch(FeedCenterError ex)
	{
	    __os.writeUserException(ex);
	    return IceInternal.DispatchStatus.DispatchUserException;
	}
    }

    public static IceInternal.DispatchStatus
    ___modifySource(FeedManager __obj, IceInternal.Incoming __inS, Ice.Current __current)
    {
	__checkMode(Ice.OperationMode.Normal, __current.mode);
	IceInternal.BasicStream __is = __inS.is();
	IceInternal.BasicStream __os = __inS.os();
	int sid;
	sid = __is.readInt();
	String key;
	key = __is.readString();
	String value;
	value = __is.readString();
	try
	{
	    __obj.modifySource(sid, key, value, __current);
	    return IceInternal.DispatchStatus.DispatchOK;
	}
	catch(FeedCenterError ex)
	{
	    __os.writeUserException(ex);
	    return IceInternal.DispatchStatus.DispatchUserException;
	}
    }

    public static IceInternal.DispatchStatus
    ___associate(FeedManager __obj, IceInternal.Incoming __inS, Ice.Current __current)
    {
	__checkMode(Ice.OperationMode.Normal, __current.mode);
	IceInternal.BasicStream __is = __inS.is();
	IceInternal.BasicStream __os = __inS.os();
	int sid;
	sid = __is.readInt();
	int fid;
	fid = __is.readInt();
	try
	{
	    __obj.associate(sid, fid, __current);
	    return IceInternal.DispatchStatus.DispatchOK;
	}
	catch(FeedCenterError ex)
	{
	    __os.writeUserException(ex);
	    return IceInternal.DispatchStatus.DispatchUserException;
	}
    }

    public static IceInternal.DispatchStatus
    ___dissociate(FeedManager __obj, IceInternal.Incoming __inS, Ice.Current __current)
    {
	__checkMode(Ice.OperationMode.Normal, __current.mode);
	IceInternal.BasicStream __is = __inS.is();
	IceInternal.BasicStream __os = __inS.os();
	int sid;
	sid = __is.readInt();
	int fid;
	fid = __is.readInt();
	try
	{
	    __obj.dissociate(sid, fid, __current);
	    return IceInternal.DispatchStatus.DispatchOK;
	}
	catch(FeedCenterError ex)
	{
	    __os.writeUserException(ex);
	    return IceInternal.DispatchStatus.DispatchUserException;
	}
    }

    public static IceInternal.DispatchStatus
    ___findFeeds(FeedManager __obj, IceInternal.Incoming __inS, Ice.Current __current)
    {
	__checkMode(Ice.OperationMode.Normal, __current.mode);
	IceInternal.BasicStream __is = __inS.is();
	IceInternal.BasicStream __os = __inS.os();
	String key;
	key = __is.readString();
	String value;
	value = __is.readString();
	try
	{
	    Feed[] __ret = __obj.findFeeds(key, value, __current);
	    FeedListHelper.write(__os, __ret);
	    return IceInternal.DispatchStatus.DispatchOK;
	}
	catch(FeedCenterError ex)
	{
	    __os.writeUserException(ex);
	    return IceInternal.DispatchStatus.DispatchUserException;
	}
    }

    public static IceInternal.DispatchStatus
    ___findFeedsBySource(FeedManager __obj, IceInternal.Incoming __inS, Ice.Current __current)
    {
	__checkMode(Ice.OperationMode.Normal, __current.mode);
	IceInternal.BasicStream __is = __inS.is();
	IceInternal.BasicStream __os = __inS.os();
	String key;
	key = __is.readString();
	String value;
	value = __is.readString();
	try
	{
	    Feed[] __ret = __obj.findFeedsBySource(key, value, __current);
	    FeedListHelper.write(__os, __ret);
	    return IceInternal.DispatchStatus.DispatchOK;
	}
	catch(FeedCenterError ex)
	{
	    __os.writeUserException(ex);
	    return IceInternal.DispatchStatus.DispatchUserException;
	}
    }

    public static IceInternal.DispatchStatus
    ___findSources(FeedManager __obj, IceInternal.Incoming __inS, Ice.Current __current)
    {
	__checkMode(Ice.OperationMode.Normal, __current.mode);
	IceInternal.BasicStream __is = __inS.is();
	IceInternal.BasicStream __os = __inS.os();
	String key;
	key = __is.readString();
	String value;
	value = __is.readString();
	try
	{
	    Source[] __ret = __obj.findSources(key, value, __current);
	    SourceListHelper.write(__os, __ret);
	    return IceInternal.DispatchStatus.DispatchOK;
	}
	catch(FeedCenterError ex)
	{
	    __os.writeUserException(ex);
	    return IceInternal.DispatchStatus.DispatchUserException;
	}
    }

    public static IceInternal.DispatchStatus
    ___findSourcesByFeed(FeedManager __obj, IceInternal.Incoming __inS, Ice.Current __current)
    {
	__checkMode(Ice.OperationMode.Normal, __current.mode);
	IceInternal.BasicStream __is = __inS.is();
	IceInternal.BasicStream __os = __inS.os();
	String key;
	key = __is.readString();
	String value;
	value = __is.readString();
	try
	{
	    Source[] __ret = __obj.findSourcesByFeed(key, value, __current);
	    SourceListHelper.write(__os, __ret);
	    return IceInternal.DispatchStatus.DispatchOK;
	}
	catch(FeedCenterError ex)
	{
	    __os.writeUserException(ex);
	    return IceInternal.DispatchStatus.DispatchUserException;
	}
    }

    public static IceInternal.DispatchStatus
    ___getRecentSources(FeedManager __obj, IceInternal.Incoming __inS, Ice.Current __current)
    {
	__checkMode(Ice.OperationMode.Normal, __current.mode);
	IceInternal.BasicStream __is = __inS.is();
	IceInternal.BasicStream __os = __inS.os();
	int sinceSid;
	sinceSid = __is.readInt();
	try
	{
	    Source[] __ret = __obj.getRecentSources(sinceSid, __current);
	    SourceListHelper.write(__os, __ret);
	    return IceInternal.DispatchStatus.DispatchOK;
	}
	catch(FeedCenterError ex)
	{
	    __os.writeUserException(ex);
	    return IceInternal.DispatchStatus.DispatchUserException;
	}
    }

    public static IceInternal.DispatchStatus
    ___getFeedsBySourceId(FeedManager __obj, IceInternal.Incoming __inS, Ice.Current __current)
    {
	__checkMode(Ice.OperationMode.Normal, __current.mode);
	IceInternal.BasicStream __is = __inS.is();
	IceInternal.BasicStream __os = __inS.os();
	int sid;
	sid = __is.readInt();
	try
	{
	    Feed[] __ret = __obj.getFeedsBySourceId(sid, __current);
	    FeedListHelper.write(__os, __ret);
	    return IceInternal.DispatchStatus.DispatchOK;
	}
	catch(FeedCenterError ex)
	{
	    __os.writeUserException(ex);
	    return IceInternal.DispatchStatus.DispatchUserException;
	}
    }

    public static IceInternal.DispatchStatus
    ___getFeedConfigByFeedId(FeedManager __obj, IceInternal.Incoming __inS, Ice.Current __current)
    {
	__checkMode(Ice.OperationMode.Normal, __current.mode);
	IceInternal.BasicStream __is = __inS.is();
	IceInternal.BasicStream __os = __inS.os();
	int fid;
	fid = __is.readInt();
	try
	{
	    String __ret = __obj.getFeedConfigByFeedId(fid, __current);
	    __os.writeString(__ret);
	    return IceInternal.DispatchStatus.DispatchOK;
	}
	catch(FeedCenterError ex)
	{
	    __os.writeUserException(ex);
	    return IceInternal.DispatchStatus.DispatchUserException;
	}
    }

    public static IceInternal.DispatchStatus
    ___getFeedConfigByFeedUri(FeedManager __obj, IceInternal.Incoming __inS, Ice.Current __current)
    {
	__checkMode(Ice.OperationMode.Normal, __current.mode);
	IceInternal.BasicStream __is = __inS.is();
	IceInternal.BasicStream __os = __inS.os();
	String furi;
	furi = __is.readString();
	try
	{
	    String __ret = __obj.getFeedConfigByFeedUri(furi, __current);
	    __os.writeString(__ret);
	    return IceInternal.DispatchStatus.DispatchOK;
	}
	catch(FeedCenterError ex)
	{
	    __os.writeUserException(ex);
	    return IceInternal.DispatchStatus.DispatchUserException;
	}
    }

    public static IceInternal.DispatchStatus
    ___addFeedConfig(FeedManager __obj, IceInternal.Incoming __inS, Ice.Current __current)
    {
	__checkMode(Ice.OperationMode.Normal, __current.mode);
	IceInternal.BasicStream __is = __inS.is();
	String config;
	config = __is.readString();
	String feedUri;
	feedUri = __is.readString();
	String[] urls;
	urls = UrlListHelper.read(__is);
	int createDate;
	createDate = __is.readInt();
	String createUserName;
	createUserName = __is.readString();
	__obj.addFeedConfig(config, feedUri, urls, createDate, createUserName, __current);
	return IceInternal.DispatchStatus.DispatchOK;
    }

    public static IceInternal.DispatchStatus
    ___modifyFeedConfig(FeedManager __obj, IceInternal.Incoming __inS, Ice.Current __current)
    {
	__checkMode(Ice.OperationMode.Normal, __current.mode);
	IceInternal.BasicStream __is = __inS.is();
	String feedUri;
	feedUri = __is.readString();
	String[] urls;
	urls = UrlListHelper.read(__is);
	String config;
	config = __is.readString();
	int updateDate;
	updateDate = __is.readInt();
	__obj.modifyFeedConfig(feedUri, urls, config, updateDate, __current);
	return IceInternal.DispatchStatus.DispatchOK;
    }

    public static IceInternal.DispatchStatus
    ___removeFeedConfig(FeedManager __obj, IceInternal.Incoming __inS, Ice.Current __current)
    {
	__checkMode(Ice.OperationMode.Normal, __current.mode);
	IceInternal.BasicStream __is = __inS.is();
	String feedUri;
	feedUri = __is.readString();
	__obj.removeFeedConfig(feedUri, __current);
	return IceInternal.DispatchStatus.DispatchOK;
    }

    private final static String[] __all =
    {
	"addFeed",
	"addFeedConfig",
	"addSource",
	"associate",
	"dissociate",
	"findFeeds",
	"findFeedsBySource",
	"findSources",
	"findSourcesByFeed",
	"getFeedConfigByFeedId",
	"getFeedConfigByFeedUri",
	"getFeedsBySourceId",
	"getRecentSources",
	"ice_id",
	"ice_ids",
	"ice_isA",
	"ice_ping",
	"modifyFeed",
	"modifyFeedConfig",
	"modifySource",
	"removeFeed",
	"removeFeedConfig",
	"removeSource"
    };

    public IceInternal.DispatchStatus
    __dispatch(IceInternal.Incoming in, Ice.Current __current)
    {
	int pos = java.util.Arrays.binarySearch(__all, __current.operation);
	if(pos < 0)
	{
	    return IceInternal.DispatchStatus.DispatchOperationNotExist;
	}

	switch(pos)
	{
	    case 0:
	    {
		return ___addFeed(this, in, __current);
	    }
	    case 1:
	    {
		return ___addFeedConfig(this, in, __current);
	    }
	    case 2:
	    {
		return ___addSource(this, in, __current);
	    }
	    case 3:
	    {
		return ___associate(this, in, __current);
	    }
	    case 4:
	    {
		return ___dissociate(this, in, __current);
	    }
	    case 5:
	    {
		return ___findFeeds(this, in, __current);
	    }
	    case 6:
	    {
		return ___findFeedsBySource(this, in, __current);
	    }
	    case 7:
	    {
		return ___findSources(this, in, __current);
	    }
	    case 8:
	    {
		return ___findSourcesByFeed(this, in, __current);
	    }
	    case 9:
	    {
		return ___getFeedConfigByFeedId(this, in, __current);
	    }
	    case 10:
	    {
		return ___getFeedConfigByFeedUri(this, in, __current);
	    }
	    case 11:
	    {
		return ___getFeedsBySourceId(this, in, __current);
	    }
	    case 12:
	    {
		return ___getRecentSources(this, in, __current);
	    }
	    case 13:
	    {
		return ___ice_id(this, in, __current);
	    }
	    case 14:
	    {
		return ___ice_ids(this, in, __current);
	    }
	    case 15:
	    {
		return ___ice_isA(this, in, __current);
	    }
	    case 16:
	    {
		return ___ice_ping(this, in, __current);
	    }
	    case 17:
	    {
		return ___modifyFeed(this, in, __current);
	    }
	    case 18:
	    {
		return ___modifyFeedConfig(this, in, __current);
	    }
	    case 19:
	    {
		return ___modifySource(this, in, __current);
	    }
	    case 20:
	    {
		return ___removeFeed(this, in, __current);
	    }
	    case 21:
	    {
		return ___removeFeedConfig(this, in, __current);
	    }
	    case 22:
	    {
		return ___removeSource(this, in, __current);
	    }
	}

	assert(false);
	return IceInternal.DispatchStatus.DispatchOperationNotExist;
    }
}
