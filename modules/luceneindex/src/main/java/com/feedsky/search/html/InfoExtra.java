package com.feedsky.search.html;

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
	private static Logger logger = Logger.getLogger(InfoExtra.class);
	//private Parser parser;
	//private String html;
	
/*	public static void main(String[] args) {
		String html="<img src='img/china.jsp' width=10 higth=30 />";
		InfoExtra ie = new InfoExtra(html);
		try {
			List imglist = ie.getImgList();
			System.out.println((ImageTag)imglist.get(0));
		} catch (ParserException e) {}
	}

	public InfoExtra(String html) {
		parser = new Parser();
		this.html = html;
		try {
			init();
		} catch (Exception e) {
			logger.info("parser error! " + e);
		}
	}

	public void init() throws Exception {
		parser.setEncoding("utf-8");
		parser.setInputHTML(html);
	}*/

	// 提取媒体文件并封装成 List
	public List getMediaList(String html) throws ParserException {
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
			mediaList.add(mediaTag.toTagHtml());
		}
		return mediaList;
	}

	public NodeList getLinkList(String html) throws ParserException {
		Parser parser = new Parser();
		parser.setEncoding("utf-8");
		parser.setInputHTML(html);
		
		NodeClassFilter filter = new NodeClassFilter(LinkTag.class);
		NodeList nlist = parser.extractAllNodesThatMatch(filter);
		return nlist;
	}

	public List<ImageTag> getImgList(String html) throws ParserException{
		Parser parser = new Parser();
		parser.setEncoding("utf-8");
		parser.setInputHTML(html);
		
		NodeClassFilter imgFilter = new NodeClassFilter (ImageTag.class); 
		NodeList imgTagList =parser.extractAllNodesThatMatch (imgFilter);
		ArrayList<ImageTag> imgsList = new ArrayList();
		for (int i = 0; i < imgTagList.size(); i++) {
			ImageTag img = (ImageTag)imgTagList.elementAt(i);
			String width = img.getAttribute("width");
			String heigth = img.getAttribute("height");
			
		/*	try {
				Integer iWidth= Integer.valueOf(width);
				Integer iHeigth= Integer.valueOf(heigth);
				if(((iWidth!=null&&iWidth>100)||(iHeigth!=null&&iHeigth>100))){
					imgsList.add(img);
				}
			} catch (NumberFormatException e) {}*/
			
			imgsList.add(img);
		}
		 
		return imgsList;
	}
}

// InfoExtra.getMediaList
// System.out.println("video:" + mediaTag.getAttribute("src"));
// System.out.println("vars:" + mediaTag.getAttribute("flashvars"));
/*
 * // 识别文件格式 // type="application/x-shockwave-flash" if
 * (mediaTag.getAttribute("flashvars") != null) {
 * mediaList.add(mediaTag.getAttribute("src") + "?"+
 * mediaTag.getAttribute("flashvars")); } else {
 * mediaList.add(mediaTag.getAttribute("src"));
 * videoType.add(mediaTag.getAttribute("type")); }
 */

