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

public final class Source implements java.lang.Cloneable
{
    public java.util.Map props;

    public Source()
    {
    }

    public Source(java.util.Map props)
    {
	this.props = props;
    }

    public boolean
    equals(java.lang.Object rhs)
    {
	if(this == rhs)
	{
	    return true;
	}
	Source _r = null;
	try
	{
	    _r = (Source)rhs;
	}
	catch(ClassCastException ex)
	{
	}

	if(_r != null)
	{
	    if(props != _r.props && props != null && !props.equals(_r.props))
	    {
		return false;
	    }

	    return true;
	}

	return false;
    }

    public int
    hashCode()
    {
	int __h = 0;
	if(props != null)
	{
	    __h = 5 * __h + props.hashCode();
	}
	return __h;
    }

    public java.lang.Object
    clone()
    {
	java.lang.Object o = null;
	try
	{
	    o = super.clone();
	}
	catch(CloneNotSupportedException ex)
	{
	    assert false; // impossible
	}
	return o;
    }

    public void
    __write(IceInternal.BasicStream __os)
    {
	PropertiesHelper.write(__os, props);
    }

    public void
    __read(IceInternal.BasicStream __is)
    {
	props = PropertiesHelper.read(__is);
    }
}
