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

public interface RssInfoManagerPrx extends Ice.ObjectPrx
{
    public String getRssTypeByFeedId(String feedId)
	throws RssInfoManagerException,
	       RuntimeError;
    public String getRssTypeByFeedId(String feedId, java.util.Map __ctx)
	throws RssInfoManagerException,
	       RuntimeError;

    public String getRssTypeByFeedUrl(String feedUrl)
	throws RssInfoManagerException,
	       RuntimeError;
    public String getRssTypeByFeedUrl(String feedUrl, java.util.Map __ctx)
	throws RssInfoManagerException,
	       RuntimeError;

    public boolean updates(String feedId)
	throws RssInfoManagerException,
	       RuntimeError;
    public boolean updates(String feedId, java.util.Map __ctx)
	throws RssInfoManagerException,
	       RuntimeError;
}
