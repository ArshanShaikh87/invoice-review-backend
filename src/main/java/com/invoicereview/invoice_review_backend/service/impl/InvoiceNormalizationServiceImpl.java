
package com.invoicereview.invoice_review_backend.service.impl;

import com.invoicereview.invoice_review_backend.service.InvoiceNormalizationService;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class InvoiceNormalizationServiceImpl implements InvoiceNormalizationService {

    @Override
    public String normalizeVendorIdentity(String vendorName, String vendorTaxId) {

        // Tax ID gets priority because it is a stronger vendor identifier.
        if (vendorTaxId != null && !vendorTaxId.isBlank()) {
            String normalizedTaxId = vendorTaxId
                    .toUpperCase(Locale.ROOT)
                    .replaceAll("[^A-Z0-9]", "");

            if (!normalizedTaxId.isBlank()) {
                return "TAX:" + normalizedTaxId;
            }
        }

        // If Tax ID is unavailable, use normalized vendor name.
        if (vendorName != null && !vendorName.isBlank()) {
            String normalizedName = vendorName
                    .toUpperCase(Locale.ROOT)
                    .replaceAll("[^A-Z0-9]+", " ")
                    .trim()
                    .replaceAll("\\s+", " ");

            if (!normalizedName.isBlank()) {
                return "NAME:" + normalizedName;
            }
        }

        return null;
    }

    @Override
    public String normalizeInvoiceNumber(String invoiceNumber) {

        if (invoiceNumber == null || invoiceNumber.isBlank()) {
            return null;
        }

        return invoiceNumber
                .toUpperCase(Locale.ROOT)
                .replaceAll("[^A-Z0-9]", "");
    }
}
