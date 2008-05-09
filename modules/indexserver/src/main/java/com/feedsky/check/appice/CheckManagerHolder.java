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

public final class CheckManagerHolder
{
    public
    CheckManagerHolder()
    {
    }

    public
    CheckManagerHolder(CheckManager value)
    {
	this.value = value;
    }

    public class Patcher implements IceInternal.Patcher
    {
	public void
	patch(Ice.Object v)
	{
	    value = (CheckManager)v;
	}

	public String
	type()
	{
	    return "::com::feedsky::check::appice::CheckManager";
	}
    }

    public Patcher
    getPatcher()
    {
	return new Patcher();
    }

    public CheckManager value;
}
