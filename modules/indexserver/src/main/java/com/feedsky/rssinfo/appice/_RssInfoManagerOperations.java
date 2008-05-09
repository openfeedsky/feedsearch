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

public interface _RssInfoManagerOperations
{
    String getRssTypeByFeedId(String feedId, Ice.Current __current)
	throws RssInfoManagerException,
	       RuntimeError;

    String getRssTypeByFeedUrl(String feedUrl, Ice.Current __current)
	throws RssInfoManagerException,
	       RuntimeError;

    boolean updates(String feedId, Ice.Current __current)
	throws RssInfoManagerException,
	       RuntimeError;
}
