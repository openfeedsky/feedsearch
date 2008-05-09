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

public final class _RssInfoManagerDelD extends Ice._ObjectDelD implements _RssInfoManagerDel
{
    public String
    getRssTypeByFeedId(String feedId, java.util.Map __ctx)
	throws IceInternal.LocalExceptionWrapper,
	       RssInfoManagerException,
	       RuntimeError
    {
	Ice.Current __current = new Ice.Current();
	__initCurrent(__current, "getRssTypeByFeedId", Ice.OperationMode.Normal, __ctx);
	while(true)
	{
	    IceInternal.Direct __direct = new IceInternal.Direct(__current);
	    try
	    {
		RssInfoManager __servant = null;
		try
		{
		    __servant = (RssInfoManager)__direct.servant();
		}
		catch(ClassCastException __ex)
		{
		    Ice.OperationNotExistException __opEx = new Ice.OperationNotExistException();
		    __opEx.id = __current.id;
		    __opEx.facet = __current.facet;
		    __opEx.operation = __current.operation;
		    throw __opEx;
		}
		try
		{
		    return __servant.getRssTypeByFeedId(feedId, __current);
		}
		catch(Ice.LocalException __ex)
		{
		    throw new IceInternal.LocalExceptionWrapper(__ex, false);
		}
	    }
	    finally
	    {
		__direct.destroy();
	    }
	}
    }

    public String
    getRssTypeByFeedUrl(String feedUrl, java.util.Map __ctx)
	throws IceInternal.LocalExceptionWrapper,
	       RssInfoManagerException,
	       RuntimeError
    {
	Ice.Current __current = new Ice.Current();
	__initCurrent(__current, "getRssTypeByFeedUrl", Ice.OperationMode.Normal, __ctx);
	while(true)
	{
	    IceInternal.Direct __direct = new IceInternal.Direct(__current);
	    try
	    {
		RssInfoManager __servant = null;
		try
		{
		    __servant = (RssInfoManager)__direct.servant();
		}
		catch(ClassCastException __ex)
		{
		    Ice.OperationNotExistException __opEx = new Ice.OperationNotExistException();
		    __opEx.id = __current.id;
		    __opEx.facet = __current.facet;
		    __opEx.operation = __current.operation;
		    throw __opEx;
		}
		try
		{
		    return __servant.getRssTypeByFeedUrl(feedUrl, __current);
		}
		catch(Ice.LocalException __ex)
		{
		    throw new IceInternal.LocalExceptionWrapper(__ex, false);
		}
	    }
	    finally
	    {
		__direct.destroy();
	    }
	}
    }

    public boolean
    updates(String feedId, java.util.Map __ctx)
	throws IceInternal.LocalExceptionWrapper,
	       RssInfoManagerException,
	       RuntimeError
    {
	Ice.Current __current = new Ice.Current();
	__initCurrent(__current, "updates", Ice.OperationMode.Normal, __ctx);
	while(true)
	{
	    IceInternal.Direct __direct = new IceInternal.Direct(__current);
	    try
	    {
		RssInfoManager __servant = null;
		try
		{
		    __servant = (RssInfoManager)__direct.servant();
		}
		catch(ClassCastException __ex)
		{
		    Ice.OperationNotExistException __opEx = new Ice.OperationNotExistException();
		    __opEx.id = __current.id;
		    __opEx.facet = __current.facet;
		    __opEx.operation = __current.operation;
		    throw __opEx;
		}
		try
		{
		    return __servant.updates(feedId, __current);
		}
		catch(Ice.LocalException __ex)
		{
		    throw new IceInternal.LocalExceptionWrapper(__ex, false);
		}
	    }
	    finally
	    {
		__direct.destroy();
	    }
	}
    }
}
