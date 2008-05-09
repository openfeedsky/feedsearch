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
    public boolean checker(String content)
	throws CheckException;
    public boolean checker(String content, java.util.Map __ctx)
	throws CheckException;

    public boolean checkerNotSave(String content)
	throws CheckException;
    public boolean checkerNotSave(String content, java.util.Map __ctx)
	throws CheckException;

    public boolean delete(String content)
	throws CheckException;
    public boolean delete(String content, java.util.Map __ctx)
	throws CheckException;
}
