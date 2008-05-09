// **********************************************************************
//
// Copyright (c) 2003-2006 ZeroC, Inc. All rights reserved.
//
// This copy of Ice is licensed to you under the terms described in the
// ICE_LICENSE file included in this distribution.
//
// **********************************************************************

// Ice version 3.1.1

package com.feedsky.rssinfo.appice;

public final class RssInfoManagerPrxHelper extends Ice.ObjectPrxHelperBase implements RssInfoManagerPrx
{
    public String
    getRssTypeByFeedId(String feedId)
	throws RssInfoManagerException,
	       RuntimeError
    {
	return getRssTypeByFeedId(feedId, __defaultContext());
    }

    public String
    getRssTypeByFeedId(String feedId, java.util.Map __ctx)
	throws RssInfoManagerException,
	       RuntimeError
    {
	int __cnt = 0;
	while(true)
	{
	    try
	    {
		__checkTwowayOnly("getRssTypeByFeedId");
		Ice._ObjectDel __delBase = __getDelegate();
		_RssInfoManagerDel __del = (_RssInfoManagerDel)__delBase;
		return __del.getRssTypeByFeedId(feedId, __ctx);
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
    getRssTypeByFeedUrl(String feedUrl)
	throws RssInfoManagerException,
	       RuntimeError
    {
	return getRssTypeByFeedUrl(feedUrl, __defaultContext());
    }

    public String
    getRssTypeByFeedUrl(String feedUrl, java.util.Map __ctx)
	throws RssInfoManagerException,
	       RuntimeError
    {
	int __cnt = 0;
	while(true)
	{
	    try
	    {
		__checkTwowayOnly("getRssTypeByFeedUrl");
		Ice._ObjectDel __delBase = __getDelegate();
		_RssInfoManagerDel __del = (_RssInfoManagerDel)__delBase;
		return __del.getRssTypeByFeedUrl(feedUrl, __ctx);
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

    public boolean
    updates(String feedId)
	throws RssInfoManagerException,
	       RuntimeError
    {
	return updates(feedId, __defaultContext());
    }

    public boolean
    updates(String feedId, java.util.Map __ctx)
	throws RssInfoManagerException,
	       RuntimeError
    {
	int __cnt = 0;
	while(true)
	{
	    try
	    {
		__checkTwowayOnly("updates");
		Ice._ObjectDel __delBase = __getDelegate();
		_RssInfoManagerDel __del = (_RssInfoManagerDel)__delBase;
		return __del.updates(feedId, __ctx);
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

    public static RssInfoManagerPrx
    checkedCast(Ice.ObjectPrx __obj)
    {
	RssInfoManagerPrx __d = null;
	if(__obj != null)
	{
	    try
	    {
		__d = (RssInfoManagerPrx)__obj;
	    }
	    catch(ClassCastException ex)
	    {
		if(__obj.ice_isA("::com::feedsky::rssinfo::appice::RssInfoManager"))
		{
		    RssInfoManagerPrxHelper __h = new RssInfoManagerPrxHelper();
		    __h.__copyFrom(__obj);
		    __d = __h;
		}
	    }
	}
	return __d;
    }

    public static RssInfoManagerPrx
    checkedCast(Ice.ObjectPrx __obj, java.util.Map __ctx)
    {
	RssInfoManagerPrx __d = null;
	if(__obj != null)
	{
	    try
	    {
		__d = (RssInfoManagerPrx)__obj;
	    }
	    catch(ClassCastException ex)
	    {
		if(__obj.ice_isA("::com::feedsky::rssinfo::appice::RssInfoManager", __ctx))
		{
		    RssInfoManagerPrxHelper __h = new RssInfoManagerPrxHelper();
		    __h.__copyFrom(__obj);
		    __d = __h;
		}
	    }
	}
	return __d;
    }

    public static RssInfoManagerPrx
    checkedCast(Ice.ObjectPrx __obj, String __facet)
    {
	RssInfoManagerPrx __d = null;
	if(__obj != null)
	{
	    Ice.ObjectPrx __bb = __obj.ice_facet(__facet);
	    try
	    {
		if(__bb.ice_isA("::com::feedsky::rssinfo::appice::RssInfoManager"))
		{
		    RssInfoManagerPrxHelper __h = new RssInfoManagerPrxHelper();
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

    public static RssInfoManagerPrx
    checkedCast(Ice.ObjectPrx __obj, String __facet, java.util.Map __ctx)
    {
	RssInfoManagerPrx __d = null;
	if(__obj != null)
	{
	    Ice.ObjectPrx __bb = __obj.ice_facet(__facet);
	    try
	    {
		if(__bb.ice_isA("::com::feedsky::rssinfo::appice::RssInfoManager", __ctx))
		{
		    RssInfoManagerPrxHelper __h = new RssInfoManagerPrxHelper();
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

    public static RssInfoManagerPrx
    uncheckedCast(Ice.ObjectPrx __obj)
    {
	RssInfoManagerPrx __d = null;
	if(__obj != null)
	{
	    RssInfoManagerPrxHelper __h = new RssInfoManagerPrxHelper();
	    __h.__copyFrom(__obj);
	    __d = __h;
	}
	return __d;
    }

    public static RssInfoManagerPrx
    uncheckedCast(Ice.ObjectPrx __obj, String __facet)
    {
	RssInfoManagerPrx __d = null;
	if(__obj != null)
	{
	    Ice.ObjectPrx __bb = __obj.ice_facet(__facet);
	    RssInfoManagerPrxHelper __h = new RssInfoManagerPrxHelper();
	    __h.__copyFrom(__bb);
	    __d = __h;
	}
	return __d;
    }

    protected Ice._ObjectDelM
    __createDelegateM()
    {
	return new _RssInfoManagerDelM();
    }

    protected Ice._ObjectDelD
    __createDelegateD()
    {
	return new _RssInfoManagerDelD();
    }

    public static void
    __write(IceInternal.BasicStream __os, RssInfoManagerPrx v)
    {
	__os.writeProxy(v);
    }

    public static RssInfoManagerPrx
    __read(IceInternal.BasicStream __is)
    {
	Ice.ObjectPrx proxy = __is.readProxy();
	if(proxy != null)
	{
	    RssInfoManagerPrxHelper result = new RssInfoManagerPrxHelper();
	    result.__copyFrom(proxy);
	    return result;
	}
	return null;
    }
}
