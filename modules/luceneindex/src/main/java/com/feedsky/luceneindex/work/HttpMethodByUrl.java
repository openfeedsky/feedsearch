package com.feedsky.luceneindex.work;

import java.io.IOException;
import java.net.ConnectException;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;

import org.apache.commons.httpclient.ConnectTimeoutException;
import org.apache.commons.httpclient.HttpClient;
import org.apache.commons.httpclient.HttpException;
import org.apache.commons.httpclient.methods.GetMethod;
import org.apache.log4j.Logger;

import com.feedsky.httpClient.HttpMethodThread;
import com.feedsky.util.EncodeDetectUtil;
import com.feedsky.util.EncryptUtil;
import com.feedsky.util.StringUtils;

public class HttpMethodByUrl
{
    private static Logger logger = Logger.getLogger(com.feedsky.luceneindex.work.HttpMethodByUrl.class);
    private HttpClientResult result;


    public static void main(String args[]) throws IOException
    {
        HttpMethodByUrl test = new HttpMethodByUrl("http://www.sina.com.cn");
        HttpClientResult result = test.work();
        if("OK".equals(result.getHttpResultString())){
        	System.out.println(new String (result.getBytes(),result.getEncoding()));
        }else{
        	System.out.println(new String (result.getHttpResultString()));
        }
    }

    
    public HttpMethodByUrl(String url)
    {
        result = new HttpClientResult(url);
    }

    public HttpClientResult work()
    {
        GetMethod method;
        byte bytes[] = (byte[])null;
        int resultCode = 0;
        method = null;
        HttpClient httpClient = null;
        try
        {
            httpClient = new HttpClient();
            httpClient.getParams().setParameter("http.socket.timeout", new Integer(60000));
            httpClient.getParams().setParameter("http.connection.timeout", new Integer(60000));
            method = new GetMethod(StringUtils.Utf8URLencode(result.getUrl()));
            method.setFollowRedirects(true);
            method.addRequestHeader("User-Agent", "Mozilla 5.0 (compatible; Feedsky crawler /1.0; http://www.feedsky.com)");
            method.getParams().setParameter("http.method.retry-handler", HttpMethodThread.ValueOfParameters.VALUE_RETRY_HANDLER);
            resultCode = httpClient.executeMethod(method);
            if(resultCode == 200)
            {
                if(method.getResponseHeader("Content-Type") != null)
                    result.setContentType(method.getResponseHeader("Content-Type").getValue());
                bytes = EncryptUtil.loadXmlFileBytes(method.getResponseBodyAsStream());
                if(bytes != null && bytes.length > 0)
                {
                    result.setByteLength(bytes.length);
                    String feedEncode = EncodeDetectUtil.encodeName[EncodeDetectUtil.getInstance().detectEncoding(bytes)];
                    result.setEncoding(feedEncode);
                    result.setBytes(bytes);
                    result.setMessageDigest(EncryptUtil.toHexString(EncryptUtil.digest(bytes, "MD5")));
                    result.setHttpResultCode(resultCode);
                    result.setHttpResultString(method.getStatusText());
                } else
                {
                    result.setHttpResultCode(703);
                    result.setHttpResultString("get content is empty!");
                }
            } else
            {
                result.setHttpResultCode(resultCode);
                result.setHttpResultString(method.getStatusText());
            }
        }
        catch(HttpException e)
        {
            result.setHttpResultCode(600);
            result.setHttpResultString(e.toString());
            logger.info(e);

        }
        catch(IOException e)
        {
            if(e instanceof SocketException)
            {
                if("Connection reset".equals(e.getMessage()))
                {
                    resultCode = 603;
                    result.setHttpResultString(e.toString());
                    logger.info(e.getMessage());
                } else
                if(e instanceof ConnectException)
                {
                    resultCode = 605;
                    result.setHttpResultString(e.toString());
                    logger.info(e.getMessage());
                } else
                {
                    resultCode = 608;
                    result.setHttpResultString(e.toString());
                    logger.info(e);
                }
            } else
            if(e instanceof SocketTimeoutException)
            {
                resultCode = 601;
                result.setHttpResultString(e.toString());
                logger.info(e);
            } else
            if(e instanceof UnknownHostException)
            {
                resultCode = 604;
                result.setHttpResultString(e.toString());
                logger.error(e);
            } else
            if(e instanceof ConnectTimeoutException)
            {
                resultCode = 607;
                result.setHttpResultString(e.toString());
                logger.info(e);
            } else
            {
                resultCode = 601;
                result.setHttpResultString(e.toString());
                logger.info(e);
            }
            result.setHttpResultCode(resultCode);
        
        }
        catch(Throwable e)
        {
            result.setHttpResultCode(602);
            result.setHttpResultString(e.toString());
            logger.error(e);
            
        }
        if(method != null)
            method.releaseConnection();
        if(method != null)
            method.releaseConnection();
        return result;
    }
    
    public class HttpClientResult
    {
    	private String url;
        private String encoding;
        private String contentType;
        private byte bytes[];
        private int byteLength;
        private String messageDigest;
        private int httpResultCode;
        private String httpResultString;

        public HttpClientResult(String url)
        {
            this.url = url;
        }

        public int getByteLength()
        {
            return byteLength;
        }

        public void setByteLength(int byteLength)
        {
            this.byteLength = byteLength;
        }

        public byte[] getBytes()
        {
            return bytes;
        }

        public void setBytes(byte bytes[])
        {
            this.bytes = bytes;
        }

        public String getEncoding()
        {
            return encoding;
        }

        public void setEncoding(String encoding)
        {
            this.encoding = encoding;
        }

        public int getHttpResultCode()
        {
            return httpResultCode;
        }

        public void setHttpResultCode(int httpResultCode)
        {
            this.httpResultCode = httpResultCode;
        }

        public String getHttpResultString()
        {
            return httpResultString;
        }

        public void setHttpResultString(String httpResultString)
        {
            this.httpResultString = httpResultString;
        }

        public String getMessageDigest()
        {
            return messageDigest;
        }

        public void setMessageDigest(String messageDigest)
        {
            this.messageDigest = messageDigest;
        }

        public String getUrl()
        {
            return url;
        }

        public void setUrl(String url)
        {
            this.url = url;
        }

        public String getContentType()
        {
            return contentType;
        }

        public void setContentType(String contentType)
        {
            this.contentType = contentType;
        }
   
    }
}