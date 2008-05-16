package com.feedsky.command.util;

public interface Command
{
    public static class ShutdownHook extends Thread
    {

        public void run()
        {
            command.shutdown();
        }

        private Command command;

        public ShutdownHook(Command command)
        {
            super("ShutdownHook");
            this.command = command;
        }
    }


    public abstract boolean startup();
    public abstract boolean shutdown();
}