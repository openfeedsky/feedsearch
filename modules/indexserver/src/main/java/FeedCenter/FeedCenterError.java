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

public class FeedCenterError extends Ice.UserException
{
    public FeedCenterError()
    {
    }

    public FeedCenterError(ErrorCode code, String info)
    {
	this.code = code;
	this.info = info;
    }

    public String
    ice_name()
    {
	return "FeedCenter::FeedCenterError";
    }

    public ErrorCode code;

    public String info;

    public void
    __write(IceInternal.BasicStream __os)
    {
	__os.writeString("::FeedCenter::FeedCenterError");
	__os.startWriteSlice();
	code.__write(__os);
	__os.writeString(info);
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
	code = ErrorCode.__read(__is);
	info = __is.readString();
	__is.endReadSlice();
    }

    public void
    __write(Ice.OutputStream __outS)
    {
	Ice.MarshalException ex = new Ice.MarshalException();
	ex.reason = "exception FeedCenter::FeedCenterError was not generated with stream support";
	throw ex;
    }

    public void
    __read(Ice.InputStream __inS, boolean __rid)
    {
	Ice.MarshalException ex = new Ice.MarshalException();
	ex.reason = "exception FeedCenter::FeedCenterError was not generated with stream support";
	throw ex;
    }
}
