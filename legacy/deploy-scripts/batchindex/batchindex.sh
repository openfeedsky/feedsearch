#!/bin/sh
# -----------------------------------------------------------------------------
# Start/Stop Script for the Crawler system
#
# Required Environment Variables
#
#   JAVA_HOME       Points to the Java Development Kit installation.
#
#   Optional Environment Variables
# 
#   CRAWLER_HOME    Points to the OpenJMS installation directory.
#
#   JAVA_OPTS       Java runtime options used when the "run", "start", or
#                   "stop" command is executed.
SHELL_COMMAND=batchindex
CRAWLER_HOME=/home/search/batchindex
JAVA_OPTS="-Xmx256m -Xms128m"
cd $CRAWLER_HOME
#cd ..
CP=$CLASSPATH
CP=$CP:$CRAWLER_HOME/classes
CP=$CP:$CRAWLER_HOME/lib/crawler-1.0.jar
CP=$CP:$CRAWLER_HOME/lib/commons-httpclient-3.0.1.jar
CP=$CP:$CRAWLER_HOME/lib/commons-lang-2.1.jar
CP=$CP:$CRAWLER_HOME/lib/commons-logging-1.0.4.jar
CP=$CP:$CRAWLER_HOME/lib/commons-logging-api-1.0.4.jar
CP=$CP:$CRAWLER_HOME/lib/log4j-1.2.13.jar
CP=$CP:$CRAWLER_HOME/lib/concurrent-1.3.4.jar
CP=$CP:$CRAWLER_HOME/lib/openjms-net-0.7.7-alpha-3.jar
CP=$CP:$CRAWLER_HOME/lib/spice-jndikit-20050704.053804.jar
CP=$CP:$CRAWLER_HOME/lib/commons-codec-1.3.jar
CP=$CP:$CRAWLER_HOME/lib/jms-1.1.jar
CP=$CP:$CRAWLER_HOME/lib/openjms-common-0.7.7-alpha-3.jar
CP=$CP:$CRAWLER_HOME/lib/openjms-0.7.7-alpha-3.jar
CP=$CP:$CRAWLER_HOME/lib/asm-attrs-2.2.1.jar
CP=$CP:$CRAWLER_HOME/lib/cglib-nodep-2.1_3.jar
CP=$CP:$CRAWLER_HOME/lib/commons-beanutils-1.7.1-20061022.jar
CP=$CP:$CRAWLER_HOME/lib/commons-codec-1.3.jar
CP=$CP:$CRAWLER_HOME/lib/commons-collections-3.2.jar
CP=$CP:$CRAWLER_HOME/lib/commons-configuration-1.2.jar
CP=$CP:$CRAWLER_HOME/lib/commons-dbcp-1.2.1.jar
CP=$CP:$CRAWLER_HOME/lib/commons-digester-1.7.jar
CP=$CP:$CRAWLER_HOME/lib/commons-fileupload-1.1.1.jar
CP=$CP:$CRAWLER_HOME/lib/commons-httpclient-3.0.1.jar
CP=$CP:$CRAWLER_HOME/lib/commons-io-1.2.jar
CP=$CP:$CRAWLER_HOME/lib/commons-lang-2.1.jar
CP=$CP:$CRAWLER_HOME/lib/commons-logging-1.1.jar
CP=$CP:$CRAWLER_HOME/lib/commons-pool-1.3.jar
CP=$CP:$CRAWLER_HOME/lib/dom4j-1.6.1.jar
CP=$CP:$CRAWLER_HOME/lib/ehcache-1.2.3.jar
CP=$CP:$CRAWLER_HOME/lib/hibernate-3.2.0.ga.jar
CP=$CP:$CRAWLER_HOME/lib/jta-1.0.1B.jar
CP=$CP:$CRAWLER_HOME/lib/mysql-connector-java-3.1.14-bin.jar
CP=$CP:$CRAWLER_HOME/lib/oro-2.0.8.jar
CP=$CP:$CRAWLER_HOME/lib/persistence-api-1.0.jar
CP=$CP:$CRAWLER_HOME/lib/poi-2.5.1.jar
CP=$CP:$CRAWLER_HOME/lib/spring-2.0.jar
CP=$CP:$CRAWLER_HOME/lib/standard-1.1.2.jar
CP=$CP:$CRAWLER_HOME/lib/xalan-2.7.0.jar
CP=$CP:$CRAWLER_HOME/lib/antlr-2.7.6.jar
CP=$CP:$CRAWLER_HOME/lib/asm-2.2.1.jar                         
CP=$CP:$CRAWLER_HOME/lib/mcc-1.0.jar
CP=$CP:$CRAWLER_HOME/lib/proxool-0.8.3.jar
CP=$CP:$CRAWLER_HOME/lib/nameserver.jar
CP=$CP:$CRAWLER_HOME/lib/jndi-1.2.1.jar
CP=$CP:$CRAWLER_HOME/lib/c3p0-0.9.1.jar
CP=$CP:$CRAWLER_HOME/lib/jakarta-regexp-1.4.jar

