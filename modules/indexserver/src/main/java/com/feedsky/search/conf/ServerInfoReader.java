package com.feedsky.search.conf;

import java.io.File;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.Hashtable;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

public class ServerInfoReader implements NameList{
    private String FILE_PATH = "./cluster.xml";
    //public static final String FILE_PATH = "resources/cluster.xml";
    
    private ArrayList serverInfoList=null;
    private Hashtable serverInfoTable=null;
    public ServerInfoReader(){
    	
    }
    
    public void setFILE_PATH(String file_path) {
		FILE_PATH = file_path;
	}
    
	private void  initServerInfoList(){
    	Document doc = null;
    	//ArrayList serverInfoList =null;
    	try {
    	    DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
    	    DocumentBuilder builder = factory.newDocumentBuilder();
   
    	      // resource.
            java.io.InputStream in = new FileInputStream(new File(FILE_PATH));
             if (in == null) {
               System.out.println("Cluster configuration file '" +  FILE_PATH  + "' not found");
               return;
             }
             
       	    doc = builder.parse(in);
   	     }catch (Exception err) {
   	        System.err.println("Exception in getServerInfoList() ServerInfoReader: " + err);
   	     }
   	     
   	    
   	      serverInfoList = parseXML(doc);
   	     
    }
    
    private  ArrayList parseXML(Document doc){
       if(doc==null)
      	 return null;
    
       ArrayList list = new ArrayList();
     
       Element root = doc.getDocumentElement();
       NodeList serverNodeList = root.getElementsByTagName("SERVER");
       
       for(int i=0; i < serverNodeList.getLength(); i++){
         ServerInfo serverInfo = new ServerInfo();
        
       	 Element serverElement = (Element)serverNodeList.item(i);
       	 NodeList nList = serverElement.getChildNodes();
       	 
       	 for(int k=0; k <nList.getLength(); k++){
       	   Node n = nList.item(k);	
       	 
       	   if(n.getNodeType() == Node.ELEMENT_NODE){
       	   	 String tagName = n.getNodeName();
       	     
       	      
       	   	  if(tagName.equalsIgnoreCase("ipaddr")){
       	         Node textNode = n.getFirstChild();
       	         serverInfo.setIpAddr(textNode.getNodeValue());
       	   	  }
       	   	  else if(tagName.equalsIgnoreCase("port")){
      	         Node textNode = n.getFirstChild();
      	         serverInfo.setPortNum(textNode.getNodeValue());
      	   	  }
       	   	  else if(tagName.equalsIgnoreCase("hostname")){
      	         Node textNode = n.getFirstChild();
      	         serverInfo.setHostName(textNode.getNodeValue());
      	   	  }
       	   	  
       	   }      	   
       	 }
       	 
       	 if(serverInfo.getIpAddr() != null )
       	 	list.add(serverInfo);
       }
       
    	return list;
    }
    
    
    public ArrayList getNameList(){
    	initServerInfoList();
    	return serverInfoList;
    }
    
    public Hashtable getNameTable(){
    	return serverInfoTable;
    }
}
