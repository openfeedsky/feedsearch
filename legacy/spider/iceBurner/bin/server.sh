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
SHELL_COMMAND=server
ICE_SERVER_HOME=/home/spider/iceBurner
JAVA_OPTS="-Xmn32m -Xms128m -Xmx396m "
cd $ICE_SERVER_HOME
CP=$CLASSPATH
CP=$CP:.
CP=$CP:$ICE_SERVER_HOME/classes
CP=$CP:$ICE_SERVER_HOME/lib/commons-codec-1.3.jar
CP=$CP:$ICE_SERVER_HOME/lib/commons-httpclient-3.0.1.jar
CP=$CP:$ICE_SERVER_HOME/lib/commons-logging-api-1.0.4.jar
CP=$CP:$ICE_SERVER_HOME/lib/crawler-1.0.jar
CP=$CP:$ICE_SERVER_HOME/lib/Ice.jar
CP=$CP:$ICE_SERVER_HOME/lib/jakarta-regexp-1.4.jar
CP=$CP:$ICE_SERVER_HOME/lib/jdom.jar

CP=$CP:$ICE_SERVER_HOME/lib/log4j-1.2.13.jar
CP=$CP:$ICE_SERVER_HOME/lib/mysql-connector-java-3.1.14-bin.jar
CP=$CP:$ICE_SERVER_HOME/lib/srcstore-1.0.jar
CP=$CP:$ICE_SERVER_HOME/lib/proxool-0.8.3.jar
CP=$CP:$ICE_SERVER_HOME/lib/iceburner-1.0.jar

mainClass=com.feedsky.Server
filename='_server.properties'
if [ $# -eq 2 ]
then
  if   [ "$1" = "burnerfeed" ] ||  [ "$1" = "burneritem" ] 
  then
     BDB_NAME="$1"
     configFile="config/ice_$BDB_NAME$filename"
     # test pid is exist#
     pid=`ps -ef |grep bdb=$BDB_NAME | grep java|awk '{print \$2}'`
     shift
     if [ "$1" = "start" ]
     then
        ACTION="$1"
        if test "x$pid" = "x"
        then
                echo "$ACTION BDB SERVER : $BDB_NAME "
		if [ "$BDB_NAME" = "cache" ]
		then
			nohup java  -Dbdb=$BDB_NAME -Xmn32m -Xms128m -Xmx256m -classpath $CP $mainClass $configFile >> log/$BDB_NAME.error &
			exit 1;
		fi
		nohup java  -Dbdb=$BDB_NAME $JAVA_OPTS -classpath $CP $mainClass $configFile >> log/$BDB_NAME.error &
                exit 1;
        else
                echo "BDB SERVER : $BDB_NAME has started, pid=$pid"
                exit 1;
        fi
     elif [ "$1" = "stop" ]
     then
        ACTION="$1"                             
        if test "x$pid" = "x"                           
        then                                    
                echo "BDB SERVER : $BDB_NAME has not started !"
                exit 1;
        else
                echo "$ACTION BDB SERVER : $BDB_NAME"
                `kill -15 $pid`
                exit 1;
        fi

     elif [ "$1" = 'restart' ]
     then
        ACTION="$1"
        hasStop=0
        if test "x$pid" = "x"
        then
                echo "BDB SERVER : $BDB_NAME has not started !"
        else
                echo "stop BDB SERVER : $BDB_NAME"
                `kill -15 $pid`
                count=1
                while [ "x$pid" != "x" ] && [ $count -le 10 ]
                do
                        echo "sleep 5 s for shutdown BDB SERVER : $BDB_NAME"
                        sleep 5 
                        count=`expr $count + 1`
                        pid=`ps -ef |grep bdb=$BDB_NAME | grep java|awk '{print \$2}'`
                done
                if test "x$pid" != "x"
                then
                        hasStop=1
                fi
        fi
        if [ $hasStop -eq 0 ]
        then
                echo "start BDB SERVER : $BDB_NAME"
		if [ "$BDB_NAME" = "cache" ]
                then
                        nohup java  -Dbdb=$BDB_NAME -Xmn32m -Xms128m -Xmx256m -classpath $CP $mainClass $configFile >> log/$BDB_NAME.error &
                        exit 1;
                fi
		nohup $JAVA_HOME/bin/java  -Dbdb=$BDB_NAME $JAVA_OPTS -classpath $CP $mainClass $configFile >> log/$BDB_NAME.error &
                exit 1;
        else
                echo "not start BDB SERVER : $BDB_NAME !"
                echo "$ACTION BDB SERVER : $BDB_NAME failed !"
        fi
     else
        echo "action is invalid!"
        echo "action is one of ( start | stop | restart )"
     fi
  else
     echo "BDB name is invalid!"
     echo "BDB name is one of (burnerfeed | burneritem)"
  fi
else
    echo "command error!"
    echo "command like: $SHELL_COMMAND.sh  [BDB Name]  [action]"
    echo "BDB name is one of (burnerfeed | burneritem)"
    echo "action is one of ( start | stop | restart )"
    exit;
fi

exit;

