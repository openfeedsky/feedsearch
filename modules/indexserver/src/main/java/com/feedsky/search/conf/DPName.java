package com.feedsky.search.conf;

import java.io.Serializable;


/**
 * Detail information about data provider
 * this information is used by search engine and service provider interface
 */

public class DPName implements Comparable, Serializable  {
    public String id;  //required
    public String repositoryName; //optional
    public String baseURL; //required
    public String homePage;  //optional
    public boolean active; //required
    public String harvestMethod; //required
    public String sets; //optional
    
    public String lastharvesttime;  
    public String resumptionToken; 
    public String metaFormat; //required
    public String oaiversion;
	public String harvestinterval;
	
	public DPName(){
    	
    }
	
    public String toString(){
        return "id="+id+";harvestURL="+baseURL+";sets="+sets+";active="+active+";harvestMethod="+harvestMethod + ";lastharvesttime=" + lastharvesttime +";metaFormat=" + metaFormat +";oaiversion=" + oaiversion +";harvestinterval=" + harvestinterval;
    } 
    /** used to compare providers by their ids. */
    public int compareTo(Object o){
	DPName dp=(DPName)o;
	return id.compareToIgnoreCase(dp.id);
    }
    

}
