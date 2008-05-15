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

public final class FeedManagerPrxHelper extends Ice.ObjectPrxHelperBase implements FeedManagerPrx
{
    public int
    addFeed(Feed newFeed)
	throws FeedCenterError
    {
	return addFeed(newFeed, __defaultContext());
    }

    public int
    addFeed(Feed newFeed, java.util.Map __ctx)
	throws FeedCenterError
    {
	int __cnt = 0;
	while(true)
	{
	    try
	    {
		__checkTwowayOnly("addFeed");
		Ice._ObjectDel __delBase = __getDelegate();
		_FeedManagerDel __del = (_FeedManagerDel)__delBase;
		return __del.addFeed(newFeed, __ctx);
	    }
	    catch(IceInternal.LocalExceptionWrapper __ex)
	    {
		__handleExceptionWrapper(__ex);
	    }
	    catch(Ice.LocalException __ex)
	    {
		__cnt = __handleException(__ex, __cnt);
	    }
	}
    }

    public void
    addFeedConfig(String config, String feedUri, String[] urls, int createDate, String createUserName)
    {
	addFeedConfig(config, feedUri, urls, createDate, createUserName, __defaultContext());
    }

    public void
    addFeedConfig(String config, String feedUri, String[] urls, int createDate, String createUserName, java.util.Map __ctx)
    {
	int __cnt = 0;
	while(true)
	{
	    try
	    {
		Ice._ObjectDel __delBase = __getDelegate();
		_FeedManagerDel __del = (_FeedManagerDel)__delBase;
		__del.addFeedConfig(config, feedUri, urls, createDate, createUserName, __ctx);
		return;
	    }
	    catch(IceInternal.LocalExceptionWrapper __ex)
	    {
		__handleExceptionWrapper(__ex);
	    }
	    catch(Ice.LocalException __ex)
	    {
		__cnt = __handleException(__ex, __cnt);
	    }
	}
    }

    public int
    addSource(Source newSource)
	throws FeedCenterError
    {
	return addSource(newSource, __defaultContext());
    }

    public int
    addSource(Source newSource, java.util.Map __ctx)
	throws FeedCenterError
    {
	int __cnt = 0;
	while(true)
	{
	    try
	    {
		__checkTwowayOnly("addSource");
		Ice._ObjectDel __delBase = __getDelegate();
		_FeedManagerDel __del = (_FeedManagerDel)__delBase;
		return __del.addSource(newSource, __ctx);
	    }
	    catch(IceInternal.LocalExceptionWrapper __ex)
	    {
		__handleExceptionWrapper(__ex);
	    }
	    catch(Ice.LocalException __ex)
	    {
		__cnt = __handleException(__ex, __cnt);
	    }
	}
    }

    public void
    associate(int sid, int fid)
	throws FeedCenterError
    {
	associate(sid, fid, __defaultContext());
    }

    public void
    associate(int sid, int fid, java.util.Map __ctx)
	throws FeedCenterError
    {
	int __cnt = 0;
	while(true)
	{
	    try
	    {
		__checkTwowayOnly("associate");
		Ice._ObjectDel __delBase = __getDelegate();
		_FeedManagerDel __del = (_FeedManagerDel)__delBase;
		__del.associate(sid, fid, __ctx);
		return;
	    }
	    catch(IceInternal.LocalExceptionWrapper __ex)
	    {
		__handleExceptionWrapper(__ex);
	    }
	    catch(Ice.LocalException __ex)
	    {
		__cnt = __handleException(__ex, __cnt);
	    }
	}
    }

    public void
    dissociate(int sid, int fid)
	throws FeedCenterError
    {
	dissociate(sid, fid, __defaultContext());
    }

    public void
    dissociate(int sid, int fid, java.util.Map __ctx)
	throws FeedCenterError
    {
	int __cnt = 0;
	while(true)
	{
	    try
	    {
		__checkTwowayOnly("dissociate");
		Ice._ObjectDel __delBase = __getDelegate();
		_FeedManagerDel __del = (_FeedManagerDel)__delBase;
		__del.dissociate(sid, fid, __ctx);
		return;
	    }
	    catch(IceInternal.LocalExceptionWrapper __ex)
	    {
		__handleExceptionWrapper(__ex);
	    }
	    catch(Ice.LocalException __ex)
	    {
		__cnt = __handleException(__ex, __cnt);
	    }
	}
    }

