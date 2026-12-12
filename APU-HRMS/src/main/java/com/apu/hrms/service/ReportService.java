package com.apu.hrms.service;

import com.apu.hrms.entity.Booking;
import com.apu.hrms.entity.Payment;
import com.apu.hrms.entity.Room;
import com.apu.hrms.facade.BookingFacade;
import com.apu.hrms.facade.CleaningTaskFacade;
import com.apu.hrms.facade.PaymentFacade;
import com.apu.hrms.facade.RoomFacade;
import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.ejb.EJB;
import javax.ejb.Stateless;

/**
 * Business tier: the five management reports.
 *   1. Room occupancy report (current status of all 50 rooms).
 *   2. Revenue report (payments collected between two dates).
 *   3. Booking summary report (counts per booking status).
 *   4. Housekeeping performance report (completed tasks per housekeeper).
 *   5. Top customers report (customers ranked by total spending).
 */
@Stateless
public class ReportService {

    @EJB
    private RoomFacade roomFacade;

    @EJB
    private BookingFacade bookingFacade;

    @EJB
    private PaymentFacade paymentFacade;

    @EJB
    private CleaningTaskFacade taskFacade;

    /** Report 1: rooms per status (AVAILABLE / OCCUPIED / CLEANING). */
    public Map<String, Integer> occupancySummary() {
        Map<String, Integer> summary = new LinkedHashMap<>();
        for (Room.RoomStatus status : Room.RoomStatus.values()) {
            summary.put(status.name(), roomFacade.findByStatus(status).size());
        }
        return summary;
    }

    /** Report 2: payments collected in [fromDate, toDate] and the grand total. */
    public List<Payment> revenueReport(Date fromDate, Date toDate) {
        return paymentFacade.findBetween(startOfDay(fromDate), endOfDay(toDate));
    }

    public BigDecimal revenueTotal(List<Payment> payments) {
        BigDecimal total = BigDecimal.ZERO;
        for (Payment p : payments) {
            total = total.add(p.getAmount());
        }
        return total;
    }

    /** Report 3: number of bookings per status. */
    public Map<String, Integer> bookingSummary() {
        Map<String, Integer> summary = new LinkedHashMap<>();
        for (Booking.BookingStatus status : Booking.BookingStatus.values()) {
            summary.put(status.name(), bookingFacade.findByStatus(status).size());
        }
        return summary;
    }

    /** Report 4: completed cleaning tasks per housekeeper. */
    public List<Object[]> housekeepingPerformance() {
        return taskFacade.countCompletedPerHousekeeper();
    }

    /** Report 5: customers ranked by total amount spent (descending). */
    public Map<String, BigDecimal> topCustomers() {
        Map<String, BigDecimal> totals = new LinkedHashMap<>();
        for (Payment p : paymentFacade.findAllOrdered()) {
            String name = p.getBooking().getCustomer().getFullName();
            BigDecimal current = totals.get(name);
            totals.put(name, current == null ? p.getAmount() : current.add(p.getAmount()));
        }
        // sort by value descending
        Map<String, BigDecimal> sorted = new LinkedHashMap<>();
        totals.entrySet().stream()
                .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed())
                .forEach(e -> sorted.put(e.getKey(), e.getValue()));
        return sorted;
    }

    private static Date startOfDay(Date date) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime();
    }

    private static Date endOfDay(Date date) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
        return cal.getTime();
    }
}
