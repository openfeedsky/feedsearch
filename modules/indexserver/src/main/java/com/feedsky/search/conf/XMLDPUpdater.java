package com.feedsky.search.conf;

import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.Properties;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
/** XML updater */
public class XMLDPUpdater
{
	private String filePath = null;
	
	public XMLDPUpdater(String harvesterHome){
	    filePath = harvesterHome + "/conf/dataProvider.xml";
	}
     	
	/** create document root */	
    private Document createDocumentRoot()
    {
	try
	    {
		DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance ();
		dbf.setNamespaceAware (true);
		DocumentBuilder db = dbf.newDocumentBuilder ();
		Document doc1 = db.newDocument ();
		return doc1;
	    }catch(Exception e)
		{
			e.printStackTrace ();
		    //System.out.println(e);
		    return null;
		}
    }
    
    /** 
     * convert from DOM to stream
     * @param doc1 the docm document
     * @param writer the output stream
     */
    private void Dom2Stream(org.w3c.dom.Document doc1, java.io.Writer writer)
    	{
	    if (writer==null)
      	     	System.out.println("writer is null");
       	try
		{
       		   // System.setProperty("javax.xml.transform.TransformerFactory", 
       				//"org.apache.xalan.processor.TransformerFactoryImpl"); //Maybe useful for JDK 1.5
       		    setEnvProperties();
           		TransformerFactory tFactory = TransformerFactory.newInstance();
           		Transformer transformer = tFactory.newTransformer();
           		transformer.transform(new DOMSource(doc1), new StreamResult(writer));
      	}
      	catch (Exception e)
		{
           		try
			{
           			e.printStackTrace();
           		}
           		catch (Exception ex){System.out.println(e);}
		}
	}
    
    private Element initDPElement(Document doc, DPName dpName){
    	Element dpElement = doc.createElement("DP");
    	
		Element id_ele = makeFieldElement(doc, "ID", dpName.id);	
		dpElement.appendChild(id_ele);
		
		if(dpName.baseURL !=null){
		Element baseurl_ele = makeFieldElement(doc, "BASEURL", dpName.baseURL);
		dpElement.appendChild(baseurl_ele);
		}
		
		if(dpName.homePage !=null){
		 Element homepage_ele = makeFieldElement(doc, "WEBSITE", dpName.homePage);
		 dpElement.appendChild(homepage_ele);		
		}
		
		if(dpName.repositoryName !=null){
		  Element shortname_ele = makeFieldElement(doc, "SHORTNAME", dpName.repositoryName);
		  dpElement.appendChild(shortname_ele);
		}
		
		if(dpName.sets !=null){
		   Element sets_ele = makeFieldElement(doc, "SETS", dpName.sets);
		   dpElement.appendChild(sets_ele);
		}
		
		
		
		 Element active_ele = makeFieldElement(doc, "ACTIVE", dpName.active?"yes":"no");
		 dpElement.appendChild(active_ele);
		
		if(dpName.harvestMethod !=null){
		  Element method_ele = makeFieldElement(doc, "HARVESTMETHOD", dpName.harvestMethod);
		  dpElement.appendChild(method_ele);
		}
		
		if(dpName.metaFormat !=null){
			  Element format_ele = makeFieldElement(doc, "METADATAFORMAT", dpName.metaFormat);
			  dpElement.appendChild(format_ele);
        }
		
		if(dpName.lastharvesttime !=null){
		   Element lastharvesttime = makeFieldElement(doc, "LASTHARVESTTIME", dpName.lastharvesttime);
		   dpElement.appendChild(lastharvesttime);
		}
		if(dpName.resumptionToken !=null){
		  Element token_ele = makeFieldElement(doc, "RESUMPTIONTOKEN", dpName.resumptionToken);
		  dpElement.appendChild(token_ele);
		}
	    return dpElement;
    }
    private Element makeFieldElement(Document doc, String fieldName, String fieldValue){
    	Element ele = doc.createElement(fieldName);
		Node node = doc.createTextNode(fieldValue);
		ele.appendChild(node);
		
		return ele;
    }
    /** 
     * updater
     * @param ArrayList DPNameList
     */
    
    public synchronized void updateDPList(ArrayList dpNameList)
    {
    	
    	if(dpNameList == null)
    		return;
	    
	    Document doc = createDocumentRoot();
	    Element root = doc.createElement("DATA-PROVIDER");
	    Iterator itr = dpNameList.iterator();
	    while(itr.hasNext()){
	    	DPName dpName = (DPName)itr.next();
	    	
	    	if(dpName==null || dpName.id==null)
	    		continue;
	    	
	    	Element dpElement = initDPElement(doc, dpName);        
            root.appendChild(dpElement);
        	
	    }
	    
	    doc.appendChild(root);
		try
		{			
			
			OutputStreamWriter file=new OutputStreamWriter(
					new FileOutputStream(filePath),"UTF-8");
	         Dom2Stream(doc,file);
      	}catch (Exception e){
      		System.out.println("Exception in wrtie Docuemt into dataProvider.xml: " + e.getMessage());
        }
	   	
   
	}
   
    
    public synchronized void updateDPTable(Hashtable dpNameTable)
    {
    	
    	if(dpNameTable == null)
    		return;
	    
	    Document doc = createDocumentRoot();
	    Element root = doc.createElement("DATA-PROVIDER");
	    Iterator itr = dpNameTable.values().iterator();
	    while(itr.hasNext()){
	    	DPName dpName = (DPName)itr.next();
	    	
	    	if(dpName==null || dpName.id==null)
	    		continue;
	    	
	    	Element dpElement = initDPElement(doc, dpName);        
            root.appendChild(dpElement);
        	
	    }
	    
	    doc.appendChild(root);
		try
		{			
			
			OutputStreamWriter file=new OutputStreamWriter(
					new FileOutputStream(filePath),"UTF-8");
	         Dom2Stream(doc,file);
      	}catch (Exception e){
      		System.out.println("Exception in wrtie Docuemt into dataProvider.xml: " + e.getMessage());
        }
	   	
   
	}
    
    private void setEnvProperties(){ //Maybe useful for J2SE 1.5 right now is not in use 
    	String key = "javax.xml.transform.TransformerFactory";
    	 String value = "com.sun.org.apache.xalan.internal.xsltc.trax.TransformerFactoryImpl";
    	Properties props = System.getProperties();
    	props.put(key, value);
    	System.setProperties(props);
    }

}	