    public Feed[]
    findFeeds(String key, String value)
	throws FeedCenterError
    {
	return findFeeds(key, value, __defaultContext());
    }

    public Feed[]
    findFeeds(String key, String value, java.util.Map __ctx)
	throws FeedCenterError
    {
	int __cnt = 0;
	while(true)
	{
	    try
	    {
		__checkTwowayOnly("findFeeds");
		Ice._ObjectDel __delBase = __getDelegate();
		_FeedManagerDel __del = (_FeedManagerDel)__delBase;
		return __del.findFeeds(key, value, __ctx);
	    }
	    catch(IceInternal.LocalExceptionWrapper __ex)
	    {
		__handleExceptionWrapper(__ex);
	    }
	    catch(Ice.LocalException __ex)
	    {
		__cnt = __handleException(__ex, __cnt);
	    }
	}
    }

    public Feed[]
    findFeedsBySource(String key, String value)
	throws FeedCenterError
    {
	return findFeedsBySource(key, value, __defaultContext());
    }

    public Feed[]
    findFeedsBySource(String key, String value, java.util.Map __ctx)
	throws FeedCenterError
    {
	int __cnt = 0;
	while(true)
	{
	    try
	    {
		__checkTwowayOnly("findFeedsBySource");
		Ice._ObjectDel __delBase = __getDelegate();
		_FeedManagerDel __del = (_FeedManagerDel)__delBase;
		return __del.findFeedsBySource(key, value, __ctx);
	    }
	    catch(IceInternal.LocalExceptionWrapper __ex)
	    {
		__handleExceptionWrapper(__ex);
	    }
	    catch(Ice.LocalException __ex)
	    {
		__cnt = __handleException(__ex, __cnt);
	    }
	}
    }

    public Source[]
    findSources(String key, String value)
	throws FeedCenterError
    {
	return findSources(key, value, __defaultContext());
    }

    public Source[]
    findSources(String key, String value, java.util.Map __ctx)
	throws FeedCenterError
    {
	int __cnt = 0;
	while(true)
	{
	    try
	    {
		__checkTwowayOnly("findSources");
		Ice._ObjectDel __delBase = __getDelegate();
		_FeedManagerDel __del = (_FeedManagerDel)__delBase;
		return __del.findSources(key, value, __ctx);
	    }
	    catch(IceInternal.LocalExceptionWrapper __ex)
	    {
		__handleExceptionWrapper(__ex);
	    }
	    catch(Ice.LocalException __ex)
	    {
		__cnt = __handleException(__ex, __cnt);
	    }
	}
    }

    public Source[]
    findSourcesByFeed(String key, String value)
	throws FeedCenterError
    {
	return findSourcesByFeed(key, value, __defaultContext());
    }

    public Source[]
    findSourcesByFeed(String key, String value, java.util.Map __ctx)
	throws FeedCenterError
    {
	int __cnt = 0;
	while(true)
	{
	    try
	    {
		__checkTwowayOnly("findSourcesByFeed");
		Ice._ObjectDel __delBase = __getDelegate();
		_FeedManagerDel __del = (_FeedManagerDel)__delBase;
		return __del.findSourcesByFeed(key, value, __ctx);
	    }
	    catch(IceInternal.LocalExceptionWrapper __ex)
	    {
		__handleExceptionWrapper(__ex);
	    }
	    catch(Ice.LocalException __ex)
	    {
		__cnt = __handleException(__ex, __cnt);
	    }
	}
    }

    public String
    getFeedConfigByFeedId(int fid)
	throws FeedCenterError
    {
	return getFeedConfigByFeedId(fid, __defaultContext());
    }

