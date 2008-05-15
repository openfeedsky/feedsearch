package com.feedsky.search.util;

import java.util.regex.Pattern;

import org.htmlparser.Node;
import org.htmlparser.NodeFilter;
import org.htmlparser.Parser;
import org.htmlparser.util.NodeList;

public class LuceneUtil {
	
	public static boolean isTime(String start) {
		//TODO 验证时间格式是否准确 2007-07-31 00:00:00
		if(start!=null&&!"".equals(start.trim())) return true;
		return false;
	}
	
/*	public static String getIntro(Query query,String content,String fieldName) throws Exception{
		QueryScorer scorer = new QueryScorer(query);
		Highlighter highlighter = new Highlighter(scorer);
		
		highlighter.setTextFragmenter(new SimpleFragmenter(300));
		String result = highlighter.getBestFragment(new CnAnalyzer(), fieldName, content);
        return result;
}*/
	
	
	public static String toHtml(String inputHtml){
		inputHtml = inputHtml.replaceAll("&lt;", "<").replaceAll("&gt;",">");
		return inputHtml;
	}
	
	public static String html2Text(String inputString) {
	      String htmlStr = inputString; //含html标签的字符串
	      String textStr ="";
	      java.util.regex.Pattern p_script;
	      java.util.regex.Matcher m_script;
	      java.util.regex.Pattern p_style;
	      java.util.regex.Matcher m_style;
	      java.util.regex.Pattern p_html;
	      java.util.regex.Matcher m_html;
	      
//	      java.util.regex.Pattern p_ltgt;
//	      java.util.regex.Matcher m_ltgt;
	      
	      try {
	    	  htmlStr = inputString.replaceAll("&lt;", "<").replaceAll("&gt;",">");
	    	  
	    	  
	    	  String regEx_script = "<[\\s]*?script[^>]*?>[\\s\\S]*?<[\\s]*?\\/[\\s]*?script[\\s]*?>"; //定义script的正则表达式{或<script[^>]*?>[\\s\\S]*?<\\/script> }
	    	  String regEx_style = "<[\\s]*?style[^>]*?>[\\s\\S]*?<[\\s]*?\\/[\\s]*?style[\\s]*?>"; //定义style的正则表达式{或<style[^>]*?>[\\s\\S]*?<\\/style> }
	          String regEx_html = "<[^>]+>"; //定义HTML标签的正则表达式
	          
//	          String regEx_ltgt = "&lt;[^&gt;]+&gt;";
	          
	          p_script = Pattern.compile(regEx_script,Pattern.CASE_INSENSITIVE);
	          m_script = p_script.matcher(htmlStr);
	          htmlStr = m_script.replaceAll(""); //过滤script标签

	          p_style = Pattern.compile(regEx_style,Pattern.CASE_INSENSITIVE);
	          m_style = p_style.matcher(htmlStr);
	          htmlStr = m_style.replaceAll(""); //过滤style标签
	       
	          p_html = Pattern.compile(regEx_html,Pattern.CASE_INSENSITIVE);
	          m_html = p_html.matcher(htmlStr);
	          htmlStr = m_html.replaceAll(""); //过滤html标签
	       
	          
	          
//	          p_ltgt = Pattern.compile(regEx_ltgt,Pattern.CASE_INSENSITIVE);
//	          m_ltgt = p_ltgt.matcher(htmlStr);
//	          htmlStr = m_ltgt.replaceAll(""); //过滤html标签
	          textStr = htmlStr.replaceAll("&nbsp;", "");
	          textStr = textStr.replaceAll("nbsp;", "");
	          textStr = textStr.replaceAll("&amp;", "");
	          textStr = textStr.replaceAll("\n\\s*\\r", "");
	          textStr = textStr.replaceAll("http://([\\w-]+\\.)+[\\w-]+(/[\\w- ./?%&=]*)?", "");
	          
	          
	          //textStr = textStr.replaceAll("&*;", "");
	          
	       
	      }catch(Exception e) {
	                  System.err.println("Html2Text: " + e.getMessage());
	      }
	      
	      return textStr;//返回文本字符串
	    }
	
	public static String extractText(String inputHtml) throws Exception {
        StringBuffer text = new StringBuffer();
        
        if(inputHtml==null|"".equals(inputHtml)){
        	return "";
        }
        
        Parser parser = Parser.createParser(inputHtml,null);
        // 遍历所有的节点
        NodeList nodes = parser.extractAllNodesThatMatch(new NodeFilter() {
            public boolean accept(Node node) {
                return true;
            }
        });

        if(nodes!=null){
	        for (int i = 0; i < nodes.size(); i++) {
	        	Node node = nodes.elementAt(i);
	        	String nodeText=node.toPlainTextString();
/*	        	
		        // text.append(nodeText.replace("、", " "));
	        	String regex = "[^\u4E00-\u9fa5]+";
	        	//String regex = "[^a-zA-Z-\u4E00-\u9fa5]{1,}";
	        	//String regex="([[([^=]*)(=[^\]]*)?\][\s\S]*?\[/\1\])";
	        	//|(?<lj>(?=[^\u4E00-\u9FA5\uFE30-\uFFA0,."");])<a\s+[^>]*>[^<]{2,}</a>(?=[^\u4E00-\u9FA5\uFE30-\uFFA0,."");]))|(?<Style><style[\s\S]+?/style>)|(?<select><select[\s\S]+?/select>)|(?<Script><script[\s\S]*?/script>)|(?<Explein><\!\-\-[\s\S]*?\-\->)|(?<li><li(\s+[^>]+)?>[\s\S]*?/li>)|(?<Html></?\s*[^> ]+(\s*[^=>]+?=['""]?[^""']+?['""]?)*?[^\[<]*>)|(?<Other>&[a-zA-Z]+;)|(?<Other2>\#[a-z0-9]{6})|(?<Space>\s+)|(\&\#\d+\;)
		        String replaceText = nodeText.replaceAll(regex, ",");
		        
		        	String regex2="&[^;]*;";
		        // &.*?;
		        replaceText = nodeText.replaceAll(regex2, " ");
		        
		        String regex2=",+";
		        String replaceText2 = replaceText.replaceAll(regex2, ",");*/
	        	String content = nodeText.replaceAll("\\<.*?\\>", "");
	        	content = nodeText.replaceAll("<br />", "");

		        text.append(content);
			}
        }
        
        String resultText=null;
        
        if(text.length()>=500){
        	resultText = (text.toString()).substring(0, 500);
        }else{
        	resultText = text.toString();
        }
        
        return resultText;
    }

}
