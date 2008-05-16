// **********************************************************************
//
// Copyright (c) 2003-2006 ZeroC, Inc. All rights reserved.
//
// This copy of Ice is licensed to you under the terms described in the
// ICE_LICENSE file included in this distribution.
//
// **********************************************************************

// Ice version 3.1.1

package FeedCenter;

public final class FeedManagerHolder
{
    public
    FeedManagerHolder()
    {
    }

    public
    FeedManagerHolder(FeedManager value)
    {
	this.value = value;
    }

    public class Patcher implements IceInternal.Patcher
    {
	public void
	patch(Ice.Object v)
	{
	    value = (FeedManager)v;
	}

	public String
	type()
	{
	    return "::FeedCenter::FeedManager";
	}
    }

    public Patcher
    getPatcher()
    {
	return new Patcher();
    }

    public FeedManager value;
}
