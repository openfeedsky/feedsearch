package com.feedsky.search.ensearch;



import java.util.List;
import java.util.Iterator;
import com.feedsky.search.ensearch.engine.*;

public class SearchEnginerTest
{
  public static void indexAdd() throws Exception
  {
    WebsiteBean objBean = new WebsiteBean();
    objBean.setWebsite_id("1");
    objBean.setAlexa("998");
    objBean.setDeletedate("2007-06-09");
    objBean.setRegdate("2003-06-09");
    objBean.setExpirydate("2007-02-03");
    objBean.setDomainname( "我的天空多么的美丽!") ;
    objBean.setContent("yes");


    Indexer objSearcher = new Indexer(new WhoisParameter(WebsiteBean.class));
    objSearcher.add(objBean);
  }

  public static void indexUpdate() throws Exception
  {
    WebsiteBean objBean = new WebsiteBean();
    objBean.setWebsite_id("1");
    objBean.setAlexa("998");
    objBean.setDeletedate("2007-06-09");
    objBean.setRegdate("2003-06-09");
    objBean.setExpirydate("2007-02-03");
    objBean.setDomainname( "你的天空多么的美丽!") ;
    objBean.setContent("yes");


    Indexer objSearcher = new Indexer(new WhoisParameter(WebsiteBean.class));
    objSearcher.update(objBean);
  }

  public static void indexSearch() throws Exception
  {
    Searcher objSearcher = new Searcher(new WhoisParameter(WebsiteBean.class));
    WebsiteBean objBean = new WebsiteBean();
    objBean.setDomainname("美丽");
    Result objResult = objSearcher.search(null,objBean,0,3);

    List objList = objResult.getResultList();
    Iterator iter = objList.iterator();
    while (iter.hasNext())
    {
      WebsiteBean objWebsiteBean = (WebsiteBean)iter.next();
      System.out.print("Wesbite_id ["+objWebsiteBean.getWebsite_id()+"]");
      System.out.print("Alexa ["+objWebsiteBean.getAlexa()+"]");
      System.out.println("Domainname ["+objWebsiteBean.getDomainname()+"]");

    }
  }

  public static void IndexDelete() throws Exception
  {
    WebsiteBean objBean = new WebsiteBean();
    objBean.setWebsite_id("1");
    Indexer objSearcher = new Indexer(new WhoisParameter(WebsiteBean.class));
    int count = objSearcher.delete(objBean);
    System.out.println("删除个数:"+count);
  }

  public static void main(String[] args) throws Exception
  {
    indexAdd();
    indexUpdate();
    indexSearch();
    IndexDelete();
  }
}
