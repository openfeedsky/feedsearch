package com.feedsky.search.conf;

import java.util.*;
import org.w3c.dom.*;
import javax.xml.parsers.*;

/**
 *Author:Xiaoming Liu
 * Modified by Xuemei Li
 */ 

public class XMLSearchFieldReader implements NameList
{
    private ArrayList list;
    private Hashtable hashtable;
    
    String xmlsearchField;
    /**
     * Default Constructor --
     * Construct a new xml searchField reader that inherits Hashtable class
     *
     */
    public XMLSearchFieldReader()
    {
        this("resources/searchFields.xml");
    }
    /**
     * Construct a new xml searchField reader that inherits Hashtable class
     *
     */
    public XMLSearchFieldReader(String searchField){
        xmlsearchField=searchField;
    }


    /**
     * Parsing the specified XML document containing the information of searchfields
     *
     * @return None
     */
    private void initList() {
	Document doc = null;
         list=new ArrayList();
	try {
	    DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
	    DocumentBuilder builder = factory.newDocumentBuilder();
	    //        ClassLoader c1=getClass().getClassLoader();         
	  
          // Attempt to open an input stream to the configuration file.
          // The configuration file is considered to be a system
          // resource.
          java.io.InputStream in;
	  in=getClass().getClassLoader().getResource(xmlsearchField).openStream();//every time it will reload the file again
	  // if (c1!=null){
	  //    in=c1.getResourceAsStream(xmlsearcher);
	  // }
	  //else{
	  //    in=ClassLoader.getSystemResourceAsStream(xmlsearcher);
	  // }

          // If the input stream is null, then the configuration file
          // was not found
          if (in == null) {
            throw new Exception("SearchField configuration file '" +
                           xmlsearchField + "' not found");
              }
	  
    	    doc = builder.parse(in);
	    } catch (Exception err) {
	    System.err.println("An error occurred: " + err);
	}

	// Now, we have the DOM tree
	if (doc != null) {
	    String root = doc.getDocumentElement().getTagName();
	    // Accessing the information needed
	    if (root != null) {

		for (Node node = doc.getDocumentElement().getFirstChild();
		     node != null; node = node.getNextSibling()) {
            
		    if (node.getNodeName().equals("FIELD")) {
                   //SearchFieldName name=new SearchFieldName();
		        String name = null;
			    for (Node searchField = node.getFirstChild();
			        searchField != null; searchField = searchField.getNextSibling()) {

			        if (searchField.getNodeName().equals("NAME")) {
                               if (searchField.getFirstChild()!=null)
				       name = searchField.getFirstChild().getNodeValue();
			   
			        }
			   }
			   // Save the parsed information
			   if(name != null)
			       list.add(name);
		    }
		}
	   }
	    else
		System.out.println("root is null");
	}
	else
	    System.out.println("doc is null");
    }

    private void initTable() {
 
        }
    /**
     * Return parse results
     */

     public ArrayList getNameList(){
     	initList();
        return list;
     }
     
     public Hashtable getNameTable(){
     	initTable();
     	return hashtable;
     }
 
}