    public String
    getFeedConfigByFeedId(int fid, java.util.Map __ctx)
	throws FeedCenterError
    {
	int __cnt = 0;
	while(true)
	{
	    try
	    {
		__checkTwowayOnly("getFeedConfigByFeedId");
		Ice._ObjectDel __delBase = __getDelegate();
		_FeedManagerDel __del = (_FeedManagerDel)__delBase;
		return __del.getFeedConfigByFeedId(fid, __ctx);
	    }
	    catch(IceInternal.LocalExceptionWrapper __ex)
	    {
		__handleExceptionWrapper(__ex);
	    }
	    catch(Ice.LocalException __ex)
	    {
		__cnt = __handleException(__ex, __cnt);
	    }
	}
    }

    public String
    getFeedConfigByFeedUri(String furi)
	throws FeedCenterError
    {
	return getFeedConfigByFeedUri(furi, __defaultContext());
    }

    public String
    getFeedConfigByFeedUri(String furi, java.util.Map __ctx)
	throws FeedCenterError
    {
	int __cnt = 0;
	while(true)
	{
	    try
	    {
		__checkTwowayOnly("getFeedConfigByFeedUri");
		Ice._ObjectDel __delBase = __getDelegate();
		_FeedManagerDel __del = (_FeedManagerDel)__delBase;
		return __del.getFeedConfigByFeedUri(furi, __ctx);
	    }
	    catch(IceInternal.LocalExceptionWrapper __ex)
	    {
		__handleExceptionWrapper(__ex);
	    }
	    catch(Ice.LocalException __ex)
	    {
		__cnt = __handleException(__ex, __cnt);
	    }
	}
    }

    public Feed[]
    getFeedsBySourceId(int sid)
	throws FeedCenterError
    {
	return getFeedsBySourceId(sid, __defaultContext());
    }

    public Feed[]
    getFeedsBySourceId(int sid, java.util.Map __ctx)
	throws FeedCenterError
    {
	int __cnt = 0;
	while(true)
	{
	    try
	    {
		__checkTwowayOnly("getFeedsBySourceId");
		Ice._ObjectDel __delBase = __getDelegate();
		_FeedManagerDel __del = (_FeedManagerDel)__delBase;
		return __del.getFeedsBySourceId(sid, __ctx);
	    }
	    catch(IceInternal.LocalExceptionWrapper __ex)
	    {
		__handleExceptionWrapper(__ex);
	    }
	    catch(Ice.LocalException __ex)
	    {
		__cnt = __handleException(__ex, __cnt);
	    }
	}
    }

    public Source[]
    getRecentSources(int sinceSid)
	throws FeedCenterError
    {
	return getRecentSources(sinceSid, __defaultContext());
    }

    public Source[]
    getRecentSources(int sinceSid, java.util.Map __ctx)
	throws FeedCenterError
    {
	int __cnt = 0;
	while(true)
	{
	    try
	    {
		__checkTwowayOnly("getRecentSources");
		Ice._ObjectDel __delBase = __getDelegate();
		_FeedManagerDel __del = (_FeedManagerDel)__delBase;
		return __del.getRecentSources(sinceSid, __ctx);
	    }
	    catch(IceInternal.LocalExceptionWrapper __ex)
	    {
		__handleExceptionWrapper(__ex);
	    }
	    catch(Ice.LocalException __ex)
	    {
		__cnt = __handleException(__ex, __cnt);
	    }
	}
    }

    public void
    modifyFeed(int fid, String key, String value)
	throws FeedCenterError
    {
	modifyFeed(fid, key, value, __defaultContext());
    }

    public void
    modifyFeed(int fid, String key, String value, java.util.Map __ctx)
	throws FeedCenterError
    {
	int __cnt = 0;
	while(true)
	{
	    try
	    {
		__checkTwowayOnly("modifyFeed");
		Ice._ObjectDel __delBase = __getDelegate();
		_FeedManagerDel __del = (_FeedManagerDel)__delBase;
		__del.modifyFeed(fid, key, value, __ctx);
		return;
	    }
	    catch(IceInternal.LocalExceptionWrapper __ex)
	    {
		__handleExceptionWrapper(__ex);
	    }
	    catch(Ice.LocalException __ex)
	    {
		__cnt = __handleException(__ex, __cnt);
	    }
	}
    }

