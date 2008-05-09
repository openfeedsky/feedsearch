package com.feedsky.command.util;

import java.io.*;
import java.util.Properties;

public class ConfigFileUtil
{

    private ConfigFileUtil()
    {
        properties = null;
        configFile = null;
    }

    public static ConfigFileUtil getInstance()
    {
        return INSTANCE;
    }

    public String getConfigFile()
    {
        return configFile;
    }

    public Properties getProperties()
    {
        if(properties == null)
            try
            {
                properties = new Properties();
                if(configFile == null || configFile.equals(""))
                {
                    configFile = (new StringBuilder("conf")).append(File.separator).append("config.properties").toString();
                    System.out.println(configFile);
                }
                InputStream in = new FileInputStream(configFile);
                properties.load(in);
                if(in != null)
                    in.close();
            }
            catch(IOException e)
            {
                e.printStackTrace();
                properties = null;
            }
            catch(Exception e)
            {
                e.printStackTrace();
                properties = null;
            }
        return properties;
    }

    public Properties getProperties(InputStream input)
    {
        if(properties == null)
            try
            {
                properties = new Properties();
                properties.load(input);
            }
            catch(IOException e)
            {
                e.printStackTrace();
                properties = null;
            }
        return properties;
    }

    public void setProperties(Properties properties)
    {
        this.properties = properties;
    }

    public void setConfigFile(String string)
    {
        configFile = string;
    }

    public static void main(String args[])
    {
        Properties aa = getInstance().getProperties();
        System.out.println(aa.size());
    }

    private static final ConfigFileUtil INSTANCE = new ConfigFileUtil();
    private Properties properties;
    private String configFile;

}
