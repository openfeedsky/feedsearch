package com.feedsky.indexserver.html;

import java.util.ArrayList;
import java.util.List;

import org.apache.log4j.Logger;
import org.htmlparser.Parser;
import org.htmlparser.PrototypicalNodeFactory;
import org.htmlparser.filters.NodeClassFilter;
import org.htmlparser.tags.ImageTag;
import org.htmlparser.tags.LinkTag;
import org.htmlparser.util.NodeList;
import org.htmlparser.util.ParserException;

public class InfoExtra {

	public static List getMediaList(String html) throws ParserException {
		Parser parser = new Parser();
		parser.setEncoding("utf-8");
		parser.setInputHTML(html);
		
		ArrayList mediaList = new ArrayList();
		NodeClassFilter MediaFilter = new NodeClassFilter(MediaTag.class);
		PrototypicalNodeFactory factory = new PrototypicalNodeFactory();
		factory.registerTag(new MediaTag());
		parser.setNodeFactory(factory);

		NodeList tagList = parser.extractAllNodesThatMatch(MediaFilter);
		for (int j = 0; j < tagList.size(); j++) {
			MediaTag mediaTag = (MediaTag) tagList.elementAt(j);
			mediaList.add(mediaTag.toHtml());
		}
		return mediaList;
	}

	public static NodeList getLinkList(String html) throws ParserException {
		Parser parser = new Parser();
		parser.setEncoding("utf-8");
		parser.setInputHTML(html);
		
		NodeClassFilter filter = new NodeClassFilter(LinkTag.class);
		NodeList nlist = parser.extractAllNodesThatMatch(filter);
		return nlist;
	}

	public static List<ImageTag> getImgList(String html) throws ParserException{
		Parser parser = new Parser();
		parser.setEncoding("utf-8");
		parser.setInputHTML(html);
		
		NodeClassFilter imgFilter = new NodeClassFilter (ImageTag.class); 
		NodeList imgTagList =parser.extractAllNodesThatMatch (imgFilter);
		ArrayList<ImageTag> imgsList = new ArrayList();
		for (int i = 0; i < imgTagList.size(); i++) {
			ImageTag img = (ImageTag)imgTagList.elementAt(i);
			
			try {
				String width = img.getAttribute("width");
				String heigth = img.getAttribute("heigth");
				
				if(width!=null){
					int iWidth = Integer.valueOf(width);
					if(iWidth<20) continue;
				}
				
				if(heigth!=null){
					int iHeigth = Integer.valueOf(heigth);
					if(iHeigth<10) continue;
				}
			} catch (Exception e) {}
			imgsList.add(img);
		}
		 
		return imgsList;
	}
}