package org.matswuuu.command.screen;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.matswuuu.command.AbstractCommand;
import org.matswuuu.command.CommandHandler;
import org.matswuuu.guide.glossary.bee.BeeGlossaryManager;
import org.matswuuu.invoice.InvoiceManager;
import org.matswuuu.user.User;

import java.util.concurrent.TimeUnit;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OpenDonateScreenCommand extends AbstractCommand {

    InvoiceManager invoiceManager;

    @Inject
    public OpenDonateScreenCommand(CommandHandler handler, InvoiceManager invoiceManager) {
        super("donate", 3, TimeUnit.SECONDS, handler);
        this.usageMessage += "<loaded>";
        this.invoiceManager = invoiceManager;
    }

    @Override
    public boolean execute(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) return false;

        User user = player.getBungeePlayer();
        val loaded = args.length != 0 && Boolean.parseBoolean(args[0]);

        if (loaded) invoiceManager.loadInvoiceMenu(user);
        else invoiceManager.updateInvoiceMenu(user);

        return false;
    }

}
