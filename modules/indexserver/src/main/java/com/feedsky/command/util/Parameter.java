package com.feedsky.command.util;

import java.io.*;
import java.util.Properties;
import org.apache.log4j.PropertyConfigurator;

public abstract class Parameter
{

    public Parameter()
    {
        jmsType = "mcc";
        providerUrl = "tcp://192.168.40.6:3035";
        namingFactoryInitial = "org.exolab.jms.jndi.InitialContextFactory";
        factoryName = "ConnectionFactory";
        listenDestName = "workQueue";
        resultDestName = "resultQueue";
        senderDestName = "queue_work_190";
        mccHostName = "localhost";
        mccPort = 8888;
        driverClass = "com.mysql.jdbc.Driver";
        jdbcUrl = "jdbc:mysql://192.168.40.6:3306/crawler";
        userName = "root";
        password = "feedsky";
        jndiName = null;
        jndiInitFactory = "com.feedsky.mcc.jndi.InitialCtxFactory";
        jndiProviderUrl = "ns://192.168.40.120:8001";
        minPoolSize = 1;
        maximumPoolSize = 1;
        keepAliveTime = -1L;
        log4jConfiguration = "log4j.properties";
        feedStoreBasePath = "";
        longTriggerParameter = "0 10 1 * * ?";
        shortTriggerParameter = 3600000;
        remoteFile = "";
        isRemoteFile = 0;
        isUseProxool = false;
        isCsdn = false;
        isFeedsky = true;
        targetFile = "/home/spider/";
        proxySourceFeed = "SourceFeed:tcp -p 10000:udp -p 10000";
        iceClientConfig = "ice.client.config";
        crawlerIntervalTime = 0;
    }

    protected void initLog4j(String fileName)
    {
        Properties props = new Properties();
        try
        {
            FileInputStream istream = new FileInputStream(log4jConfiguration);
            props.load(istream);
            istream.close();
        }
        catch(IOException e)
        {
            e.printStackTrace();
            return;
        }
        String basePath = ((String)props.get("log4j.appender.R.File")).trim();
        if(basePath.substring(basePath.length() - 1, basePath.length()).equals("/"))
        {
            basePath = (new StringBuilder(String.valueOf(basePath))).append(fileName).append(".log").toString();
            props.put("log4j.appender.R.File", basePath);
        } else
        {
            System.out.println(basePath);
        }
        PropertyConfigurator.configure(props);
    }

    protected String jmsType;
    protected String providerUrl;
    protected String namingFactoryInitial;
    protected String factoryName;
    protected String listenDestName;
    protected String resultDestName;
    protected String senderDestName;
    protected String dataPath;
    protected String mccHostName;
    protected int mccPort;
    protected String driverClass;
    protected String jdbcUrl;
    protected String userName;
    protected String password;
    protected String jndiName;
    protected String jndiInitFactory;
    protected String jndiProviderUrl;
    protected int minPoolSize;
    protected int maximumPoolSize;
    protected long keepAliveTime;
    protected String log4jConfiguration;
    protected String feedStoreBasePath;
    protected String longTriggerParameter;
    protected int shortTriggerParameter;
    protected String remoteFile;
    protected int isRemoteFile;
    protected boolean isUseProxool;
    protected boolean isCsdn;
    protected boolean isFeedsky;
    protected String targetFile;
    protected String proxySourceFeed;
    protected String iceClientConfig;
    protected int crawlerIntervalTime;
}