/*
 * //title //author //category 部分具备 //description //content 部分有 //time //link
 * //识别feedburner feedsky 链接 //site //区别feedsky feedburner 地址链接
 * 
 * //keyword 标题 分类 内容分别图区 //img 消除重复 识别大图 //video (rm,wmv,flash) //标记字 加粗字
 * 
 * 
 * public static void main(String[] args) {
 * IceClientFactory.getInstance().initIce(""); String iceProxy =
 * LuceneConstants.ICE_PROXY; try { int tCout=0; int aCout=0; int dCout=0; int
 * cCout=0; int caCout=0; int dAndc=0; int vcout =0;
 * 
 * ArrayList mediaList = new ArrayList(); HashSet videoType = new HashSet(); for
 * (int i = 0; i <1500; i++) { SrcItem srcItem =
 * IceClientFactory.getInstance().getSrcFeedDatabaseManagerPrx(iceProxy).loadSrcItemForStat(0,
 * i);
 * 
 * System.out.println("------------------------title---------------------------");
 * String title = StringUtils.substringBetween(srcItem.itemContext, "<title>","</title>" );
 * if(title!=null) System.out.println(title);tCout++;
 * 
 * System.out.println("------------------------author---------------------------");
 * String author = StringUtils.substringBetween(srcItem.itemContext, "<author>","</author>" );
 * if(author!=null) System.out.println(author);aCout++;
 * 
 * System.out.println("------------------------category---------------------------");
 * String category = StringUtils.substringBetween(srcItem.itemContext, "<category>","</category>" );
 * if(category!=null) System.out.println(category);caCout++;
 * 
 * //System.out.println("------------------------description---------------------------");
 * String description = StringUtils.substringBetween(srcItem.itemContext, "<description>","</description>" );
 * //System.out.println(LuceneUtil.html2Text(srcItem.itemContext));
 * if(description!=null&&!StringUtils.isEmpty(description)) { description =
 * description.replaceAll("&lt;", "<"); description =
 * description.replaceAll("&gt;", ">"); //System.out.println(description);
 * 
 * //System.out.println("------------------------link---------------------------");
 * //提取 Img try { NodeClassFilter filter = new NodeClassFilter (LinkTag.class);
 * Parser parser = new Parser (); parser.setInputHTML(description); NodeList
 * list = parser.extractAllNodesThatMatch (filter); for (int j = 0; j <
 * list.size (); j++){ System.out.println ("link:"+list.elementAt (j).toHtml
 * ()); LinkTag link = (LinkTag)list.elementAt (j); System.out.println
 * ("link:"+link.getLinkText()); System.out.println (link.getLink()); } //
 * System.out.println("------------------------link
 * end---------------------------");
 * System.out.println("------------------------Img---------------------------------");
 * NodeClassFilter imgFilter = new NodeClassFilter (ImageTag.class); Parser
 * parser1 = new Parser (); parser1.setInputHTML(description); NodeList imgList =
 * parser1.extractAllNodesThatMatch (imgFilter); for (int j = 0; j <
 * imgList.size (); j++){ //System.out.println ("link:"+list.elementAt
 * (j).toHtml ()); ImageTag link = (ImageTag)imgList.elementAt (j);
 * System.out.println ("img:"+link.getAttribute("alt")); System.out.println
 * ("width:"+link.getAttribute("width")); System.out.println
 * ("higth:"+link.getAttribute("height")); System.out.println
 * (link.getImageURL()); } System.out.println("------------------------Img
 * end---------------------------------"); //
 * System.out.println("------------------------link
 * end---------------------------");
 * System.out.println("------------------------video---------------------------------");
 * NodeClassFilter videoFilter = new NodeClassFilter (mediaTag.class); Parser
 * parser1 = new Parser (); parser1.setInputHTML(description);
 * 
 * PrototypicalNodeFactory factory = new PrototypicalNodeFactory ();
 * factory.registerTag(new mediaTag ()); parser1.setNodeFactory(factory);
 * 
 * NodeList imgList = parser1.extractAllNodesThatMatch (videoFilter); for (int j =
 * 0; j < imgList.size (); j++){ System.out.println ("link:"+imgList.elementAt
 * (j).toHtml ()); mediaTag link = (mediaTag)imgList.elementAt (j);
 * System.out.println ("video:"+link.getAttribute("src")); System.out.println
 * ("vars:"+link.getAttribute("flashvars")); //识别文件格式
 * //type="application/x-shockwave-flash"
 * if(link.getAttribute("flashvars")!=null){
 * mediaList.add(link.getAttribute("src")+"?"+link.getAttribute("flashvars"));
 * }else{ mediaList.add(link.getAttribute("src"));
 * videoType.add(link.getAttribute("type")); }
 * 
 * vcout++; } System.out.println("------------------------video
 * end---------------------------------"); } catch (ParserException e) { // TODO
 * Auto-generated catch block e.printStackTrace(); } }
 * 
 * if(description!=null)dCout++;
 * System.out.println("------------------------content---------------------------");
 * 
 * String content = StringUtils.substringBetween(srcItem.itemContext, "<content:encoded","</content:encoded>" );
 * 
 * //System.out.println(LuceneUtil.html2Text(srcItem.itemContext));
 * if(content==null){ content = srcItem.itemContext; content =
 * content.replaceAll("&lt;", "<"); content = content.replaceAll("&gt;", ">");
 * System.out.println(content); }else if(!StringUtils.isEmpty(content)){
 * cCout++; content = content.replaceAll("&lt;", "<"); content =
 * content.replaceAll("&gt;", ">"); System.out.println(content); }
 * 
 * if(description!=null&& content!=null)dAndc++; }
 * System.out.println("标题:"+tCout+" 作者:"+aCout+" 描述:"+dCout+" 内容:"+cCout+"
 * 目录:"+caCout +" 描述+内容:"+dAndc +" Video:"+vcout); } catch (DatabaseError e) { //
 * TODO Auto-generated catch block e.printStackTrace(); } catch (RuntimeError e) { //
 * TODO Auto-generated catch block e.printStackTrace(); } }
 */
