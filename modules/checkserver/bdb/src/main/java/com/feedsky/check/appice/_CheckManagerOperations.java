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

public interface _CheckManagerOperations
{
    boolean checker(String key, Ice.Current __current)
	throws CheckException;

    boolean checkerAndSave(String key, String value, Ice.Current __current)
	throws CheckException;

    boolean save(String key, String value, Ice.Current __current)
	throws CheckException;

    boolean delete(String key, Ice.Current __current)
	throws CheckException;
}
