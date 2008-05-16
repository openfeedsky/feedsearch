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

public final class CheckManagerPrxHelper extends Ice.ObjectPrxHelperBase implements CheckManagerPrx
{
    public boolean
    checker(String key)
	throws CheckException
    {
	return checker(key, __defaultContext());
    }

    public boolean
    checker(String key, java.util.Map __ctx)
	throws CheckException
    {
	int __cnt = 0;
	while(true)
	{
	    try
	    {
		__checkTwowayOnly("checker");
		Ice._ObjectDel __delBase = __getDelegate();
		_CheckManagerDel __del = (_CheckManagerDel)__delBase;
		return __del.checker(key, __ctx);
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
    checkerAndSave(String key, String value)
	throws CheckException
    {
	return checkerAndSave(key, value, __defaultContext());
    }

    public boolean
    checkerAndSave(String key, String value, java.util.Map __ctx)
	throws CheckException
    {
	int __cnt = 0;
	while(true)
	{
	    try
	    {
		__checkTwowayOnly("checkerAndSave");
		Ice._ObjectDel __delBase = __getDelegate();
		_CheckManagerDel __del = (_CheckManagerDel)__delBase;
		return __del.checkerAndSave(key, value, __ctx);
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
    delete(String key)
	throws CheckException
    {
	return delete(key, __defaultContext());
    }

    public boolean
    delete(String key, java.util.Map __ctx)
	throws CheckException
    {
	int __cnt = 0;
	while(true)
	{
	    try
	    {
		__checkTwowayOnly("delete");
		Ice._ObjectDel __delBase = __getDelegate();
		_CheckManagerDel __del = (_CheckManagerDel)__delBase;
		return __del.delete(key, __ctx);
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
    save(String key, String value)
	throws CheckException
    {
	return save(key, value, __defaultContext());
    }

    public boolean
    save(String key, String value, java.util.Map __ctx)
	throws CheckException
    {
	int __cnt = 0;
	while(true)
	{
	    try
	    {
		__checkTwowayOnly("save");
		Ice._ObjectDel __delBase = __getDelegate();
		_CheckManagerDel __del = (_CheckManagerDel)__delBase;
		return __del.save(key, value, __ctx);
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

    public static CheckManagerPrx
    checkedCast(Ice.ObjectPrx __obj)
    {
	CheckManagerPrx __d = null;
	if(__obj != null)
	{
	    try
	    {
		__d = (CheckManagerPrx)__obj;
	    }
	    catch(ClassCastException ex)
	    {
		if(__obj.ice_isA("::com::feedsky::check::appice::CheckManager"))
		{
		    CheckManagerPrxHelper __h = new CheckManagerPrxHelper();
		    __h.__copyFrom(__obj);
		    __d = __h;
		}
	    }
	}
	return __d;
    }

    public static CheckManagerPrx
    checkedCast(Ice.ObjectPrx __obj, java.util.Map __ctx)
    {
	CheckManagerPrx __d = null;
	if(__obj != null)
	{
	    try
	    {
		__d = (CheckManagerPrx)__obj;
	    }
	    catch(ClassCastException ex)
	    {
		if(__obj.ice_isA("::com::feedsky::check::appice::CheckManager", __ctx))
		{
		    CheckManagerPrxHelper __h = new CheckManagerPrxHelper();
		    __h.__copyFrom(__obj);
		    __d = __h;
		}
	    }
	}
	return __d;
    }

    public static CheckManagerPrx
    checkedCast(Ice.ObjectPrx __obj, String __facet)
    {
	CheckManagerPrx __d = null;
	if(__obj != null)
	{
	    Ice.ObjectPrx __bb = __obj.ice_facet(__facet);
	    try
	    {
		if(__bb.ice_isA("::com::feedsky::check::appice::CheckManager"))
		{
		    CheckManagerPrxHelper __h = new CheckManagerPrxHelper();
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

    public static CheckManagerPrx
    checkedCast(Ice.ObjectPrx __obj, String __facet, java.util.Map __ctx)
    {
	CheckManagerPrx __d = null;
	if(__obj != null)
	{
	    Ice.ObjectPrx __bb = __obj.ice_facet(__facet);
	    try
	    {
		if(__bb.ice_isA("::com::feedsky::check::appice::CheckManager", __ctx))
		{
		    CheckManagerPrxHelper __h = new CheckManagerPrxHelper();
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

    public static CheckManagerPrx
    uncheckedCast(Ice.ObjectPrx __obj)
    {
	CheckManagerPrx __d = null;
	if(__obj != null)
	{
	    CheckManagerPrxHelper __h = new CheckManagerPrxHelper();
	    __h.__copyFrom(__obj);
	    __d = __h;
	}
	return __d;
    }

    public static CheckManagerPrx
    uncheckedCast(Ice.ObjectPrx __obj, String __facet)
    {
	CheckManagerPrx __d = null;
	if(__obj != null)
	{
	    Ice.ObjectPrx __bb = __obj.ice_facet(__facet);
	    CheckManagerPrxHelper __h = new CheckManagerPrxHelper();
	    __h.__copyFrom(__bb);
	    __d = __h;
	}
	return __d;
    }

    protected Ice._ObjectDelM
    __createDelegateM()
    {
	return new _CheckManagerDelM();
    }

    protected Ice._ObjectDelD
    __createDelegateD()
    {
	return new _CheckManagerDelD();
    }

    public static void
    __write(IceInternal.BasicStream __os, CheckManagerPrx v)
    {
	__os.writeProxy(v);
    }

    public static CheckManagerPrx
    __read(IceInternal.BasicStream __is)
    {
	Ice.ObjectPrx proxy = __is.readProxy();
	if(proxy != null)
	{
	    CheckManagerPrxHelper result = new CheckManagerPrxHelper();
	    result.__copyFrom(proxy);
	    return result;
	}
	return null;
    }
}
