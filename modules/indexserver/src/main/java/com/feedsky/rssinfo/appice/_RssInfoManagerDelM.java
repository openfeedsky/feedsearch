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

public final class _RssInfoManagerDelM extends Ice._ObjectDelM implements _RssInfoManagerDel
{
    public String
    getRssTypeByFeedId(String feedId, java.util.Map __ctx)
	throws IceInternal.LocalExceptionWrapper,
	       RssInfoManagerException,
	       RuntimeError
    {
	IceInternal.Outgoing __og = __connection.getOutgoing(__reference, "getRssTypeByFeedId", Ice.OperationMode.Normal, __ctx, __compress);
	try
	{
	    try
	    {
		IceInternal.BasicStream __os = __og.os();
		__os.writeString(feedId);
	    }
	    catch(Ice.LocalException __ex)
	    {
		__og.abort(__ex);
	    }
	    boolean __ok = __og.invoke();
	    try
	    {
		IceInternal.BasicStream __is = __og.is();
		if(!__ok)
		{
		    try
		    {
			__is.throwException();
		    }
		    catch(RssInfoManagerException __ex)
		    {
			throw __ex;
		    }
		    catch(RuntimeError __ex)
		    {
			throw __ex;
		    }
		    catch(Ice.UserException __ex)
		    {
			throw new Ice.UnknownUserException(__ex.ice_name());
		    }
		}
		String __ret;
		__ret = __is.readString();
		return __ret;
	    }
	    catch(Ice.LocalException __ex)
	    {
		throw new IceInternal.LocalExceptionWrapper(__ex, false);
	    }
	}
	finally
	{
	    __connection.reclaimOutgoing(__og);
	}
    }

    public String
    getRssTypeByFeedUrl(String feedUrl, java.util.Map __ctx)
	throws IceInternal.LocalExceptionWrapper,
	       RssInfoManagerException,
	       RuntimeError
    {
	IceInternal.Outgoing __og = __connection.getOutgoing(__reference, "getRssTypeByFeedUrl", Ice.OperationMode.Normal, __ctx, __compress);
	try
	{
	    try
	    {
		IceInternal.BasicStream __os = __og.os();
		__os.writeString(feedUrl);
	    }
	    catch(Ice.LocalException __ex)
	    {
		__og.abort(__ex);
	    }
	    boolean __ok = __og.invoke();
	    try
	    {
		IceInternal.BasicStream __is = __og.is();
		if(!__ok)
		{
		    try
		    {
			__is.throwException();
		    }
		    catch(RssInfoManagerException __ex)
		    {
			throw __ex;
		    }
		    catch(RuntimeError __ex)
		    {
			throw __ex;
		    }
		    catch(Ice.UserException __ex)
		    {
			throw new Ice.UnknownUserException(__ex.ice_name());
		    }
		}
		String __ret;
		__ret = __is.readString();
		return __ret;
	    }
	    catch(Ice.LocalException __ex)
	    {
		throw new IceInternal.LocalExceptionWrapper(__ex, false);
	    }
	}
	finally
	{
	    __connection.reclaimOutgoing(__og);
	}
    }

    public boolean
    updates(String feedId, java.util.Map __ctx)
	throws IceInternal.LocalExceptionWrapper,
	       RssInfoManagerException,
	       RuntimeError
    {
	IceInternal.Outgoing __og = __connection.getOutgoing(__reference, "updates", Ice.OperationMode.Normal, __ctx, __compress);
	try
	{
	    try
	    {
		IceInternal.BasicStream __os = __og.os();
		__os.writeString(feedId);
	    }
	    catch(Ice.LocalException __ex)
	    {
		__og.abort(__ex);
	    }
	    boolean __ok = __og.invoke();
	    try
	    {
		IceInternal.BasicStream __is = __og.is();
		if(!__ok)
		{
		    try
		    {
			__is.throwException();
		    }
		    catch(RssInfoManagerException __ex)
		    {
			throw __ex;
		    }
		    catch(RuntimeError __ex)
		    {
			throw __ex;
		    }
		    catch(Ice.UserException __ex)
		    {
			throw new Ice.UnknownUserException(__ex.ice_name());
		    }
		}
		boolean __ret;
		__ret = __is.readBool();
		return __ret;
	    }
	    catch(Ice.LocalException __ex)
	    {
		throw new IceInternal.LocalExceptionWrapper(__ex, false);
	    }
	}
	finally
	{
	    __connection.reclaimOutgoing(__og);
	}
    }
}