    public void
    modifyFeedConfig(String feedUri, String[] urls, String config, int updateDate)
    {
	modifyFeedConfig(feedUri, urls, config, updateDate, __defaultContext());
    }

    public void
    modifyFeedConfig(String feedUri, String[] urls, String config, int updateDate, java.util.Map __ctx)
    {
	int __cnt = 0;
	while(true)
	{
	    try
	    {
		Ice._ObjectDel __delBase = __getDelegate();
		_FeedManagerDel __del = (_FeedManagerDel)__delBase;
		__del.modifyFeedConfig(feedUri, urls, config, updateDate, __ctx);
		return;
	    }
	    catch(IceInternal.LocalExceptionWrapper __ex)
	    {
		__handleExceptionWrapper(__ex);
	    }
	    catch(Ice.LocalException __ex)
	    {
		__cnt = __handleException(__ex, __cnt);
	    }
	}
    }

    public void
    modifySource(int sid, String key, String value)
	throws FeedCenterError
    {
	modifySource(sid, key, value, __defaultContext());
    }

    public void
    modifySource(int sid, String key, String value, java.util.Map __ctx)
	throws FeedCenterError
    {
	int __cnt = 0;
	while(true)
	{
	    try
	    {
		__checkTwowayOnly("modifySource");
		Ice._ObjectDel __delBase = __getDelegate();
		_FeedManagerDel __del = (_FeedManagerDel)__delBase;
		__del.modifySource(sid, key, value, __ctx);
		return;
	    }
	    catch(IceInternal.LocalExceptionWrapper __ex)
	    {
		__handleExceptionWrapper(__ex);
	    }
	    catch(Ice.LocalException __ex)
	    {
		__cnt = __handleException(__ex, __cnt);
	    }
	}
    }

    public void
    removeFeed(int fid)
	throws FeedCenterError
    {
	removeFeed(fid, __defaultContext());
    }

    public void
    removeFeed(int fid, java.util.Map __ctx)
	throws FeedCenterError
    {
	int __cnt = 0;
	while(true)
	{
	    try
	    {
		__checkTwowayOnly("removeFeed");
		Ice._ObjectDel __delBase = __getDelegate();
		_FeedManagerDel __del = (_FeedManagerDel)__delBase;
		__del.removeFeed(fid, __ctx);
		return;
	    }
	    catch(IceInternal.LocalExceptionWrapper __ex)
	    {
		__handleExceptionWrapper(__ex);
	    }
	    catch(Ice.LocalException __ex)
	    {
		__cnt = __handleException(__ex, __cnt);
	    }
	}
    }

    public void
    removeFeedConfig(String feedUri)
    {
	removeFeedConfig(feedUri, __defaultContext());
    }

    public void
    removeFeedConfig(String feedUri, java.util.Map __ctx)
    {
	int __cnt = 0;
	while(true)
	{
	    try
	    {
		Ice._ObjectDel __delBase = __getDelegate();
		_FeedManagerDel __del = (_FeedManagerDel)__delBase;
		__del.removeFeedConfig(feedUri, __ctx);
		return;
	    }
	    catch(IceInternal.LocalExceptionWrapper __ex)
	    {
		__handleExceptionWrapper(__ex);
	    }
	    catch(Ice.LocalException __ex)
	    {
		__cnt = __handleException(__ex, __cnt);
	    }
	}
    }

    public void
    removeSource(int sid)
	throws FeedCenterError
    {
	removeSource(sid, __defaultContext());
    }

    public void
    removeSource(int sid, java.util.Map __ctx)
	throws FeedCenterError
    {
	int __cnt = 0;
	while(true)
	{
	    try
	    {
		__checkTwowayOnly("removeSource");
		Ice._ObjectDel __delBase = __getDelegate();
		_FeedManagerDel __del = (_FeedManagerDel)__delBase;
		__del.removeSource(sid, __ctx);
		return;
	    }
	    catch(IceInternal.LocalExceptionWrapper __ex)
	    {
		__handleExceptionWrapper(__ex);
	    }
	    catch(Ice.LocalException __ex)
	    {
		__cnt = __handleException(__ex, __cnt);
	    }
	}
    }

