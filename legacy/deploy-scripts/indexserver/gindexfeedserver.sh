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
#   APP_HOME        Points to the Java_APP installation directory.
#
#   JAVA_OPTS       Java runtime options used when the "run", "start", or
#                   "stop" command is executed.
SHELL_COMMAND=indexserver
APP_HOME=/home/search/indexserver
JAVA_OPTS="-Xmx500m -Xms128m"
cd $APP_HOME
#cd ..
CP=$CLASSPATH
CP=$CP:$APP_HOME/classes
CP=$CP:$APP_HOME/lib/concurrent-1.3.4.jar
CP=$CP:$APP_HOME/lib/Ice.jar
CP=$CP:$APP_HOME/lib/jdbm-1.0.jar
CP=$CP:$APP_HOME/lib/log4j-1.2.4.jar
CP=$CP:$APP_HOME/lib/seg.jar
CP=$CP:$APP_HOME/lib/jms-1.1.jar
CP=$CP:$APP_HOME/lib/mcc-1.0.jar
CP=$CP:$APP_HOME/lib/commons-logging-1.0.4.jar
CP=$CP:$APP_HOME/lib/luceneindex-1.0.jar
CP=$CP:$APP_HOME/lib/htmlparser.jar
CP=$CP:$APP_HOME/lib/commons-lang-2.1.jar
CP=$CP:$APP_HOME/lib/classify-1.0.jar

CP=$CP:$APP_HOME/lib/jakarta-regexp-1.4.jar
CP=$CP:$APP_HOME/lib/ice-bdb.jar
CP=$CP:$APP_HOME/lib/jdom.jar

CP=$CP:$APP_HOME/lib/indexserver-1.5.jar

#echo $CP
mainClass=com.feedsky.indexserver.IndexServer
filename='generator_index_feed_service_config.properties'

if [ $# -eq 2 ]
then
  if [ "$1" = $SHELL_COMMAND ] 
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
		nohup $JAVA_HOME/bin/java  -D$SHELL_COMMAND=$BSP_NAME -Djava.security.policy=conf/server.policy $JAVA_OPTS -classpath $CP $mainClass $configFile >> log/$BSP_NAME.crawler.out &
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
     echo "BSP name is one of ($SHELL_COMMAND)"
  fi
else
    echo "command error!"	
    echo "command like: $SHELL_COMMAND.sh [bspName]  [action]"	
    echo "BSP name is one of ($SHELL_COMMAND)"
    echo "action is one of ( start | stop | restart )"
    exit;
fi
exit;

