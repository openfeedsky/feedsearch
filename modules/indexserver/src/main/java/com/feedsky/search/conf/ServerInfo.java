package com.feedsky.search.conf;

public class ServerInfo{

    private String ipAddr;
    private String portNum;
    private String hostName;

    public ServerInfo(){
    	ipAddr= "";;
    	portNum = "";
    	hostName = "";
    }
    
    public String getIpAddr(){
    	return ipAddr;
    }
    public void setIpAddr(String ipAddr){
    	this.ipAddr = ipAddr;
    }
    
    public String getPortNum(){
    	return portNum;
    }
    public void setPortNum(String portNum){
    	this.portNum = portNum;
    }
    
    public String getHostName(){
    	return hostName;
    }
    public void setHostName(String hostName){
    	this.hostName = hostName;
    }
    
}




