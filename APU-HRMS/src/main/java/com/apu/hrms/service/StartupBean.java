package com.apu.hrms.service;

import com.apu.hrms.entity.*;
import com.apu.hrms.facade.*;
import com.apu.hrms.util.PasswordUtil;
import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.ejb.Singleton;
import javax.ejb.Startup;

/**
 * Seeds the database on first deployment with the demo dataset required for
 * the presentation:
 *   - 50 rooms (5 floors x 10 rooms, RM250/night)
 *   - 1 pre-registered manager, 2 counter staff, 5 housekeepers, 10 customers
 *   - 2 ongoing bookings and 5 completed bookings (with payments/receipts)
 *   - sample cleaning tasks, housekeeper feedback and customer comments
 *
 * Seeding is skipped when users already exist, so it is safe on redeploys
 * when schema generation is switched to "none".
 */
@Singleton
@Startup
public class StartupBean {

    @EJB private AppUserFacade userFacade;
    @EJB private RoomFacade roomFacade;
    @EJB private BookingFacade bookingFacade;
    @EJB private PaymentFacade paymentFacade;
    @EJB private CleaningTaskFacade taskFacade;
    @EJB private FeedbackFacade feedbackFacade;

    @PostConstruct
    public void seed() {
        if (userFacade.count() > 0) {
            return; // database already populated
        }

        // ---------- rooms: 5 floors x 10 rooms ----------
        for (int floor = 1; floor <= 5; floor++) {
            for (int no = 1; no <= 10; no++) {
                roomFacade.create(new Room(floor * 100 + no, floor,
                        new BigDecimal("250.00")));
            }
        }

        // ---------- users ----------
        AppUser manager = user("manager1", "Manager@123", "Ahmad Faizal bin Rahman",
                Role.MANAGER, "Male", "012-3456789", "800101-14-5231",
                "manager1@apuhotel.edu.my", "12 Jalan Teknologi, Bukit Jalil, KL");

        AppUser staff1 = user("staff1", "Staff@123", "Nurul Aina binti Zainal",
                Role.COUNTER_STAFF, "Female", "013-2233445", "920315-10-4462",
                "staff1@apuhotel.edu.my", "8 Jalan Puchong, Puchong, Selangor");
        AppUser staff2 = user("staff2", "Staff@123", "Marcus Lim Wei Jian",
                Role.COUNTER_STAFF, "Male", "017-8899001", "950720-08-5513",
                "staff2@apuhotel.edu.my", "23 Jalan Ampang, KL");

        AppUser[] hk = new AppUser[5];
        String[][] hkData = {
            // NOTE: usernames must be >= 4 characters to satisfy both
            // AppUser's @Size(min = 4) and LoginServlet's USERNAME_FORMAT.
            {"hk01", "Siti Mariam binti Yusof", "Female", "014-1112223", "880505-06-5124", "hk01@apuhotel.edu.my"},
            {"hk02", "Rajesh a/l Kumar", "Male", "016-4445556", "910612-14-6635", "hk02@apuhotel.edu.my"},
            {"hk03", "Tan Mei Ling", "Female", "012-7778889", "930922-10-7746", "hk03@apuhotel.edu.my"},
            {"hk04", "Mohd Hafiz bin Ismail", "Male", "019-2223334", "890130-12-8857", "hk04@apuhotel.edu.my"},
            {"hk05", "Aisyah binti Kamarudin", "Female", "011-55566677", "960418-14-9968", "hk05@apuhotel.edu.my"}
        };
        for (int i = 0; i < 5; i++) {
            hk[i] = user(hkData[i][0], "Hk@12345", hkData[i][1], Role.HOUSEKEEPER,
                    hkData[i][2], hkData[i][3], hkData[i][4], hkData[i][5],
                    "APU Hotel Staff Quarters, Bukit Jalil, KL");
        }

        AppUser[] cust = new AppUser[10];
        String[][] custData = {
            {"cust1", "Lee Chong Wei", "Male", "012-9990001", "851010-14-1111"},
            {"cust2", "Fatimah binti Abdullah", "Female", "013-9990002", "900202-10-2222"},
            {"cust3", "David Wong Kar Fai", "Male", "014-9990003", "780315-08-3333"},
            {"cust4", "Priya a/p Suresh", "Female", "016-9990004", "950425-14-4444"},
            {"cust5", "Chen Xiao Ming", "Male", "017-9990005", "880530-12-5555"},
            {"cust6", "Zainab binti Omar", "Female", "018-9990006", "921111-06-6666"},
            {"cust7", "Arun a/l Maniam", "Male", "019-9990007", "860712-10-7777"},
            {"cust8", "Grace Teo Li Wen", "Female", "011-99900088", "940820-14-8888"},
            {"cust9", "Hassan bin Ali", "Male", "012-9990009", "830925-08-9999"},
            {"cust10", "Michelle Yeoh Su Lin", "Female", "013-9990010", "911230-10-1010"}
        };
        for (int i = 0; i < 10; i++) {
            cust[i] = user(custData[i][0], "Cust@123", custData[i][1], Role.CUSTOMER,
                    custData[i][2], custData[i][3], custData[i][4],
                    custData[i][0] + "@gmail.com",
                    (i + 1) + " Jalan Bukit Bintang, Kuala Lumpur");
        }

        List<Room> rooms = roomFacade.findAllOrdered();

        // ---------- 5 completed bookings (with payments) ----------
        for (int i = 0; i < 5; i++) {
            Booking b = new Booking();
            b.setCustomer(cust[i]);
            b.setRoom(rooms.get(i * 7));           // spread across floors
            b.setBookedBy(staff1);
            b.setCheckInDate(daysFromToday(-10 + i));
            b.setCheckOutDate(daysFromToday(-8 + i));
            b.setActualCheckIn(daysFromToday(-10 + i));
            b.setActualCheckOut(daysFromToday(-8 + i));
            b.setStatus(Booking.BookingStatus.COMPLETED);
            b.setTotalAmount(new BigDecimal("500.00")); // 2 nights x RM250
            bookingFacade.create(b);

            Payment p = new Payment();
            p.setBooking(b);
            p.setAmount(b.getTotalAmount());
            p.setMethod(i % 2 == 0 ? Payment.PaymentMethod.CASH
                                   : Payment.PaymentMethod.CREDIT_CARD);
            p.setCollectedBy(i % 2 == 0 ? staff1 : staff2);
            p.setPaidAt(daysFromToday(-8 + i));
            p.setReceiptNo("RCP-SEED-" + String.format("%05d", i + 1));
            paymentFacade.create(p);
        }

        // ---------- 2 ongoing bookings (currently checked in) ----------
        for (int i = 0; i < 2; i++) {
            Booking b = new Booking();
            b.setCustomer(cust[5 + i]);
            Room room = rooms.get(40 + i);          // rooms 501, 502
            b.setRoom(room);
            b.setBookedBy(staff2);
            b.setCheckInDate(daysFromToday(-1));
            b.setCheckOutDate(daysFromToday(2));
            b.setActualCheckIn(daysFromToday(-1));
            b.setStatus(Booking.BookingStatus.CHECKED_IN);
            b.setTotalAmount(new BigDecimal("750.00")); // 3 nights x RM250
            bookingFacade.create(b);

            room.setStatus(Room.RoomStatus.OCCUPIED);
            roomFacade.edit(room);
        }

        // ---------- cleaning tasks ----------
        for (int i = 0; i < 3; i++) {
            CleaningTask done = new CleaningTask();
            done.setRoom(rooms.get(i * 7));
            done.setHousekeeper(hk[i]);
            done.setAssignedBy(staff1);
            done.setStatus(CleaningTask.TaskStatus.COMPLETED);
            done.setAssignedAt(daysFromToday(-7 + i));
            done.setCompletedAt(daysFromToday(-7 + i));
            done.setNotes("Post check-out cleaning");
            taskFacade.create(done);
        }
        CleaningTask pending = new CleaningTask();
        pending.setRoom(rooms.get(28));
        pending.setHousekeeper(hk[3]);
        pending.setAssignedBy(staff2);
        pending.setStatus(CleaningTask.TaskStatus.ASSIGNED);
        pending.setNotes("Deep cleaning requested");
        taskFacade.create(pending);
        rooms.get(28).setStatus(Room.RoomStatus.CLEANING);
        roomFacade.edit(rooms.get(28));

        // ---------- feedback & comments ----------
        feedback(hk[0], Feedback.FeedbackType.HOUSEKEEPER_FEEDBACK, null, null,
                "Cleaning supplies on floor 3 are running low; please restock.", null);
        feedback(hk[1], Feedback.FeedbackType.HOUSEKEEPER_FEEDBACK, null, null,
                "The vacuum cleaner in the level 2 store room needs servicing.", null);
        List<Booking> seededBookings = bookingFacade.findAllOrdered();
        for (Booking b : seededBookings) {
            if (b.getStatus() == Booking.BookingStatus.COMPLETED
                    && b.getCustomer() == cust[0]) {
                feedback(cust[0], Feedback.FeedbackType.CUSTOMER_COMMENT, b, 5,
                        "Check-in was fast and the counter staff were very helpful.",
                        Feedback.CommentTarget.COUNTER_STAFF);
            }
            if (b.getStatus() == Booking.BookingStatus.COMPLETED
                    && b.getCustomer() == cust[2]) {
                feedback(cust[2], Feedback.FeedbackType.CUSTOMER_COMMENT, b, 4,
                        "Comfortable stay; housekeeping was quick and friendly.",
                        Feedback.CommentTarget.HOUSEKEEPER);
            }
        }
    }

    private AppUser user(String username, String password, String fullName, Role role,
                         String gender, String phone, String ic, String email,
                         String address) {
        AppUser u = new AppUser(username, PasswordUtil.hash(password), fullName, role);
        u.setGender(gender);
        u.setPhone(phone);
        u.setIcNumber(ic);
        u.setEmail(email);
        u.setAddress(address);
        userFacade.create(u);
        return u;
    }

    private void feedback(AppUser author, Feedback.FeedbackType type, Booking booking,
                          Integer rating, String message,
                          Feedback.CommentTarget target) {
        Feedback f = new Feedback();
        f.setAuthor(author);
        f.setType(type);
        f.setBooking(booking);
        f.setRating(rating);
        f.setMessage(message);
        f.setTarget(target);
        feedbackFacade.create(f);
    }

    private static Date daysFromToday(int days) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, days);
        cal.set(Calendar.HOUR_OF_DAY, 12);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime();
    }
}
