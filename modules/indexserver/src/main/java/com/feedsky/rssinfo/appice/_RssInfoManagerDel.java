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

public interface _RssInfoManagerDel extends Ice._ObjectDel
{
    String getRssTypeByFeedId(String feedId, java.util.Map __ctx)
	throws IceInternal.LocalExceptionWrapper,
	       RssInfoManagerException,
	       RuntimeError;

    String getRssTypeByFeedUrl(String feedUrl, java.util.Map __ctx)
	throws IceInternal.LocalExceptionWrapper,
	       RssInfoManagerException,
	       RuntimeError;

    boolean updates(String feedId, java.util.Map __ctx)
	throws IceInternal.LocalExceptionWrapper,
	       RssInfoManagerException,
	       RuntimeError;
}
