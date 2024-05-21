package org.matswuuu.invoice;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.matswuuu.injection.InitializableManager;
import ru.cristalix.core.CoreApi;
import ru.cristalix.core.invoice.IInvoiceService;
import ru.cristalix.core.invoice.InvoiceService;
import ru.cristalix.core.network.ISocketClient;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public final class InvoiceManager implements InitializableManager {

    IInvoiceService invoiceService = new InvoiceService(ISocketClient.get());

    @Override
    public void initialize() {
        CoreApi.get().registerService(IInvoiceService.class, invoiceService);
    }

}
