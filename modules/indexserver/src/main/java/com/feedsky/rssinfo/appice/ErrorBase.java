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

public class ErrorBase extends Ice.UserException
{
    public ErrorBase()
    {
    }

    public ErrorBase(String message)
    {
	this.message = message;
    }

    public String
    ice_name()
    {
	return "com::feedsky::rssinfo::appice::ErrorBase";
    }

    public String message;

    public void
    __write(IceInternal.BasicStream __os)
    {
	__os.writeString("::com::feedsky::rssinfo::appice::ErrorBase");
	__os.startWriteSlice();
	__os.writeString(message);
	__os.endWriteSlice();
    }

    public void
    __read(IceInternal.BasicStream __is, boolean __rid)
    {
	if(__rid)
	{
	    __is.readString();
	}
	__is.startReadSlice();
	message = __is.readString();
	__is.endReadSlice();
    }

    public void
    __write(Ice.OutputStream __outS)
    {
	Ice.MarshalException ex = new Ice.MarshalException();
	ex.reason = "exception com::feedsky::rssinfo::appice::ErrorBase was not generated with stream support";
	throw ex;
    }

    public void
    __read(Ice.InputStream __inS, boolean __rid)
    {
	Ice.MarshalException ex = new Ice.MarshalException();
	ex.reason = "exception com::feedsky::rssinfo::appice::ErrorBase was not generated with stream support";
	throw ex;
    }
}
