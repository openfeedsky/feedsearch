package com.feedsky.indexserver.html;

import org.htmlparser.tags.CompositeTag;

public class MediaTag extends CompositeTag {
    private static final String[] mIds = new String[] {"EMBED"};
    //private static final String[] mEndTagEnders = new String[] {"EMBED"};
    public String[] getIds (){
        return (mIds);
    }
    public String[] getEnders (){
        return (mIds);
    }
/*	    public String[] getEndTagEnders (){
        return (mEndTagEnders);
    }*/
    
    public String getLink(){
    	return super.getAttribute("href");
    }
    
    public String getMethod(){
    	return super.getAttribute("method");
    }
}