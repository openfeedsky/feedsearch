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

public final class RssInfoManagerHolder
{
    public
    RssInfoManagerHolder()
    {
    }

    public
    RssInfoManagerHolder(RssInfoManager value)
    {
	this.value = value;
    }

    public class Patcher implements IceInternal.Patcher
    {
	public void
	patch(Ice.Object v)
	{
	    value = (RssInfoManager)v;
	}

	public String
	type()
	{
	    return "::com::feedsky::rssinfo::appice::RssInfoManager";
	}
    }

    public Patcher
    getPatcher()
    {
	return new Patcher();
    }

    public RssInfoManager value;
}