    public static FeedManagerPrx
    checkedCast(Ice.ObjectPrx __obj)
    {
	FeedManagerPrx __d = null;
	if(__obj != null)
	{
	    try
	    {
		__d = (FeedManagerPrx)__obj;
	    }
	    catch(ClassCastException ex)
	    {
		if(__obj.ice_isA("::FeedCenter::FeedManager"))
		{
		    FeedManagerPrxHelper __h = new FeedManagerPrxHelper();
		    __h.__copyFrom(__obj);
		    __d = __h;
		}
	    }
	}
	return __d;
    }

    public static FeedManagerPrx
    checkedCast(Ice.ObjectPrx __obj, java.util.Map __ctx)
    {
	FeedManagerPrx __d = null;
	if(__obj != null)
	{
	    try
	    {
		__d = (FeedManagerPrx)__obj;
	    }
	    catch(ClassCastException ex)
	    {
		if(__obj.ice_isA("::FeedCenter::FeedManager", __ctx))
		{
		    FeedManagerPrxHelper __h = new FeedManagerPrxHelper();
		    __h.__copyFrom(__obj);
		    __d = __h;
		}
	    }
	}
	return __d;
    }

    public static FeedManagerPrx
    checkedCast(Ice.ObjectPrx __obj, String __facet)
    {
	FeedManagerPrx __d = null;
	if(__obj != null)
	{
	    Ice.ObjectPrx __bb = __obj.ice_facet(__facet);
	    try
	    {
		if(__bb.ice_isA("::FeedCenter::FeedManager"))
		{
		    FeedManagerPrxHelper __h = new FeedManagerPrxHelper();
		    __h.__copyFrom(__bb);
		    __d = __h;
		}
	    }
	    catch(Ice.FacetNotExistException ex)
	    {
	    }
	}
	return __d;
    }

    public static FeedManagerPrx
    checkedCast(Ice.ObjectPrx __obj, String __facet, java.util.Map __ctx)
    {
	FeedManagerPrx __d = null;
	if(__obj != null)
	{
	    Ice.ObjectPrx __bb = __obj.ice_facet(__facet);
	    try
	    {
		if(__bb.ice_isA("::FeedCenter::FeedManager", __ctx))
		{
		    FeedManagerPrxHelper __h = new FeedManagerPrxHelper();
		    __h.__copyFrom(__bb);
		    __d = __h;
		}
	    }
	    catch(Ice.FacetNotExistException ex)
	    {
	    }
	}
	return __d;
    }

    public static FeedManagerPrx
    uncheckedCast(Ice.ObjectPrx __obj)
    {
	FeedManagerPrx __d = null;
	if(__obj != null)
	{
	    FeedManagerPrxHelper __h = new FeedManagerPrxHelper();
	    __h.__copyFrom(__obj);
	    __d = __h;
	}
	return __d;
    }

    public static FeedManagerPrx
    uncheckedCast(Ice.ObjectPrx __obj, String __facet)
    {
	FeedManagerPrx __d = null;
	if(__obj != null)
	{
	    Ice.ObjectPrx __bb = __obj.ice_facet(__facet);
	    FeedManagerPrxHelper __h = new FeedManagerPrxHelper();
	    __h.__copyFrom(__bb);
	    __d = __h;
	}
	return __d;
    }

    protected Ice._ObjectDelM
    __createDelegateM()
    {
	return new _FeedManagerDelM();
    }

    protected Ice._ObjectDelD
    __createDelegateD()
    {
	return new _FeedManagerDelD();
    }

    public static void
    __write(IceInternal.BasicStream __os, FeedManagerPrx v)
    {
	__os.writeProxy(v);
    }

    public static FeedManagerPrx
    __read(IceInternal.BasicStream __is)
    {
	Ice.ObjectPrx proxy = __is.readProxy();
	if(proxy != null)
	{
	    FeedManagerPrxHelper result = new FeedManagerPrxHelper();
	    result.__copyFrom(proxy);
	    return result;
	}
	return null;
    }
}