CP=$CP:$CRAWLER_HOME/lib/cojen-2.0.jar
CP=$CP:$CRAWLER_HOME/lib/ice-bdb.jar
CP=$CP:$CRAWLER_HOME/lib/Ice.jar
CP=$CP:$CRAWLER_HOME/lib/jaxen-core.jar
CP=$CP:$CRAWLER_HOME/lib/jaxen-jdom.jar
CP=$CP:$CRAWLER_HOME/lib/jdom.jar
CP=$CP:$CRAWLER_HOME/lib/je-3.2.13.jar
CP=$CP:$CRAWLER_HOME/lib/joda-time-1.4.jar
CP=$CP:$CRAWLER_HOME/lib/saxpath.jar
CP=$CP:$CRAWLER_HOME/lib/xalan.jar
CP=$CP:$CRAWLER_HOME/lib/xerces.jar
CP=$CP:$CRAWLER_HOME/lib/xml-apis.jar

CP=$CP:$CRAWLER_HOME/lib/batchindex-1.0.jar
CP=$CP:$CRAWLER_HOME/lib/luceneindex-1.0.jar
#echo $CP
mainClass=com.feedsky.command.BatchIndex
filename='batchindex_config.properties'
if [ $# -eq 2 ]
then
  if [ "$1" = "batchindex" ] 
  then
     BSP_NAME="$1"
     configFile="conf/$filename"
     # test pid is exist#
     pid=`ps -ef |grep $SHELL_COMMAND=$BSP_NAME | grep java|awk '{print \$2}'`
     shift	
     if [ "$1" = "start" ]
     then
	ACTION="$1"
 	if test "x$pid" = "x"
	then
		echo "$ACTION $BSP_NAME $SHELL_COMMAND"
		nohup $JAVA_HOME/bin/java  -D$SHELL_COMMAND=$BSP_NAME $JAVA_OPTS -classpath $CP $mainClass $configFile >> log/$BSP_NAME.crawler.out &
		exit 1;
	else
		echo "$BSP_NAME $SHELL_COMMAND has started, pid=$pid"
		exit 1;
	fi
     elif [ "$1" = "stop" ]
     then
        ACTION="$1"                             
        if test "x$pid" = "x"                           
        then                                    
                echo "$BSP_NAME $SHELL_COMMAND has not started !"
		exit 1;
        else
                echo "$ACTION $BSP_NAME $SHELL_COMMAND"
		`kill -15 $pid`
		exit 1;
        fi

     elif [ "$1" = 'restart' ]
     then
	ACTION="$1"
	hasStop=0
	if test "x$pid" = "x"
	then
		echo "$BSP_NAME $SHELL_COMMAND has not started !"	
	else
		echo "stop $BSP_NAME $SHELL_COMMAND"
                `kill -15 $pid`
		count=1
		while [ "x$pid" != "x" ] && [ $count -le 10 ]
		do
			echo "sleep 5 s for shutdown $BSP_NAME $SHELL_COMMAND"
			sleep 5 
			count=`expr $count + 1`
			pid=`ps -ef |grep $SHELL_COMMAND=$BSP_NAME | grep java|awk '{print \$2}'`	
		done
		if test "x$pid" != "x"
		then
			hasStop=1
		fi
	fi
	if [ $hasStop -eq 0 ]
	then
		echo "start $BSP_NAME $SHELL_COMMAND"
                nohup $JAVA_HOME/bin/java  -D$SHELL_COMMAND=$BSP_NAME $JAVA_OPTS -classpath $CP $mainClass $configFile >> log/$BSP_NAME.crawler.out &
                exit 1;
	else
		echo "not start $BSP_NAME $SHELL_COMMAND !"
		echo "$ACTION $BSP_NAME $SHELL_COMMAND failed !"
	fi
     else
	echo "action is invalid!"
	echo "action is one of ( start | stop | restart )"
     fi
  else
     echo "BSP name is invalid!"
     echo "BSP name is one of (batchindex )"
  fi
else
    echo "command error!"	
    echo "command like: $SHELL_COMMAND.sh [bspName]  [action]"	
    echo "BSP name is one of (batchindex)"
    echo "action is one of ( start | stop | restart )"
    exit;
fi
exit;

