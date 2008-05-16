<%@ page language="java" import="java.util.*" pageEncoding="utf-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<%
String path = request.getContextPath();
String basePath = request.getScheme()+"://"+request.getServerName()+":"+request.getServerPort()+path+"/";
%>

<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN">
<html>
  <head>
    <base href="<%=basePath%>">
    
    <title>My JSP 'fenlei.jsp' starting page</title>
    
	<meta http-equiv="pragma" content="no-cache">
	<meta http-equiv="cache-control" content="no-cache">
	<meta http-equiv="expires" content="0">    
	<meta http-equiv="keywords" content="keyword1,keyword2,keyword3">
	<meta http-equiv="description" content="This is my page">
	<!--
	<link rel="stylesheet" type="text/css" href="styles.css">
	-->

  </head>
  
  <body>
    分类测试: <br><table width="865" border="1" height="470">
<tbody><tr>
<td><form action="classify" method="POST">
    <textarea wrap="soft" cols="90" rows="20" name="text"><%if(request.getAttribute("content")!=null) {%><%=request.getAttribute("content")%><%}%></textarea>
    <br>
    <br>
    <input type="submit" name="确认">
    </form>
</td>
<td>测试样本：<br>
<a href="http://www.cheshi.com.cn/" title="汽车" target="_blank">C000007汽车</a></br>
<a href="http://finance.sina.com.cn/" target="_blank">C000008财经</a></br>
<a href="http://blog.donews.com/keso/" target="_blank">C000010IT</a></br>
<a href="http://health.sohu.com/" target="_blank">C000013健康</a></br>
<a href="http://sports.sohu.com/" target="_blank">C000014体育</a></br>
<a href="http://www.tuniu.com/" target="_blank">C000016旅游</a></br>
<a href="http://edu.sina.com.cn/" target="_blank">C000020教育</a></br>
<a href="http://so.jobui.com/search.php?jobKw=&amp;cityKw=%E5%8C%97%E4%BA%AC&amp;indSort=0%E5%8C%BB%E7%96%97%2F%E4%BF%9D%E5%81%A5%2F%E7%BE%8E%E5%AE%B9%2F%E5%8D%AB%E7%94%9F%E6%9C%8D%E5%8A%A1" target="_blank">C000022招聘</a></br>
<a href="http://book.sina.com.cn/" target="_blank">C000023文化</a></br>
<a href="http://jczs.news.sina.com.cn/" target="_blank">C000024军事</a></br>

</td>
</tr>
</tbody></table><br>
   
   
    <c:if test="${not empty fenlei}">
    	 该篇文章属于分类:
    	<font color="red">${ fenlei }</font><br/>
    </c:if>
    
    
    <table border=1>
    	<c:forEach items="${clazzScoreList}" var="clazzScore" >
    		<tr><td>${ clazzScore.clazzChinese }(${ clazzScore.clazzCode })</td><td>${ clazzScore.score }</td></tr>
    	</c:forEach>
    </table>
  
  </body>
</html>
