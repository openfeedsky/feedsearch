package com.feedsky.search.ensearch;

import com.feedsky.search.ensearch.engine.*;


/**
 * 要索引的对象
 * 作者:罗文勇
 */
public class WebsiteBean implements Searchable
{
  private String website_id;
  private String domainname;
  private String length;
  private String alexa;
  private String deletedate;
  private String regdate;
  private String expirydate;
  private String whoisserver;
  private String content;


  public WebsiteBean()
  {
  }

  public void setWebsite_id(String website_id)
  {
    this.website_id = website_id;
  }

  public void setDeletedate(String deletedate)
  {
    this.deletedate = deletedate;
  }

  public void setRegdate(String regdate)
  {
    this.regdate = regdate;
  }

  public void setExpirydate(String expirydate)
  {
    this.expirydate = expirydate;
  }

  public void setWhoisserver(String whoisserver)
  {
    this.whoisserver = whoisserver;
  }

  public void setContent(String content)
  {
    this.content = content;
  }

  public void setDomainname(String domainname)
  {
    this.domainname = domainname;
  }

  public void setLength(String length)
  {
    this.length = length;
  }

  public void setAlexa(String alexa)
  {
    this.alexa = alexa;
  }

  public String getWebsite_id()
  {
    return website_id;
  }

  public String getDeletedate()
  {
    return deletedate;
  }

  public String getRegdate()
  {
    return regdate;
  }

  public String getExpirydate()
  {
    return expirydate;
  }

  public String getWhoisserver()
  {
    return whoisserver;
  }

  public String getContent()
  {
    return content;
  }

  public String getDomainname()
  {
    return domainname;
  }

  public String getLength()
  {
    return length;
  }

  public String getAlexa()
  {
    return alexa;
  }


}
