package com.feedsky.search.conf;

import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.Hashtable;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Node;

/**
 * This class parses the XML document containing the information of Data Providers.
 * Used by Harvesting Tools.
 *
 * @author Dun Tan (tan_d@cs.odu.edu)
 * Modified by xiaoming Liu, Yang Zhao
 */

public class XMLDPReader implements NameList
{
    private ArrayList list;
    private Hashtable hashtable;
    
    private String  filePath;
    /**
     * Default Constructor --
     * Construct a new data provider reader that inherits Hashtable class
     *
     */
    public XMLDPReader()
    {
       //filePath = "resources/dataProvider.xml";
    	filePath =null;
    
    }
    /**
     * Construct a new data provider reader that inherits Hashtable class
     *
     */
    public XMLDPReader(String harvesterHome){
         filePath = harvesterHome + "/conf/dataProvider.xml";
        //System.out.println("In XMLDPReader: URI=" + url);
    }


    /**
     * Parsing the specified XML document containing the information of data providers
     *
     * @return None
     */
    private void initList() {
	Document doc = null;
	//list=new Hashtable();
         list = new ArrayList();
	try {
	    DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
	    DocumentBuilder builder = factory.newDocumentBuilder();

         //ClassLoader cl = getClass().getClassLoader();
             // Attempt to open an input stream to the configuration file.
          // The configuration file is considered to be a system
          // resource.
          java.io.InputStream in = new FileInputStream(filePath);

          /**if (cl != null) {
            in = cl.getResourceAsStream(filePath);
          }
          else {
            in = ClassLoader.getSystemResourceAsStream(filePath);
          }
            */
          // If the input stream is null, then the configuration file
          // was not found
          if (in == null) {
            throw new Exception("Data Provider configuration file '" +
                           filePath + "' not found");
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
		//System.out.println(root);

		for (Node node = doc.getDocumentElement().getFirstChild();
		     node != null; node = node.getNextSibling()) {

		    //System.out.println(node.getNodeName());

		    if (node.getNodeName().equals("DP")) {
			 //System.out.println("Processing DPs");
                        DPName name=new DPName();

			for (Node dp = node.getFirstChild();
			     dp != null; dp = dp.getNextSibling()) {
			    // System.out.println(dp.getNodeName());
			    if (dp.getNodeName().equals("ID")) {
                               if (dp.getFirstChild()!=null)
				    name.id = dp.getFirstChild().getNodeValue();
				 // System.out.println("= " + name.id);
			     }

			    if (dp.getNodeName().equals("SETS")) {
                    if (dp.getFirstChild()!=null)
				    name.sets  = dp.getFirstChild().getNodeValue();
				  //System.out.println("value = " + value);
			    }

			     if (dp.getNodeName().equals("LASTHARVESTTIME")) {
				if (dp.getFirstChild()!=null)
				    name.lastharvesttime  = dp.getFirstChild().getNodeValue();
				  // System.out.println("value = " + value);
			    }


			    if (dp.getNodeName().equals("BASEURL")) {
                    if (dp.getFirstChild()!=null)
				    name.baseURL  = dp.getFirstChild().getNodeValue();
				   // System.out.println("value = " + value);
			    }


  			    if (dp.getNodeName().equals("ACTIVE")) {
                    if (dp.getFirstChild()!=null)
				    if(dp.getFirstChild().getNodeValue().equals("yes"))
                        name.active=true;
                    else
                        name.active=false;
				  // System.out.println("value = " + value);
			    }

    			    if (dp.getNodeName().equals("HARVESTMETHOD")) {
                                if (dp.getFirstChild()!=null)
				    name.harvestMethod  = dp.getFirstChild().getNodeValue();
				//System.out.println("value = " + value);
			    }

	            if (dp.getNodeName().equals("METADATAFORMAT")) {
                         if (dp.getFirstChild()!=null)
				    name.metaFormat  = dp.getFirstChild().getNodeValue();
				//System.out.println("value = " + value);
			    }

		     
                    if (dp.getNodeName().equals("OAIVERSION")) {
                         if (dp.getFirstChild()!=null)
				    name.oaiversion  = dp.getFirstChild().getNodeValue();
					}
				//System.out.println("value = " + value);
				if (dp.getNodeName().equals("HARVESTINTERVAL")) {
                         if (dp.getFirstChild()!=null)
				    name.harvestinterval  = dp.getFirstChild().getNodeValue();
			    }

			}
			// Save the parsed information
			//list.put(name.id, name);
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
    	Document doc = null;
    	hashtable = new Hashtable();
           
    	try {
    	    DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
    	    DocumentBuilder builder = factory.newDocumentBuilder();

             //ClassLoader cl = getClass().getClassLoader();
                 // Attempt to open an input stream to the configuration file.
              // The configuration file is considered to be a system
              // resource.
              java.io.InputStream in = new FileInputStream(filePath);

              /**if (cl != null) {
                in = cl.getResourceAsStream(filePath);
              }
              else {
                in = ClassLoader.getSystemResourceAsStream(filePath);
              }
                */
              // If the input stream is null, then the configuration file
              // was not found
              if (in == null) {
                throw new Exception("Data Provider configuration file '" +
                               filePath + "' not found");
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
    		//System.out.println(root);

    		     for (Node node = doc.getDocumentElement().getFirstChild();
    		     node != null; node = node.getNextSibling()) {

    		    //System.out.println(node.getNodeName());

    		     if (node.getNodeName().equals("DP")) {
    			 //System.out.println("Processing DPs");
                            DPName name=new DPName();
 
    		    	for (Node dp = node.getFirstChild();
    			     dp != null; dp = dp.getNextSibling()) {
    			    // System.out.println(dp.getNodeName());
    			    if (dp.getNodeName().equals("ID")) {
                                   if (dp.getFirstChild()!=null)
    				    name.id = dp.getFirstChild().getNodeValue();
    				 // System.out.println("= " + name.id);
    			     }

    			    if (dp.getNodeName().equals("SETS")) {
                        if (dp.getFirstChild()!=null)
    				    name.sets  = dp.getFirstChild().getNodeValue();
    				  //System.out.println("value = " + value);
    			    }

    			     if (dp.getNodeName().equals("LASTHARVESTTIME")) {
    				if (dp.getFirstChild()!=null)
    				    name.lastharvesttime  = dp.getFirstChild().getNodeValue();
    				  // System.out.println("value = " + value);
    			    }


    			    if (dp.getNodeName().equals("BASEURL")) {
                        if (dp.getFirstChild()!=null)
    				    name.baseURL  = dp.getFirstChild().getNodeValue();
    				   // System.out.println("value = " + value);
    			    }


      			    if (dp.getNodeName().equals("ACTIVE")) {
                        if (dp.getFirstChild()!=null)
    				    if(dp.getFirstChild().getNodeValue().equals("yes"))
                            name.active=true;
                        else
                            name.active=false;
    				  // System.out.println("value = " + value);
    			    }

        			    if (dp.getNodeName().equals("HARVESTMETHOD")) {
                                    if (dp.getFirstChild()!=null)
    				    name.harvestMethod  = dp.getFirstChild().getNodeValue();
    				//System.out.println("value = " + value);
    			    }

    	            if (dp.getNodeName().equals("METADATAFORMAT")) {
                             if (dp.getFirstChild()!=null)
    				    name.metaFormat  = dp.getFirstChild().getNodeValue();
    				//System.out.println("value = " + value);
    			    }

    		     
                        if (dp.getNodeName().equals("OAIVERSION")) {
                             if (dp.getFirstChild()!=null)
    				    name.oaiversion  = dp.getFirstChild().getNodeValue();
    					}
    				//System.out.println("value = " + value);
    				if (dp.getNodeName().equals("HARVESTINTERVAL")) {
                             if (dp.getFirstChild()!=null)
    				    name.harvestinterval  = dp.getFirstChild().getNodeValue();
    			    }

    			     }
    			// Save the parsed information
    			 hashtable.put(name.id, name);
    		    }
    		}
    	    }
    	    else
    		System.out.println("root is null");
    	}
    	else
    	    System.out.println("doc is null");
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

    /**
     * This main function demonstrates class DPReader
     * @param args the URI of the XML document
     * @return None
     */
    public static void main(String args[])
    {

	    XMLDPReader dpr = new XMLDPReader();
	    System.out.println("Instantiate");

    }
}










