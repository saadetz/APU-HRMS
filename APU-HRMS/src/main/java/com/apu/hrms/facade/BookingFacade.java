package com.apu.hrms.facade;

import com.apu.hrms.entity.AppUser;
import com.apu.hrms.entity.Booking;
import com.apu.hrms.entity.Room;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

/**
 * Database access API for the BOOKING table.
 */
@Stateless
public class BookingFacade extends AbstractFacade<Booking> {

    @PersistenceContext(unitName = "APU-HRMS-PU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public BookingFacade() {
        super(Booking.class);
    }

    public List<Booking> findAllOrdered() {
        return em.createNamedQuery("Booking.findAll", Booking.class).getResultList();
    }

    public List<Booking> findByCustomer(AppUser customer) {
        return em.createNamedQuery("Booking.findByCustomer", Booking.class)
                .setParameter("customer", customer)
                .getResultList();
    }

    public List<Booking> findByStatus(Booking.BookingStatus status) {
        return em.createNamedQuery("Booking.findByStatus", Booking.class)
                .setParameter("status", status)
                .getResultList();
    }

    /**
     * Bookings for the given room whose [checkIn, checkOut) range overlaps
     * the requested range and are still active. Used to prevent
     * double-booking a room.
     */
    public List<Booking> findOverlapping(Room room, Date checkIn, Date checkOut) {
        return em.createNamedQuery("Booking.findOverlapping", Booking.class)
                .setParameter("room", room)
                .setParameter("activeStatuses", Arrays.asList(
                        Booking.BookingStatus.BOOKED, Booking.BookingStatus.CHECKED_IN))
                .setParameter("checkIn", checkIn)
                .setParameter("checkOut", checkOut)
                .getResultList();
    }
}
