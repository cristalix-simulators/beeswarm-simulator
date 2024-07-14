
package org.matswuuu.configuration;

import dev.matswuuu.plugin.AbstractSpringPlugin;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import net.minecrell.terminalconsole.TerminalConsoleAppender;
import org.apache.logging.log4j.core.lookup.JndiLookup;
import org.bukkit.Bukkit;
import org.bukkit.plugin.PluginDescriptionFile;
import org.jline.utils.Log;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.logging.*;

@Log4j2
@Component
public class PluginLogger extends Handler {

    @Autowired
    public PluginLogger(AbstractSpringPlugin plugin) {
        Bukkit.getLogger().setLevel(Level.INFO);
    }


    @Override
    public void publish(LogRecord record) {
        System.out.println(record);
    }

    @Override
    public void flush() {

    }

    @Override
    public void close() throws SecurityException {

    }
}