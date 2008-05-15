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

public final class FeedListHolder
{
    public
    FeedListHolder()
    {
    }

    public
    FeedListHolder(Feed[] value)
    {
	this.value = value;
    }

    public Feed[] value;
}
