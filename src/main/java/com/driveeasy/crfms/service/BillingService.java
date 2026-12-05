package com.driveeasy.crfms.service;

import com.driveeasy.crfms.domain.*;
import com.driveeasy.crfms.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.*;
import java.util.*;

import com.driveeasy.crfms.billing.BillingContext;
import com.driveeasy.crfms.billing.ChargeCalculator;
import com.driveeasy.crfms.billing.ChargeLine;

/** Makes the invoice by asking every ChargeCalculator for its line. New charges need no change here. */
@Service
public class BillingService {

    private final List<ChargeCalculator> calculators;
    private final InvoiceRepository invoices;
    private final PaymentRepository payments;
    private final NotificationService notifications;

    public BillingService(List<ChargeCalculator> calculators, InvoiceRepository invoices,
                          PaymentRepository payments, NotificationService notifications) {
        this.calculators = calculators;
        this.invoices = invoices;
        this.payments = payments;
        this.notifications = notifications;
    }

    @Transactional
    public Invoice generateInvoice(Rental rental) {
        BillingContext context = new BillingContext(rental);
        Booking booking = rental.getBooking();
        Invoice invoice = new Invoice();
        invoice.setRental(rental);
        invoice.setBranch(booking.getPickupBranch());
        invoice.setCreatedAt(LocalDateTime.now());
        invoice.setInvoiceNumber("INV-" + String.format("%06d", rental.getId()));

        BigDecimal total = BigDecimal.ZERO;
        for (ChargeCalculator calculator : calculators) {
            Optional<ChargeLine> line = calculator.calculate(context);
            if (line.isPresent()) {
                invoice.addLine(line.get().getDescription(), line.get().getAmount());
                total = total.add(line.get().getAmount());
            }
        }
        BigDecimal deposit = booking.getDepositAmount();
        invoice.setTotal(total);
        invoice.setDepositPaid(deposit);
        invoice.setRefundAmount(deposit.subtract(total).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP));
        invoice.setAmountDue(total.subtract(deposit).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP));
        invoice = invoices.save(invoice);

        if (invoice.getRefundAmount().signum() > 0) {
            savePayment(booking, PaymentType.REFUND, invoice.getRefundAmount(), "Deposit refund after bill");
        }
        if (invoice.getAmountDue().signum() > 0) {
            savePayment(booking, PaymentType.EXTRA_PAYMENT, invoice.getAmountDue(), "Extra amount above the deposit (simulated)");
        }
        notifications.notifyUser(booking.getCustomer(), "INVOICE",
                "Invoice " + invoice.getInvoiceNumber() + " is ready. Total Rs " + total.setScale(0, RoundingMode.HALF_UP)
                        + ", refund Rs " + invoice.getRefundAmount().setScale(0, RoundingMode.HALF_UP) + ".",
                "/invoice/" + invoice.getId());
        return invoice;
    }

    private void savePayment(Booking booking, PaymentType type, BigDecimal amount, String note) {
        Payment p = new Payment();
        p.setBooking(booking);
        p.setType(type);
        p.setAmount(amount);
        p.setReferenceNo("BILL-" + booking.getId());
        p.setNote(note);
        p.setCreatedAt(LocalDateTime.now());
        payments.save(p);
    }
}
