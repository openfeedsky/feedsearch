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

public interface CheckManagerPrx extends Ice.ObjectPrx
{
    public boolean checker(String key)
	throws CheckException;
    public boolean checker(String key, java.util.Map __ctx)
	throws CheckException;

    public boolean checkerAndSave(String key, String value)
	throws CheckException;
    public boolean checkerAndSave(String key, String value, java.util.Map __ctx)
	throws CheckException;

    public boolean save(String key, String value)
	throws CheckException;
    public boolean save(String key, String value, java.util.Map __ctx)
	throws CheckException;

    public boolean delete(String key)
	throws CheckException;
    public boolean delete(String key, java.util.Map __ctx)
	throws CheckException;
}
