package com.feedsky.rss;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.Iterator;
import java.util.List;

import org.apache.log4j.Logger;

import com.feedsky.bdb.domain.SourceItem;
import com.feedsky.parser.ParserFactory;
import com.feedsky.util.EncodeDetectUtil;
import com.feedsky.util.FileUtil;
import com.sun.syndication.feed.synd.SyndFeed;
import com.sun.syndication.io.FeedException;
import com.sun.syndication.io.SyndFeedInput;
import com.sun.syndication.io.SyndFeedOutput;
import com.sun.syndication.io.XmlReader;
//http://blog.fallseir.com/feed/
public final class RssReader {

	private static Logger logger = Logger.getLogger(RssReader.class);

	private static final String UTF_8 = "UTF-8";

	public static final String FEED_TYPE_ATOM_1_0 = "atom_1.0";

	public static final String FEED_TYPE_ATOM_0_3 = "atom_0.3";

	public static final String FEED_TYPE_RSS_2_0 = "rss_2.0";

	public static final String MAP_KEY_ITEM_LIST = "itemStringList";

	public static SyndFeed parserFeed(byte[] b) throws Exception {
		return parserFeed(b, UTF_8);
	}

	public static void main(String[] args) throws Exception {
		String [] urls = {
				"http://www.eseiryokuzai.com/blog/index.xml",
				"http://wangchonglin.bokee.com/rss2.xml",
				"http://www.blog.163.com/93972080/rss/",
				"http://www.ak163.com/blog/rss2.asp?id=2",
				"http://photo.hexun.com/legoogle/rss.aspx",
				"http://www.dianziren.com/rss.xml",
				"http://uc87039119.anyp.cn/blog/rssbase.aspx?for=feedsky",
				"http://blog.blueidea.com/rss/php/",
				"http://www.28star.com/blog/feed.asp",
				"http://shiningray.cnblogs.com/rss.aspx",
				"http://www.cnblogs.com/czhenq/rss.aspx",
				"http://www.intozgc.com/xml/rss_hard.xml",
				"http://bulaoge.com/atom1.0.blg?uid=222",
				"http://www.cnblogs.com/cuihongyu3503319/commentsrss.aspx",
				"http://rss.mydrivers.com/cpu_hard_test.xml",
				"http://feeds.feedburner.com/Src/Blog",
				"http://avaself.blogbus.com/index.rdf",
				"http://www.cankao.com/html/rss_gg0.xml",
				"http://www.cnblogs.com/Terrylee/rss.aspx",
				"http://you.bbs.us/blog/rss2.asp?usr=??",
				"http://www.ansys.org.cn/bbs/ansys_rss2.asp?boardid=27",
				"http://feeds.feedburner.com/hotbookcn",
				"http://feed43.com/7083114552053808.xml",
				"http://www.rayli.com.cn/news/0006.xml",
				"http://feeds.feedburner.com/sdlyi",
				"http://feed.feedsky.com/sdlyi",
				"http://www.365key.com/rss/shooven",
				"http://www.zuola.com/weblog/feedrss2.asp",
				"http://www.pkblogs.com/ie01/atom.xml",
				"http://new.sh18.com/comments/feed/",
				"http://angelwp007.prophp.org/feed.php"	
		};
		
				
/*		try{
			SyndFeed src1 = ParserFactory.parserFeed(bytes,"UTF-8","http://webleon.org/rss.xml");
			SyndFeed itemSrc1 = (SyndFeed)src1.clone();
			System.out.println(itemSrc1.getTitle());
		}catch(Exception e){
			e.printStackTrace();
		}*/
		
			
			byte[] bytes = FileUtil.readFile("c:\\feed.xml");
			String encode = EncodeDetectUtil.encodeName[EncodeDetectUtil.getInstance().detectEncoding(bytes)];
			SyndFeed src = RssReader.parserFeed(bytes, encode);
			SyndFeedOutput output = new SyndFeedOutput();
			// 转换成rss2.0格式输出
			src.setFeedType(RssReader.FEED_TYPE_RSS_2_0);
			// feed内容
			try{
				//SyndFeed itemSrc = Test.parserFeed(bytes, encode);;
				SyndFeed itemSrc = (SyndFeed)src.clone();
				System.out.println(itemSrc.getLink());
				System.out.println(itemSrc.getTitle());
				System.out.println(itemSrc.getDescription());
				
				
				List items = output.getRssItems(itemSrc);
				for (Iterator iter = items.iterator(); iter.hasNext();) {
					com.sun.syndication.feed.rss.Item item = (com.sun.syndication.feed.rss.Item) iter.next();
				    //System.out.println(	item.getContent() );
					String str = item.getItemString();
					//System.out.println(str);
				}
				
				//System.out.println(output.outputString(src));
				//System.out.println("OK");
			}catch(Exception e){
				e.printStackTrace();
			}
//		SyndFeed src;
//		for (int i=0 ; i < urls.length; i++) {
//			try {
//				src = Test.parserFeed(urls[i]);
//				SyndFeedOutput output = new SyndFeedOutput();
//				// 转换成rss2.0格式输出
//				src.setFeedType(Test.FEED_TYPE_RSS_2_0);
//				// feed内容
//				System.out.println(output.outputString(src));
//				//
//				List items = output.getRssItems(src);
//				com.sun.syndication.feed.rss.Item rssItem;
//				if (items != null)
//					for (int k = 0, n = items.size(); k < n; k++) {
//						rssItem = (com.sun.syndication.feed.rss.Item) items
//								.get(k);
//						System.out.println(rssItem.getItemString());
//					}
//			} catch (Exception e) {
//				// TODO Auto-generated catch block
//				e.printStackTrace();
//			}
//		}
	}
	
	public static SyndFeed parserFeed(String url) {
		SyndFeed feed = null;
		URL feedUrl;
		try {
			feedUrl = new URL(url);
			SyndFeedInput input = new SyndFeedInput();
	        feed = input.build(new XmlReader(feedUrl));
		} catch (Exception e) {
			e.printStackTrace();
		}
		return feed;
	}
	/**
	 * 
	 * @param b
	 * @param encoding
	 * @return
	 * @throws Exception 
	 */
	public static SyndFeed parserFeed(byte[] b, String encoding) throws Exception {
		InputStream is = null;
		XmlReader xmlReader;
		SyndFeed feed = null;
		try {
			is = new ByteArrayInputStream(b);
			xmlReader = new XmlReader(is, encoding);
			SyndFeedInput input = new SyndFeedInput();
			feed = input.build(xmlReader);
			xmlReader = null;
		} catch (Exception e) {
				throw new Exception("parse error!");
		}  finally {
			if (is != null) {
				try {
					is.close();
				} catch (IOException e) {
					// e.printStackTrace();
				}
				is = null;
			}
		}
		return feed;
	}
}
