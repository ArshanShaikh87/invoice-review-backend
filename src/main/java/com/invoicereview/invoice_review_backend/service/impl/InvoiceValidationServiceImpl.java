
package com.invoicereview.invoice_review_backend.service.impl;

import com.invoicereview.invoice_review_backend.entity.Invoice;
import com.invoicereview.invoice_review_backend.entity.InvoiceLineItem;
import com.invoicereview.invoice_review_backend.service.InvoiceValidationService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class InvoiceValidationServiceImpl implements InvoiceValidationService {

    private static final BigDecimal TOLERANCE = new BigDecimal("0.01");

    @Override
    public List<String> validateInvoice(Invoice invoice) {

        List<String> errors = new ArrayList<>();

        if (invoice == null) {
            errors.add("Invoice data is missing.");
            return errors;
        }

        // 1. Required field validation
        if (isBlank(invoice.getVendorName())) {
            errors.add("Vendor name is missing.");
        }

        if (isBlank(invoice.getInvoiceNumber())) {
            errors.add("Invoice number is missing.");
        }

        if (invoice.getInvoiceDate() == null) {
            errors.add("Invoice date is missing.");
        }

        if (isBlank(invoice.getCurrencyCode())) {
            errors.add("Currency code is missing.");
        }

        if (invoice.getSubtotal() == null) {
            errors.add("Invoice subtotal is missing.");
        }

        if (invoice.getTaxTotal() == null) {
            errors.add("Invoice tax total is missing.");
        }

        if (invoice.getTotalAmount() == null) {
            errors.add("Invoice total amount is missing.");
        }

        // 2. Date validation
        LocalDate invoiceDate = invoice.getInvoiceDate();
        LocalDate dueDate = invoice.getDueDate();

        if (invoiceDate != null && dueDate != null
                && dueDate.isBefore(invoiceDate)) {
            errors.add("Due date cannot be before invoice date.");
        }

        // 3. Negative amount validation
        if (isNegative(invoice.getSubtotal())) {
            errors.add("Invoice subtotal cannot be negative.");
        }

        if (isNegative(invoice.getTaxTotal())) {
            errors.add("Invoice tax total cannot be negative.");
        }

        if (isNegative(invoice.getTotalAmount())) {
            errors.add("Invoice total amount cannot be negative.");
        }

        // 4. Invoice total calculation
        if (invoice.getSubtotal() != null
                && invoice.getTaxTotal() != null
                && invoice.getTotalAmount() != null) {

            BigDecimal calculatedTotal = invoice.getSubtotal()
                    .add(invoice.getTaxTotal());

            if (calculatedTotal.subtract(invoice.getTotalAmount())
                    .abs().compareTo(TOLERANCE) > 0) {

                errors.add(
                        "Subtotal plus tax total does not match invoice total."
                );
            }
        }

        // 5. Line item validation
        List<InvoiceLineItem> lineItems = invoice.getLineItems();

        if (lineItems == null || lineItems.isEmpty()) {
            errors.add("No invoice line items were extracted.");
            return errors;
        }

        boolean allLineTotalsAvailable = true;
        boolean allTaxAmountsAvailable = true;

        BigDecimal calculatedSubtotal = BigDecimal.ZERO;
        BigDecimal calculatedTaxTotal = BigDecimal.ZERO;

        for (int i = 0; i < lineItems.size(); i++) {

            InvoiceLineItem item = lineItems.get(i);
            int lineNumber = i + 1;

            if (item == null) {
                errors.add("Line item " + lineNumber + " is invalid.");
                allLineTotalsAvailable = false;
                allTaxAmountsAvailable = false;
                continue;
            }

            if (isBlank(item.getDescription())) {
                errors.add(
                        "Description is missing for line item " + lineNumber + "."
                );
            }

            if (isNegative(item.getQuantity())) {
                errors.add(
                        "Quantity cannot be negative for line item " + lineNumber + "."
                );
            }

            if (isNegative(item.getUnitPrice())) {
                errors.add(
                        "Unit price cannot be negative for line item " + lineNumber + "."
                );
            }

            if (isNegative(item.getTaxAmount())) {
                errors.add(
                        "Tax amount cannot be negative for line item " + lineNumber + "."
                );
            }

            if (isNegative(item.getLineTotal())) {
                errors.add(
                        "Line total cannot be negative for line item " + lineNumber + "."
                );
            }

            if (item.getLineTotal() == null) {
                allLineTotalsAvailable = false;
            } else {
                calculatedSubtotal = calculatedSubtotal.add(item.getLineTotal());
            }

            if (item.getTaxAmount() == null) {
                allTaxAmountsAvailable = false;
            } else {
                calculatedTaxTotal = calculatedTaxTotal.add(item.getTaxAmount());
            }
        }

        // 6. Compare line item totals with invoice subtotal
        if (allLineTotalsAvailable && invoice.getSubtotal() != null
                && calculatedSubtotal.subtract(invoice.getSubtotal())
                .abs().compareTo(TOLERANCE) > 0) {

            errors.add(
                    "Sum of line item totals does not match invoice subtotal."
            );
        }

        // 7. Compare line item tax with invoice tax
        if (allTaxAmountsAvailable && invoice.getTaxTotal() != null
                && calculatedTaxTotal.subtract(invoice.getTaxTotal())
                .abs().compareTo(TOLERANCE) > 0) {

            errors.add(
                    "Sum of line item tax amounts does not match invoice tax total."
            );
        }

        return errors;
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private boolean isNegative(BigDecimal value) {
        return value != null && value.compareTo(BigDecimal.ZERO) < 0;
    }
}
