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

public final class ErrorCode
{
    private static ErrorCode[] __values = new ErrorCode[9];
    private int __value;

    public static final int _ESystemError = 0;
    public static final ErrorCode ESystemError = new ErrorCode(_ESystemError);
    public static final int _EFeedNotExist = 1;
    public static final ErrorCode EFeedNotExist = new ErrorCode(_EFeedNotExist);
    public static final int _ESourceNotExist = 2;
    public static final ErrorCode ESourceNotExist = new ErrorCode(_ESourceNotExist);
    public static final int _EInvalidField = 3;
    public static final ErrorCode EInvalidField = new ErrorCode(_EInvalidField);
    public static final int _EDuplicateRecord = 4;
    public static final ErrorCode EDuplicateRecord = new ErrorCode(_EDuplicateRecord);
    public static final int _EAssociationExist = 5;
    public static final ErrorCode EAssociationExist = new ErrorCode(_EAssociationExist);
    public static final int _EAssociationNotExist = 6;
    public static final ErrorCode EAssociationNotExist = new ErrorCode(_EAssociationNotExist);
    public static final int _EFeedAssociated = 7;
    public static final ErrorCode EFeedAssociated = new ErrorCode(_EFeedAssociated);
    public static final int _ESourceAssociated = 8;
    public static final ErrorCode ESourceAssociated = new ErrorCode(_ESourceAssociated);

    public static ErrorCode
    convert(int val)
    {
	assert val < 9;
	return __values[val];
    }

    public static ErrorCode
    convert(String val)
    {
	for(int __i = 0; __i < __values.length; ++__i)
	{
	    if(__values[__i].toString().equals(val))
	    {
		return __values[__i];
	    }
	}
	assert false;
	return null;
    }

    public int
    value()
    {
	return __value;
    }

    public String
    toString()
    {
	return __T[__value];
    }

    private
    ErrorCode(int val)
    {
	__value = val;
	__values[val] = this;
    }

    public void
    __write(IceInternal.BasicStream __os)
    {
	__os.writeByte((byte)__value);
    }

    public static ErrorCode
    __read(IceInternal.BasicStream __is)
    {
	int __v = __is.readByte();
	if(__v < 0 || __v >= 9)
	{
	    throw new Ice.MarshalException();
	}
	return ErrorCode.convert(__v);
    }

    final static private String[] __T =
    {
	"ESystemError",
	"EFeedNotExist",
	"ESourceNotExist",
	"EInvalidField",
	"EDuplicateRecord",
	"EAssociationExist",
	"EAssociationNotExist",
	"EFeedAssociated",
	"ESourceAssociated"
    };
}
