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

public abstract class _RssInfoManagerDisp extends Ice.ObjectImpl implements RssInfoManager
{
    protected void
    ice_copyStateFrom(Ice.Object __obj)
	throws java.lang.CloneNotSupportedException
    {
	throw new java.lang.CloneNotSupportedException();
    }

    public static final String[] __ids =
    {
	"::Ice::Object",
	"::com::feedsky::rssinfo::appice::RssInfoManager"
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
	return __ids[1];
    }

    public String
    ice_id(Ice.Current __current)
    {
	return __ids[1];
    }

    public static String
    ice_staticId()
    {
	return __ids[1];
    }

    public final String
    getRssTypeByFeedId(String feedId)
	throws RssInfoManagerException,
	       RuntimeError
    {
	return getRssTypeByFeedId(feedId, null);
    }

    public final String
    getRssTypeByFeedUrl(String feedUrl)
	throws RssInfoManagerException,
	       RuntimeError
    {
	return getRssTypeByFeedUrl(feedUrl, null);
    }

    public final boolean
    updates(String feedId)
	throws RssInfoManagerException,
	       RuntimeError
    {
	return updates(feedId, null);
    }

    public static IceInternal.DispatchStatus
    ___getRssTypeByFeedId(RssInfoManager __obj, IceInternal.Incoming __inS, Ice.Current __current)
    {
	__checkMode(Ice.OperationMode.Normal, __current.mode);
	IceInternal.BasicStream __is = __inS.is();
	IceInternal.BasicStream __os = __inS.os();
	String feedId;
	feedId = __is.readString();
	try
	{
	    String __ret = __obj.getRssTypeByFeedId(feedId, __current);
	    __os.writeString(__ret);
	    return IceInternal.DispatchStatus.DispatchOK;
	}
	catch(RssInfoManagerException ex)
	{
	    __os.writeUserException(ex);
	    return IceInternal.DispatchStatus.DispatchUserException;
	}
	catch(RuntimeError ex)
	{
	    __os.writeUserException(ex);
	    return IceInternal.DispatchStatus.DispatchUserException;
	}
    }

    public static IceInternal.DispatchStatus
    ___getRssTypeByFeedUrl(RssInfoManager __obj, IceInternal.Incoming __inS, Ice.Current __current)
    {
	__checkMode(Ice.OperationMode.Normal, __current.mode);
	IceInternal.BasicStream __is = __inS.is();
	IceInternal.BasicStream __os = __inS.os();
	String feedUrl;
	feedUrl = __is.readString();
	try
	{
	    String __ret = __obj.getRssTypeByFeedUrl(feedUrl, __current);
	    __os.writeString(__ret);
	    return IceInternal.DispatchStatus.DispatchOK;
	}
	catch(RssInfoManagerException ex)
	{
	    __os.writeUserException(ex);
	    return IceInternal.DispatchStatus.DispatchUserException;
	}
	catch(RuntimeError ex)
	{
	    __os.writeUserException(ex);
	    return IceInternal.DispatchStatus.DispatchUserException;
	}
    }

    public static IceInternal.DispatchStatus
    ___updates(RssInfoManager __obj, IceInternal.Incoming __inS, Ice.Current __current)
    {
	__checkMode(Ice.OperationMode.Normal, __current.mode);
	IceInternal.BasicStream __is = __inS.is();
	IceInternal.BasicStream __os = __inS.os();
	String feedId;
	feedId = __is.readString();
	try
	{
	    boolean __ret = __obj.updates(feedId, __current);
	    __os.writeBool(__ret);
	    return IceInternal.DispatchStatus.DispatchOK;
	}
	catch(RssInfoManagerException ex)
	{
	    __os.writeUserException(ex);
	    return IceInternal.DispatchStatus.DispatchUserException;
	}
	catch(RuntimeError ex)
	{
	    __os.writeUserException(ex);
	    return IceInternal.DispatchStatus.DispatchUserException;
	}
    }

    private final static String[] __all =
    {
	"getRssTypeByFeedId",
	"getRssTypeByFeedUrl",
	"ice_id",
	"ice_ids",
	"ice_isA",
	"ice_ping",
	"updates"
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
		return ___getRssTypeByFeedId(this, in, __current);
	    }
	    case 1:
	    {
		return ___getRssTypeByFeedUrl(this, in, __current);
	    }
	    case 2:
	    {
		return ___ice_id(this, in, __current);
	    }
	    case 3:
	    {
		return ___ice_ids(this, in, __current);
	    }
	    case 4:
	    {
		return ___ice_isA(this, in, __current);
	    }
	    case 5:
	    {
		return ___ice_ping(this, in, __current);
	    }
	    case 6:
	    {
		return ___updates(this, in, __current);
	    }
	}

	assert(false);
	return IceInternal.DispatchStatus.DispatchOperationNotExist;
    }
}
