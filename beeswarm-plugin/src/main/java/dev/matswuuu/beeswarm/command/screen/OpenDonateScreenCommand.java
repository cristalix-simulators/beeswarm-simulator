package dev.matswuuu.beeswarm.command.screen;

import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.command.annotation.CommandHandler;
import dev.matswuuu.command.data.CommandData;
import dev.matswuuu.command.data.CommandListener;
import lombok.AccessLevel;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties("command.other.donate")
@Data
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class OpenDonateScreenCommand implements CommandListener {

//    InvoiceManager invoiceManager;

    @Setter
    @NonFinal
    CommandData command;

    @CommandHandler
    public boolean execute(User sender) {
//        invoiceManager.loadInvoiceMenu(sender);
        return true;
    }

}
