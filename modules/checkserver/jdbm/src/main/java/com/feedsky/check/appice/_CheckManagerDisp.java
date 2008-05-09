// **********************************************************************
//
// Copyright (c) 2003-2006 ZeroC, Inc. All rights reserved.
//
// This copy of Ice is licensed to you under the terms described in the
// ICE_LICENSE file included in this distribution.
//
// **********************************************************************

// Ice version 3.1.1

package com.feedsky.check.appice;

public abstract class _CheckManagerDisp extends Ice.ObjectImpl implements CheckManager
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
	"::com::feedsky::check::appice::CheckManager"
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

    public final boolean
    checker(String content)
	throws CheckException
    {
	return checker(content, null);
    }

    public final boolean
    checkerNotSave(String content)
	throws CheckException
    {
	return checkerNotSave(content, null);
    }

    public final boolean
    delete(String content)
	throws CheckException
    {
	return delete(content, null);
    }

    public static IceInternal.DispatchStatus
    ___checker(CheckManager __obj, IceInternal.Incoming __inS, Ice.Current __current)
    {
	__checkMode(Ice.OperationMode.Normal, __current.mode);
	IceInternal.BasicStream __is = __inS.is();
	IceInternal.BasicStream __os = __inS.os();
	String content;
	content = __is.readString();
	try
	{
	    boolean __ret = __obj.checker(content, __current);
	    __os.writeBool(__ret);
	    return IceInternal.DispatchStatus.DispatchOK;
	}
	catch(CheckException ex)
	{
	    __os.writeUserException(ex);
	    return IceInternal.DispatchStatus.DispatchUserException;
	}
    }

    public static IceInternal.DispatchStatus
    ___checkerNotSave(CheckManager __obj, IceInternal.Incoming __inS, Ice.Current __current)
    {
	__checkMode(Ice.OperationMode.Normal, __current.mode);
	IceInternal.BasicStream __is = __inS.is();
	IceInternal.BasicStream __os = __inS.os();
	String content;
	content = __is.readString();
	try
	{
	    boolean __ret = __obj.checkerNotSave(content, __current);
	    __os.writeBool(__ret);
	    return IceInternal.DispatchStatus.DispatchOK;
	}
	catch(CheckException ex)
	{
	    __os.writeUserException(ex);
	    return IceInternal.DispatchStatus.DispatchUserException;
	}
    }

    public static IceInternal.DispatchStatus
    ___delete(CheckManager __obj, IceInternal.Incoming __inS, Ice.Current __current)
    {
	__checkMode(Ice.OperationMode.Normal, __current.mode);
	IceInternal.BasicStream __is = __inS.is();
	IceInternal.BasicStream __os = __inS.os();
	String content;
	content = __is.readString();
	try
	{
	    boolean __ret = __obj.delete(content, __current);
	    __os.writeBool(__ret);
	    return IceInternal.DispatchStatus.DispatchOK;
	}
	catch(CheckException ex)
	{
	    __os.writeUserException(ex);
	    return IceInternal.DispatchStatus.DispatchUserException;
	}
    }

    private final static String[] __all =
    {
	"checker",
	"checkerNotSave",
	"delete",
	"ice_id",
	"ice_ids",
	"ice_isA",
	"ice_ping"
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
		return ___checker(this, in, __current);
	    }
	    case 1:
	    {
		return ___checkerNotSave(this, in, __current);
	    }
	    case 2:
	    {
		return ___delete(this, in, __current);
	    }
	    case 3:
	    {
		return ___ice_id(this, in, __current);
	    }
	    case 4:
	    {
		return ___ice_ids(this, in, __current);
	    }
	    case 5:
	    {
		return ___ice_isA(this, in, __current);
	    }
	    case 6:
	    {
		return ___ice_ping(this, in, __current);
	    }
	}

	assert(false);
	return IceInternal.DispatchStatus.DispatchOperationNotExist;
    }
}
